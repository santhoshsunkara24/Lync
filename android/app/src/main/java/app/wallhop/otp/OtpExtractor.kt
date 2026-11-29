package app.wallhop.otp

import kotlin.math.abs

/**
 * Finds a one-time code in an SMS or notification.
 *
 * A message only counts if it has a strong sign of a code: a word that only codes use (OTP,
 * verification, passcode, 验证码…) or a phrase only code messages have ("do not share", "valid
 * for 10 min"). Words that also turn up in everyday messages ("confirmed", "login", "security")
 * only help pick the number, never qualify a message on their own. Links are ignored (a listing
 * URL like ".../for-rs-50000/..." is not a code), as are amounts, card or account endings, order
 * and booking numbers, promo codes, phone numbers and dates; the number has to sit close to the
 * code word, and the closest one wins, with a preference for 6 digits.
 *
 * Promotions are skipped: a message that sells something ("₹200 off", "use code SAVE30", "T&C
 * apply") and never says it's a code (OTP, verification, sign in, do not share), a number right
 * after "use code"/"apply code", and in India any SMS from a promotional sender (TRAI headers
 * ending in -P, like VM-MYNTRA-P).
 */
object OtpExtractor {

    /** Everyday words that also appear near codes: they help place the number, but never qualify a message. */
    private val weakKeywords = listOf(
        "verify", "pin", "login", "log in", "sign in", "sign-in", "security", "authentication",
        "authenticate", "auth", "confirm", "token",
    )

    /** Phrases only code messages have: together with a weak word, they qualify a message. */
    private val codeOnlyPhrase = Regex(
        """do not share|don'?t share|never share|not share (?:it|this)|valid (?:for|till|upto|up to)|expires? (?:in|at)|\d+\s*min(?:ute)?s?\b""",
        RegexOption.IGNORE_CASE,
    )

    private val strongKeywords = listOf(
        // English
        "otp", "one time password", "one-time password", "one time pin", "verification",
        "code", "passcode", "2fa", "two-factor", "pin is", "pin:", "password is", "password:",
        // Android's SMS Retriever: apps that read their own OTP must start the message with this.
        "<#>",
        // Other languages
        "código", "codigo", "clave", "contraseña", "senha", "verificação", "verificación",
        "code de", "vérification", "bestätigungscode", "sicherheitscode", "kode", "verifikasi",
        "mã", "xác", "codice", "verifica", "код", "пароль", "kodu", "doğrulama", "رمز", "کد",
        "ओटीपी", "सत्यापन", "कोड", "ওটিপি", "கடவுச்", "验证码", "驗證碼", "校验码", "動態密碼",
        "認証", "確認コード", "인증", "รหัส",
    )

    private val keywords get() = strongKeywords + weakKeywords

    /** Links, blanked out before looking for numbers (keeping every other position the same). */
    private val link = Regex("""(?:https?://|www\.)\S+|\b[\w-]+\.(?:com|in|app|net|org|io|co)(?:/\S*)?""", RegexOption.IGNORE_CASE)

    private val candidatePattern = Regex(
        // 4–8 digits, optionally split once by a space or dash (123 456, 123-456),
        // optionally with a short letter prefix like "G-".
        // Only Latin letters and digits block a match, so "验证码664120" still works.
        """(?<![A-Za-z0-9])(?:[A-Z]{1,3}-)?(\d{3,4}[ -]\d{3,4}|\d{4,8})(?![\p{N}])"""
    )

    private val alphanumericPattern = Regex("""(?<![\p{L}\p{N}])([A-Z0-9]{6,8})(?![\p{L}\p{N}])""")

    // A letter just before ("Roblox: ", "Dropbox ") means it's the end of a word, not "x"/"box".
    private val amountBefore = Regex("""(?<![\p{L}])(?:rs\.?|inr|₹|\$|usd|eur|€|£|gbp|amt|amount|bal|balance)\s*[:-]?\s*$""", RegexOption.IGNORE_CASE)
    private val accountBefore = Regex("""(?<![\p{L}])(?:a/c|acct|account|card|ending|ending in|xx+|\*+|x+|no\.?|number|ref|ref\.? no|order|order id|txn|id|booking|booking id|pnr|ticket|tracking|awb|invoice|bill)\s*[:#]?\s*$""", RegexOption.IGNORE_CASE)
    /** "Use code 4521 for 20% off": a promo code, not a sign-in code. */
    private val promoNear = Regex(
        """coupon|promo|voucher|%\s?off|(?:rs\.?|inr|₹|\$)\s?\d[\d,]*\s?off|\bflat\s|cashback|discount|offer|\bsale\b|\bdeals?\b|shop now|order now|t\s?&\s?c|\btnc\b|apply code|use code""",
        RegexOption.IGNORE_CASE,
    )
    /** Says it really is a code: with this, promo words elsewhere in the message don't matter. */
    private val codeIntent = Regex(
        """otp|one[ -]?time|verif|passcode|password|log ?in|sign ?in|2fa|two[- ]factor|authenticat|<#>|do not share|don'?t share|never share|security code|login code|验证码|驗證碼|認証|인증|ओटीपी|सत्यापन""",
        RegexOption.IGNORE_CASE,
    )
    /** "Use code 4521", "apply code SAVE30": how shops word a coupon, not a sign-in code. */
    private val promoBefore = Regex("""(?:use|apply|redeem|with|coupon|promo|voucher)\s+(?:the\s+)?code\s*[:-]?\s*$""", RegexOption.IGNORE_CASE)
    /** India's promotional SMS headers end in -P (TRAI); codes come from -T (transactional) or -S (service). */
    private val promoSender = Regex("""-P$""", RegexOption.IGNORE_CASE)
    /** How far (in characters) a number may be from the code word and still count. */
    private const val NEAR = 60
    /**
     * Grouped numbers like 1-888-280-4331 or +91 98765 43210: three or more groups are a phone
     * number, never a code (codes split at most once, as in 123-456).
     */
    private val phoneNumber = Regex("""(?<![\p{N}])(?:\+\d{1,3}[ -]?)?(?:\(\d{2,4}\)\s?|\d{1,5}[ -])\d{2,5}[ -]\d{3,5}(?:[ -]\d{2,5})*(?![\p{N}])""")
    private val phoneBefore = Regex("""(?<![\p{L}])(?:call|tel|phone|helpline|dial|contact us|contact)\.?\s*(?:us\s*)?(?:on|at)?\s*:?\s*\+?$""", RegexOption.IGNORE_CASE)
    private val decimalAfter = Regex("""^[.,]\d""")
    private val strongBefore = Regex("""(?:otp|code|pin|passcode|password|is|:|：)\s*(?:is)?\s*:?\s*$""", RegexOption.IGNORE_CASE)
    private val strongAfter = Regex("""^\s*(?:is your|is the|is ur|as your|為|为|は|은|는|là)""", RegexOption.IGNORE_CASE)

    /** The code in [text], or null. [sender] is the SMS sender's address, when known. */
    fun extract(text: String, sender: String? = null): String? {
        if (text.isBlank()) return null
        if (sender != null && promoSender.containsMatchIn(sender.trim())) return null
        // An ad that never says it's a code (no OTP, verification, sign in…): nothing to copy.
        if (promoNear.containsMatchIn(text) && !codeIntent.containsMatchIn(text)) return null
        // Links can't hold a code worth copying; blank them out so their numbers aren't candidates.
        val text = link.replace(text) { " ".repeat(it.value.length) }
        val lower = text.lowercase()
        val strong = strongKeywords.any { lower.indicesOf(it).isNotEmpty() }
        if (!strong && !(weakKeywords.any { lower.indicesOf(it).isNotEmpty() } && codeOnlyPhrase.containsMatchIn(text))) return null
        val keywordPositions = keywords.flatMap { word -> lower.indicesOf(word) }
        if (keywordPositions.isEmpty()) return null

        data class Candidate(val code: String, val score: Int)

        val phoneRanges = phoneNumber.findAll(text).map { it.range }.toList()
        val candidates = mutableListOf<Candidate>()
        for (match in candidatePattern.findAll(text)) {
            val group = match.groups[1] ?: continue
            val code = group.value.replace(" ", "").replace("-", "")
            if (code.length !in 4..8) continue
            val start = match.range.first
            val end = match.range.last + 1
            val before = text.substring(maxOf(0, start - 14), start)
            val after = text.substring(end, minOf(text.length, end + 12))

            if (amountBefore.containsMatchIn(before) || decimalAfter.containsMatchIn(after)) continue
            if (accountBefore.containsMatchIn(before)) continue
            if (phoneRanges.any { start <= it.last && end > it.first } || phoneBefore.containsMatchIn(before)) continue
            if (code.length == 4 && code.toInt() in 1900..2099 && !strongBefore.containsMatchIn(before)) continue
            val around = text.substring(maxOf(0, start - 30), minOf(text.length, end + 30))
            if (promoNear.containsMatchIn(around) && !codeIntent.containsMatchIn(around)) continue
            if (promoBefore.containsMatchIn(text.substring(maxOf(0, start - 24), start)) && !codeIntent.containsMatchIn(around)) continue

            val distance = keywordPositions.minOf { position ->
                if (position < start) start - position else abs(position - end)
            }
            // Far from every code word: some other number in the message.
            if (distance > NEAR && !strongBefore.containsMatchIn(before) && !strongAfter.containsMatchIn(after)) continue
            var score = 100 - minOf(distance, 100)
            if (code.length == 6) score += 12
            if (code.length in 5..8) score += 4
            if (strongBefore.containsMatchIn(before)) score += 20
            if (strongAfter.containsMatchIn(after)) score += 20
            candidates += Candidate(code, score)
        }

        candidates.maxByOrNull { it.score }?.let { return it.code }

        // Some services use letters and digits, for example "Your code is A7K29Q".
        return alphanumericPattern.findAll(text)
            .map { it.groupValues[1] }
            .firstOrNull { token -> token.any(Char::isDigit) && token.any(Char::isLetter) && token.count(Char::isDigit) >= 2 }
            ?.takeIf { token ->
                val index = text.indexOf(token)
                keywordPositions.any { abs(it - index) < 40 } &&
                    !promoNear.containsMatchIn(text.substring(maxOf(0, index - 40), minOf(text.length, index + token.length + 40))) &&
                    !promoBefore.containsMatchIn(text.substring(maxOf(0, index - 24), index))
            }
    }

    private fun String.indicesOf(word: String): List<Int> {
        val result = mutableListOf<Int>()
        var index = indexOf(word)
        while (index >= 0) {
            // Latin keywords must start at a word boundary ("pin" shouldn't match "shopping").
            val boundary = index == 0 || !this[index - 1].isLetter() || !word[0].isLatinLetter()
            if (boundary) result += index
            index = indexOf(word, index + 1)
        }
        return result
    }

    private fun Char.isLatinLetter() = this in 'a'..'z'
}
