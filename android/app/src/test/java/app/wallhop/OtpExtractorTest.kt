package app.wallhop

import app.wallhop.otp.OtpExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OtpExtractorTest {

    private fun assertCode(expected: String, message: String) =
        assertEquals(message, expected, OtpExtractor.extract(message))

    private fun assertNoCode(message: String) =
        assertNull(message, OtpExtractor.extract(message))

    @Test fun indianBank() = assertCode(
        "482913",
        "482913 is the OTP for your transaction of Rs. 2,499.00 at AMAZON on HDFC Bank card ending 4321. Valid for 10 mins. Do not share.",
    )

    @Test fun amountBeforeCode() = assertCode(
        "839201",
        "Rs 1500 debited. OTP to confirm is 839201. Never share your OTP.",
    )

    @Test fun upi() = assertCode(
        "5517",
        "Dear Customer, 5517 is your OTP for UPI PIN set. Valid for 5 minutes. -SBI",
    )

    @Test fun googlePrefix() = assertCode("123456", "G-123456 is your Google verification code.")

    @Test fun whatsapp() = assertCode(
        "382915",
        "Your WhatsApp code: 382-915. Don't share this code with others.",
    )

    @Test fun spacedCode() = assertCode("123456", "Your Uber code is 123 456. Reply STOP to unsubscribe.")

    @Test fun accountNumberIgnored() = assertCode(
        "773302",
        "OTP 773302 for login to A/c XX9876. Valid till 10:45.",
    )

    @Test fun dateNotCode() = assertCode(
        "61025",
        "Use 61025 as your verification code. Expires 12/05/2026.",
    )

    @Test fun spanish() = assertCode("904421", "Tu código de verificación es 904421")

    @Test fun portuguese() = assertCode("3391", "Seu código de verificação do Nubank é 3391.")

    @Test fun german() = assertCode("552019", "Ihr Bestätigungscode lautet 552019.")

    @Test fun chinese() = assertCode("664120", "【淘宝】验证码664120，用于身份验证，5分钟内有效。")

    @Test fun hindi() = assertCode("448812", "आपका ओटीपी 448812 है। इसे किसी के साथ साझा न करें।")

    @Test fun alphanumeric() = assertCode("A7K29Q", "Your sign-in code is A7K29Q")

    @Test fun eightDigits() = assertCode("12345678", "Your Microsoft security code is 12345678")

    @Test fun noKeyword() = assertNoCode("Your order 123456 has shipped and will arrive Friday.")

    @Test fun deliveryUpdate() = assertNoCode("Hey, meet at 1930 near the station?")

    @Test fun onlyAmount() = assertNoCode("Rs 4500 credited to your account. Avl bal Rs 23000.")

    @Test fun phoneNumberIgnored() = assertNoCode("Call 9876543210 to verify your address.")

    @Test fun shoppingDoesNotMatchPin() = assertNoCode("Shopping list: 2 eggs, 1200 grams flour")

    // A word ending in "x" or "box" right before the code isn't an account marker.
    @Test fun brandEndingInX() = assertCode("482913", "Roblox: 482913 is your code")

    @Test fun dropbox() = assertCode("553311", "Your Dropbox code is 553311")

    @Test fun androidWord() = assertCode("120934", "Android verification code 120934")

    @Test fun groupedPhoneNumberIgnored() = assertNoCode("Call 1-888-280-4331 to confirm your order")

    @Test fun codeBeforePhoneNumber() = assertCode("482913", "Your code is 482913. Call 1-800-555-0199 if this wasn't you")

    @Test fun indianPhoneNumberIgnored() = assertNoCode("To verify, call us on +91 98765 43210")

    // A real one that didn't reach the Mac (9 Nov 2026): four digits, "log in", the code repeated after a #.
    @Test fun truemedsFourDigits() = assertCode("7008", "Use 7008 to log in to Truemeds. Never share this OTP with anyone. \n\n@www.truemeds.in #7008")

    // Everyday messages that used to be copied as codes.

    @Test fun propertyVisitsWithListingLinks() = assertNoCode(
        "Still searching for your perfect home near Kalyan Nagar? Here are 15 Nov's instant property visits 🏡 " +
            "Sunday, 15 Nov 2 confirmed visits · 1:00 PM – 5:00 PM 🕒 1:00 PM 3BHK · ₹50,000 Sahasra Grand Apartments 🔗 " +
            "https://www.nobroker.in/property/3-bhk-apartment-for-rent-in-kalyan-nagar-bangalore-for-rs-50000/8a9f930076137679017613cd2b021ea2/detail " +
            "🕒 5:00 PM 2BHK · ₹35,000 Bhavana Homes 🔗 https://www.nobroker.in/property/2-bhk-apartment-for-rent-in-horamavu-bangalore-for-rs-35000/8a9faf827b5c942e017b5d084a052c00/detail",
    )

    @Test fun orderConfirmed() = assertNoCode("Your order is confirmed! Order ID 482913 will be delivered by Tuesday.")

    @Test fun bookingConfirmed() = assertNoCode("Booking confirmed for 2 guests. PNR 4829137. Show this at check-in.")

    @Test fun loginAlert() = assertNoCode("New login to your account from Chrome on Mac at 1452 hrs. If this wasn't you, reset your password.")

    @Test fun promoCodeNumeric() = assertNoCode("Use code 4521 at checkout for 20% off your next order!")

    @Test fun promoCodeLetters() = assertNoCode("Flat 30% off! Use code SAVE30 on the app. Offer valid today.")

    @Test fun amountAfterRsDash() = assertNoCode("Your verification is complete. Rent for-rs-50000 paid.")

    @Test fun farNumberIgnored() = assertNoCode(
        "Security tip: we will never ask you for your PIN. Your monthly statement for the period ending on the fifteenth is ready: 482913 pages.",
    )

    @Test fun codeWithLinkStillFound() = assertCode(
        "736104",
        "736104 is your OTP to log in to Swiggy. Do not share it with anyone. https://swiggy.com/app/1234567",
    )

    @Test fun weakWordWithCodeOnlyPhrase() = assertCode("551902", "551902 to confirm your login. Do not share this with anyone.")

    // Real formats that must never be missed.

    @Test fun smsRetrieverHash() = assertCode("482913", "<#> Your Zepto sign in: 482913\nFA+9qCX9VSu")

    @Test fun pinIs() = assertCode("4821", "Your login PIN is 4821. -ICICI Bank")

    @Test fun passwordIs() = assertCode("739104", "Your temporary password is 739104")

    // Promotions: never copied.
    @Test fun promoRupeesOff() = assertNoCode("Use code FLAT200 to get ₹200 off on your first order. T&C apply.")
    @Test fun promoApplyCode() = assertNoCode("Mega Sale is live! Apply code WELCOME50 at checkout. Shop now: myntra.com")
    @Test fun promoNumericCodeRs() = assertNoCode("Flat Rs 500 off on orders above Rs 1999. Use code 7788 today only!")
    @Test fun promoCashbackCode() = assertNoCode("Get 10% cashback with code PAY10. Valid till Sunday.")
    @Test fun promoDealOfTheDay() = assertNoCode("Deal of the day: code 482913 unlocks free delivery. Order now!")
    @Test fun promoSenderIndia() = assertNull(OtpExtractor.extract("Your code 482913 is ready to use on your next visit", "VM-MYNTRA-P"))

    // Real codes next to promo words still go across.
    @Test fun otpWithCashbackFooter() = assertCode(
        "482913",
        "482913 is your OTP to log in. Do not share it. Get 10% cashback on your next order!",
    )
    @Test fun verificationThenCoupon() = assertCode(
        "123456",
        "Your verification code is 123456. Use code SAVE10 for 10% off your next order.",
    )
    @Test fun transactionalSenderIndia() = assertEquals(
        "839201", OtpExtractor.extract("839201 is your OTP for login. Valid for 10 mins. Do not share.", "AX-HDFCBK-T"),
    )
    @Test fun promoSenderWithoutSuffixStillWorks() = assertEquals(
        "839201", OtpExtractor.extract("839201 is your OTP for login. Do not share.", "AX-HDFCBK"),
    )
}
