# Mined evidence: session A (2026-10-18 → 2026-10-25, conception + v1 build)

Source: first and longest session (377 user turns, 5 context compactions). The very first turns (the original brainstorm, from 2026-10-12 onward) survive only as verbatim user quotes inside the compaction summary at 2026-10-18; dates for those are given as "≤10-18 (pre-session)".

Note on the device: early summaries say Nothing Phone (3a) Pro; on 10-19 the build tooling identified it as a Phone (4a) Pro (model A069P, Android 16, 1260×2800, 120 Hz). Mac: a MacBook Air.

---

## 1. Problem & audience

- [≤10-18 pre-session] The origin idea, in the designer's words: "i want to build a kde connect app but with better UI and UX and also slightly towards for nothing phone users i want that app to use with my mac so there is no connection between phone and laptop for every otp message or call or any file shares i wanna make it ease". The pain: an Android phone and a Mac don't talk to each other, so every OTP, call and file share means picking up the phone.
- [≤10-18] Reference tool: KDE Connect. It works, but the UI/UX is the gap. The pitch was KDE Connect-level capability with a designer's polish.
- [≤10-18] Audience widened straight away from "me" to everyone: "i want to make app for all the android users but a sliightly more features fior nothing user… thats the main prupose". Answers to the scoping questions were "all countries" and "yes im alone".
- [≤10-18] Nothing-specific features are framed as community fun, not the core: "nothing is just an extra features like using of glyph matrix… i want to do something for nothing community and make fun for people like us".
- [≤10-18] Competitive scan. The designer asked "any competition apps that people regularly use" and then judged "android meld is a bit strong competition" (Android Meld has phone data searchable from the Mac). That set the bar.
- [≤10-18] Later research rounds named by the user: AirSync ("understand what different and more we can from airsync"), then LinkMyMac and Bounce, with an instruction to dig through Reddit replies for gaps people complain about.
- [10-19] Gap research (Reddit and X were blocked, so the sources were HN, AirSync and KDE Connect GitHub issues, and 2025–26 reviews). Ranked gaps:
  - (1) OTP codes on Android 15+ are redacted from notification readers;
  - (2) the top complaint about every rival is that it doesn't reconnect after the Mac sleeps or changes Wi-Fi;
  - (3) browsing phone photos from the Mac;
  - (4) media control both ways;
  - (5) one-click hotspot;
  - (6) Focus sync;
  - bigger projects: mirroring (AirSync charges for it), away-from-home relay, RCS (blocked).
  - Rival mistakes to avoid: battery drain from keep-alives, Android killing transfers, discovery failing on networks that block it.
- [10-19] The user's standard for launch: "make sure this is gonna be launch for all the people who is using andorid not only me". This triggered OEM-specific background-kill handling for Xiaomi, Samsung, Oppo/Realme/OnePlus, vivo and Huawei/Honor.
- [≤10-18] Core promise: "always connected" with one-time setup. In the user's words: "i dont want them to setup each and everytime".

## 2. Constraints

- [≤10-18] Solo and new to development: "im not sure whats diff in swift and kotlin im new to dev i wanna learn in the process". Later: "hey dont tell each step… lets dig it in dev part".
- [10-19] No budget: "i am not releasing in playstore cause i dont have money for it". The plan at that point was APK + DMG on GitHub for about 2 months ("after sometime i will get playstore dev id"), with F-Droid suggested. That plan later changed to the Play closed test.
- [10-19] Mac without the $99 Apple Developer fee: ad-hoc signed DMG, so users go through right-click › Open or Privacy & Security › Open Anyway. Notarization was listed as an open launch item.
- [10-19] Android developer verification applies to sideloaded APKs too. Enforcement started 2026-09-30 in 4 countries and goes worldwide in 2027.
- [10-18] Android 15/16 redacts OTPs in other apps' notifications (e.g. Gmail). The only exemption is RECEIVE_SENSITIVE_NOTIFICATIONS (signature|role). The COMPANION_DEVICE_COMPUTER profile is signature|privileged, so it's unavailable to a sideloaded/Play app. The WATCH profile was technically possible but "misleading", so it was rejected. Result: SMS codes always work; Gmail codes often don't. The honest answer was put in the feature list.
- [10-22] Android 13+ can't read the wallpaper image without MANAGE_EXTERNAL_STORAGE (Play-restricted), and live wallpapers have no image at all. So the Mac card can't show the phone's real wallpaper, while the phone can show the Mac's (macOS allows it). A photo-picker workaround was offered; the user said "never mind just leave it like this".
- [10-19] Notification access is the one permission no app can grant in-app; it must go through Android's own settings page.
- [10-19] Android can't grant or revoke its own permissions. Solution: an app-level feature switch layered over each OS permission (see Decisions).
- [10-19] Glyph SDK licence forbids redistribution. The AAR is kept local and git-ignored; GitHub/F-Droid builds compile without Glyphs.
- [10-19] Trademark. Apple's logo can't be used ("Apple went after a small recipe app called Prepear just for using a pear shape"); "Android"/"Apple" can't appear in the name; the Android robot can be used with credit but not as one's own brand. Name note: "Lync" was a Microsoft product name, so a trademark search was recommended.
- [10-19] App ID is permanent once on Play. It was changed from the working ID to com.santhoshsunkara.lync while that was still free to do.
- [≤10-18] No server, no cloud, no accounts. Everything is local Wi-Fi with E2E encryption. Privacy wording correction (10-23): each device keeps pairing keys, settings and recent codes locally, so the honest claim is "nothing leaves your devices, no account needed" rather than "we store nothing".
- [10-23] Off-Wi-Fi: the user asked "when its not connected to same wifi still… otps will arrive right?" Answer: no. This led to a Bluetooth LE fallback: range about 10 m, uses keys from the one-time Wi-Fi pairing, carries only codes, calls and notifications.
- [10-19] Mac notch: only some Macs have one, and "some people already using there notch for different purpose". So menu bar mode is a first-class alternative (see parity).
- [ongoing] Device-safety constraints the builder kept while testing on a personal phone:
  - only screenshot or tap when the app is in front;
  - never press system Back;
  - delete any capture containing private content;
  - don't install during a call;
  - test the Mac only with a separate test copy on a different port/name so the real pairing is never touched.

## 3. Decisions

### Product scope
- [≤10-18] Feature set:
  - OTP to the Mac and SMS on the Mac (dual SIM);
  - calls;
  - files and photos via a "Send to Mac" share sheet;
  - mirrored notifications from user-chosen apps, with reply;
  - media control, links, find phone, clipboard;
  - notch UI plus a menu bar mode;
  - Glyph and widgets as extras.
- [≤10-18] Screenshot auto-send was cut: "screenshot doesnt required".
- [≤10-18] Share flow, user spec: from the Android share sheet, "a small popup… while we are sending… and when it pasted in the notch… show added to mac" as a success message.
- [≤10-18] The notch was the user's own idea: "how user find all the photos shared or otp received i wanna show them in notch of their macbook".
- [≤10-18] Surfaces considered: "we will consider chip next to text field one along with notch… one more option like menu bar or edge shelf… cause some people already using there notch". The OTP chip next to code fields (via Accessibility) was proposed but not built in v1.
- [10-19] Notch ↔ menu bar is a user-switchable setting ("give options to let user switch the app from notch to menu bar and vice versa"). It became a Settings chip pair, Notch | Menu bar, with distinct icons after the audit (the Notch option got a laptop icon so it no longer looked like Menu bar).
- [10-19] Drag-to-send parity: "not only notch it should work with menu bar also". Dragging files anywhere makes the notch glow mint with "Send to <phone>". In menu bar mode the menu bar icon glows instead. A drop zone opens when the files come near.

### Files and clipboard model (the designer's strongest recurring rule)
- [10-19] "when images or file are shared from phone to mac it directly shouldnt be downloaded in the mac it should only copy to clipboard and should show a button to download and also copy". Files go to a private inbox and onto the clipboard (a single photo pastes as an image). Copy/Save buttons; Save moves files to Downloads › From Phone; unsaved files are deleted after 24 h. Phone copy changed from "Added to Mac" to "Copied to your Mac".
- [10-22] Misread as "save directly to Downloads", so auto-save was shipped by mistake (see Pivots).
- [10-23] Restated firmly: "as i mentioned before we dont the files or images directly gone into downloads folder… it will be copied to the clipboard of mac so they can just click command v". Reverted to clipboard-only. The card reads "Copied · ⌘V to paste", then "3 photos ready to paste". The asymmetry was explained: Mac → phone still saves to Downloads › Lync, because Android can't paste files from the clipboard.
- [10-19] Every OTP lands on the Mac clipboard automatically, from three sources: the SMS broadcast, an SMS-inbox ContentObserver rescan (codes fresh within 5 min), and notifications. Dedupe window 3 min. The clipboard clears after 60 s, but only if the user hasn't copied something else. After the audit, the previous clipboard is restored.
- [10-23] OTP notch popup shows for only 1 s: "anyway it is going to copy to clipboard right so need to be there for long time only for otp not for files or any other sending or calls". VoiceOver users keep a longer time.

### Pairing
- [10-19] QR pairing was the user's idea: "i want to connect with QR what do u think will it be easy". It replaces a 6-digit-code + Bonjour-list flow.
  - Why: works on networks that block discovery (the QR carries the address), is more secure (it carries the Mac's public key), and is faster.
  - Spec: one-time token valid 2 min (refreshed every 110 s), single phone, cancelled when the panel closes; HMAC proof.
  - Scanner: CameraX + ZXing, chosen so it works without Google Play Services.
- [10-19] "QR works, add all IPs too". The QR lists every usable IPv4 (Wi-Fi/Ethernet first). The phone races them all and keeps the first that answers.
- [10-19] A bug audit found that a man-in-the-middle could fake a matching 6-digit code. Pairing protocol v2 is commit-then-reveal on both sides; existing pairings kept working.
- [10-22] When no phone is connected, the Mac card shows the QR instead of a device picture ("it should show qr code instead of device image").
- [10-25] On disconnect, show only the pairing code, not the old phone's card: "no need to show this because what if users wants to connect another device".

### Settings
- [10-19] "all the settings toggle i should be able to change in app it shouldnt open my settings app". Each toggle is the app's own on/off over the OS permission:
  - Turning on shows the system popup inside the app.
  - Turning off simply stops the feature.
  - "Finish setup" no longer nags about features switched off on purpose.
  - Notification access is the single unavoidable exception.

### Visual direction (sequence in Pivots)
- [10-19] Final direction: Material 3 Expressive with Material You colour. The user chose violet from a Google podcast-app reference ("take this as design reference… study the language"), then "lets do like material color matches ur wallpaper color theme only".
  - Always dark; the gradient runs from wallpaper colour to near-black.
  - Pale pill buttons, see-through chips, floating dark pill nav with icons only.
  - Sentence case.
  - The nav bar is tinted from the wallpaper too ("yes tint the nav bar too").
- [10-19] "remove all caps text anywhere u used in mobile and mac": the no-all-caps rule went into DESIGN.md.
- [10-18] Font: Figtree, picked from 6 OFL fonts (Geist was the suggestion; the user overrode it with "figtree"). The variable font is 62 KB vs Inter's 877 KB; letter-spacing is set to half of Apple's values.
- [10-23] Galindo for the wordmark ("use galindo font for the wordmark") and the big page titles ("use galindo for the title too in the app"), in both apps. Figtree stays for body text.
- [10-18] Icons: Phosphor (filled in nav/tiles, bold outline for small buttons), generated into Compose vectors.
- [10-19] Codes icon: a pill with six dots in two groups (••• •••), "like a hidden code in a field", replacing a padlock. A dots-only version read as a "more" (…) icon, so the pill won; the padlock remains only for the Mac-locked state.

### Brand colour and theme logic
- [10-22] Brand = mint. Rule (user): before any phone connects, the Mac uses the brand colour; once connected, it uses the phone's wallpaper colours. 10-22 follow-up: "whenever mac isnt connected to the phone immediately the color theme should go back to the brand color". The ThemeStore switches to brand on disconnect and animates every change.
- [10-19] The Mac app follows the phone's theme: the phone sends two colour seeds; the Mac ports the same HSL derivation so both match.
- [10-19] Monochrome palettes (saturation < 0.12) render as greys on both apps rather than being forced to a hue.

### Home / Mac card
- [10-18] Brief: "design the … macbook air is connected card some innovative something more cool". Result: a live miniature MacBook with the Mac's real wallpaper, lock screen when the Mac is locked, a green "camera light" in the notch while connected, chips for battery, latency (from the heartbeat ping) and connected time. A notch "hop" animation runs when something arrives.
- [10-20] The Mac panel mirrors it with a cut-off phone card ("i want the macbook in the card cut off like that"). Parity: each app shows the other device.
- [10-20] "instead of just showing phone is paired with mac we have to do something better". Five concepts: Bridge, On the desk, Today together, Handshake, Mac panel. Bridge (devices joined by a mint thread) was built, then removed on 10-22 ("remove the animation at top that phone and passing green line").

### Tech stack (the designer asked "what framework")
- [10-22] Two native apps, no cross-platform framework, "because the notch, the menu bar, reading SMS and the Glyph lights all need deep system access".
  - Android: Kotlin/Compose, Material 3.
  - Mac: Swift/SwiftUI on AppKit, SPM, macOS 14+.
  - Link: custom protocol over TCP with Bonjour, X25519 + HKDF + ChaCha20-Poly1305, no server.

### Distribution and ownership
- [10-19] Signing key created outside the repo. Store assets: 512 px icon and 1024×500 banner. PRIVACY.md (no servers, no tracking) and PLAY_STORE.md (listing text, data-safety answers, permission explanations).
- [10-19] Ownership moved to the designer's own name everywhere: app ID, copyright, signing key CN, git author. Commit history was rewritten and force-pushed.
- [10-20] "make sure nothing has claude mark in it and no credits taken". All attribution trailers were removed from history; a 47-item, 8-section pre-ship checklist was created (ownership, secrets, security, "does it actually work", privacy/legal, accessibility, distribution, after launch).
- [10-21] A "Lync Preview" build type (own app ID, always sample data, about 4 MB) for sharing the UI with friends without a Mac.

## 4. Pivots and failures

- [10-18 → 10-19] **Liquid Glass → removed.**
  - The user first asked for an "exact Apple iOS 26 Liquid Glass" redesign: a 13-property study and a DESIGN.md standard, built with a backdrop/lens library.
  - First attempt was "too frosted", like "white plastic"; it was retuned.
  - Stress test: frames took 22–26 ms against an ~8 ms budget for 120 Hz, and the GPU spent about 17 ms per frame on glass.
  - Then the user rejected the look itself: "nah nah i want to make it look like fun app not apple design with colors like material design".
  - Glass was removed entirely, which also removed the main render cost.
- [10-19] **Home style search**, rounds rejected in order:
  - three directions (Sorbet / Midnight pop / Nothing remix);
  - "no need to be nothing style something materialistic";
  - M3 Expressive cookies/clovers → "nah not beautiful more fun and make it look clean";
  - stickers + tilt → "nah use only colors and make it look minimal but clean and more fun give 6 diff styles";
  - six colour styles → "something very minimal";
  - four minimal ones → the user supplied a reference ("take this as design reference") → "violet one looks good" → Material You wallpaper colour.
  - Roughly 7 rounds in about an hour (03:35–03:59).
- [10-19] **Wallpaper colour bugs.**
  - (a) The colour field key "t" collided with the message-type key, so the Mac silently dropped theme messages. A Swift test phone hid it because Swift orders fields differently. Renamed to "a"; PROTOCOL.md now warns never to reuse "t".
  - (b) A grey palette (#777777) showed as deep red, because forced saturation turned grey into hue 0.
  - (c) The phone's system palette was a monochrome preset, so the app now reads WallpaperColors directly (chroma ≥ 0.12) and refreshes on wallpaper change.
  - (d) Java had gone missing from the build setup, so "installed" builds were silently stale.
- [10-19] **Naming.**
  - The working name was rejected: "no wallhop is not the name".
  - Six candidates were checked for clashes (Ferry, Lob, Boop, Tote, Wren — taken, Notchy).
  - The user asked for a logo "combining something fun with android and apple logo"; this was declined on trademark grounds ("i need apple company logo nor apple").
  - The user then chose the name: "i want to name the app 'Lync'".
- [10-19 → 10-23] **Logo journey** (one of the richest pivots):
  - Woven phone + Mac chain links. Rejected: the logo-design library showed interlocking links are a category cliché (Squarespace, Svelte, Authy, Losant).
  - Concepts A–C (phone-on-Mac L letterform, notch drop, notch buddy mascot) → "give me 4 more".
  - D–G (shared space, ping, lync wordmark, hop) → "lame something better something clean". Hop "kept reading as headphones or a person icon".
  - "notch buddy… instead of that ghost i want that look like android face". The droid read as a cow/deer because of the bar "ears", fixed with a thin edge-to-edge bar.
  - The user sketched an upside-down droid head hanging from the notch bar → rebuilt with geometry: head circle centred on the bar line (the sketch was 62/2000 units off), eyes R/12 at ±0.45R, antennae at exactly 30° (an audit caught a ~1° error), audit score 98–99/100.
  - Palettes → "choose forest" (Forest #0F2E24 + Mint #7FE3B0). A full kit was built and shipped.
  - v4 with a filleted neck from the user's reference.
  - Then: "change the logo thats looks like native android logo not looking good". Three non-robot directions (Gap L, ly monogram, two linked icons).
  - 10-22: after the chain-link animation won, "based on that we have to redesign the logo". Brief: "very minimal… should convey meaning… premium", using a podcast-app icon as the bar → "i just want to show one link singular link" → a two-hook link reference → "mint looks good" → "deep mint… not too flat" → "rounded tube looks good".
  - Final: the rounded-tube two-hook link on deep mint.
  - 10-23: "make sure… the link icon isnt very big and occupying complete squircle". The link was scaled to 0.74 (about half the tile width). Rebuilt as editable components in Figma with Galindo lockups.
- [10-22] **Connect animation**, through 4 rounds:
  - 10 device-based ideas (sonar notch, droid wake-up, handshake…);
  - "no need to use mac and mobile… think as a motion designer and haptic designer": 12 abstract ideas with haptic scores;
  - "chain link one is looking better" → 8 chain variants;
  - "one looks good but still something is off its not giving wowwww feeling" → a craft pass (table in Craft);
  - "playful one looks good" → rebuilt with the final link → 6 premium variants → "1 is looking good" (Hook and catch) → shipped as LinkCatch on both platforms. It replaced the pairing tick and the status dot.
- [10-22] The link rendered "very dull like white" in a screen recording; the user clarified "not text the link icon itself look washed out". Fixed with mint tube shading; the waiting hook is muted grey-green and lights to full mint on catch.
- [10-22] Auto-save to Downloads was shipped from a misread, then reverted on 10-23 (see Decisions). The designer had to restate the rule three times (10-19, 10-22, 10-23).
- [10-19] **See-through sheets.** Every popup was stuck partway through its fade-in (an animated "appear" value that stalled), so Home text and the tab bar showed through. All overlay fades were removed; sheets became solid.
- [10-19] **Notch hover → click.** "when i click notch only it should open not while hovering". Hover-to-open was removed; right-click menu and file drop kept.
- [10-19] **Drag-to-notch drop silently failed.** The "Drop to send" hint card opened on top of the drop sensor, so drops landed on a view that didn't accept files. Found via logs: the pasteboard was read at drag time with no drop afterwards.
- [10-19] A test copy made the real phone forget its Mac: it tried other-named Macs and got "unpaired". Fixed in the protocol (the unpaired reply now carries the Mac's public key; the phone only forgets when it matches). A bug audit also found "anyone on your Wi-Fi could make the phone forget its Mac".
- [10-18] Activity rows: swipe-to-delete was removed because it fought the new swipeable filter pager. Delete moved to long-press with Undo.
- [10-18] The pager only swiped where content existed: "only working when swiped on text only if nothing is there". Fixed with a min height reaching the tab bar.
- [10-23] Sub-page transitions:
  - The video showed a black gap: Settings vanished about 60 ms after the tap and a spinner popped in.
  - First fix: push with parallax. Then crossfade + drift like the tabs (about 0.2 s).
  - The user: "very very quick and fast make it smooth". Slowed to 380 ms in / 300 ms out, drift 16 → 24 dp, ease cubic-bezier(0.23, 1, 0.32, 1). The app list is preloaded so the page arrives filled.
- [10-25] Mac hover micro-motion:
  - The user asked for Telegram-style icon motion.
  - A generic bounce came first, then per-icon motions matched frame by frame to the user's 44 fps recording (bell swings 15°, arrow slides, pencil wiggles).
  - Feedback: "no need… for player ones and also back button and also it is kind of playful i need smooth and very minimal movement".
  - Final: bell tips 7°, arrows 1.5 pt, pencil 5°, refresh 40° / settings 30°, everything else grows 7%; about 0.4 s, no overshoot; play/pause, prev/next and back stay still.
- [10-25] Onboarding v1 → v2 → v3 (see Craft/Feedback). A request to paste real competitor screenshots into the canvas was declined as copyrighted; links to Mobbin/Screensdesign/Page Flows were offered instead.
- [10-19] The Bridge/connected-concept build was later stripped back to "just the device" on both sides.

## 5. Feedback

### Self-testing by the designer (short quotes)
- [10-18] "call showed im able to pickup also but not able to cut it" → decline fixed by pressing the call notification's own decline action (Android 16's TelecomManager.endCall fails silently).
- [10-18] "back and next doesnt work in music control" → fixed by dispatching media key events.
- [10-18] "icons of apps are wrong in the setting" → a reused list row kept the previous app's icon; rows were also made lazy, which fixed a memory spike.
- [10-19] "this is how copied is showing" (the Mac showed only "…e it runs."): selectable Text on macOS scrolls to its end when clicked. Selection was removed; Copy shows a ✓.
- [10-19] "remove unnecessary text… 'text for your mac' on top of field". Removed duplicate labels, duplicate newest items (Latest card + first Recent row), and wordy subtitles ("Copied on your Mac · save it there if you like" → "Copied on your Mac"). Also corrected a false footer ("Only one-time codes leave your messages").
- [10-22] "in mac the blue outline is appearing for recent files cards" → the system focus ring was disabled on those rows.
- [10-22] "why i cant take screenshots on mac app" → Mac windows were deliberately excluded from capture (they can show codes and messages, including in Zoom/Meet sharing). Added the setting "Hide Lync in screenshots and screen sharing", on by default.
- [10-23] Screen-recording review ("check this video frame to frame"): 14 issues found in a 61 s video, 11 fixed:
  - the keyboard stayed up after Send text closed;
  - the card said "just connected" 2 min later;
  - toasts covered titles and followed the user across tabs (toasts moved to the bottom and clear on tab change);
  - two Settings titles at once;
  - a pointless "Clear older than a week";
  - a sheet starting half-visible.
- [10-23] "when i open mac detail and swipe down to close a small glitch" → a snap-back after drag-dismiss was removed.
- [10-23] Sending screen edits (user): "remove the sent sending top left container remove a video of just show the total file size beside the percentage and remove progress bar how much speed and how much left all".
- [10-23] "titles like home your mac send to mac recent those fonts arent changed" → Galindo applied to the section titles too.

### Audits
- [10-18] **Stress-test audit**, 8 scenarios hammering the app, run1 → run3:
  - tab-spam jank 21% → 11% (p99 150 → 61 ms);
  - filter spam 24% → 1.6%;
  - idle ~415 redraws / 5 s at ~126% CPU → 1 redraw / 10 s;
  - 0 crashes, 0 ANRs;
  - test codes 14/14 delivered;
  - memory peak 302 MB, then 203 MB on the optimized build;
  - optimized build: tab spam 0.7%, scroll 2%;
  - cold start 0.7–1.25 s.
  - Found and fixed: an Activity tab crash (null context), constant idle redraw, tab rebuild on every switch, glass layers.
  - Verdict: "stability and battery are ready to ship. Fix smoothness and memory".
- [10-19] **Pre-release review** with five reviews: Mac design (5 serious, ~15 minor), Mac bugs (19), Android screens (4 design + 20 bugs), Android link/data (18). Highlights:
  - fake-pairing-code MITM;
  - Wi-Fi forget attack;
  - crash with no SMS app;
  - phone numbers like 1-888-… copied as codes;
  - codes after brand names missed;
  - false success messages (texts and files now wait for an ack).
  - 55 files changed, 38 tests pass. Reconnect after an app restart: 3 s on the phone side, 6 s on the Mac side.
- [10-19] **Lint-for-other-phones pass**: "Ring my phone" would crash on every phone (missing VIBRATE) and never vibrated on Android 10–11. Pairing keys excluded from backup and transfer. targetSdk 36.
- [10-19] **Screenshot-every-screen audit**: 27 phone screenshots in sample-data mode (installed-apps list blurred) and 17 Mac renders.
- [10-19] **Full UX + accessibility audit** (published):
  - Verdict: core use works; weak around first minutes, Mac-away state, screen-reader/keyboard users, and bright wallpapers.
  - Top items: no setup after pairing (about 22 taps to turn everything on, hint below the fold); Mac app invisible on first launch in notch mode; a second share silently cancelled the first; white text on yellow/green/orange wallpapers at 2.1–3.0:1 vs 4.5:1 required; Mac cards not read by VoiceOver and gone in 4–8 s; the Mac said a code was on the clipboard for 5 min when it was wiped at 60 s; no TalkBack headings; "isn't connected" with no reason.
  - Fixes: about 29 Android + 32 Mac items. Guided setup flow, transfer queue with progress notification, contrast-safe colours on any wallpaper, offline card with Try again, ⌥⌘L hotkey, panel opens on first launch, previous clipboard restored. 64 tests (23 new).
- [10-22] **Code review** found 7 bugs: QR invalidated by a closing older QR, double/invisible Mac haptic buzz, stuck link squash, stale accent colour, always-live pairing code, haptic ignoring the touch-vibration setting, off-centre waiting link.
- [10-23] **Animation audit** (60 fps request): HIGH items were the ⋯ menu re-measuring every frame, the mini-notch animating real size, and progress bars animating width on a spring that never settles. Fixed by drawing with transforms; Home pauses under the sending screen; Liftoff reuses paint objects. Mac: hotkey reveal took 0.6–0.7 s to become readable; LinkCatch redrew at 60 fps while disconnected for invisible 0.2 pt movement.
- [10-23] **Onboarding PM review** (the user: "make an audit like you are a product manager… how users will feel"):
  - squashed main buttons;
  - inconsistent sample data;
  - personal details in screenshots;
  - no moment of success after pairing;
  - three colour schemes at once.
  - Confidence-curve chart; the biggest dip was on Pair for users without the Mac app.
  - 16-change fix plan; P0 + P1 fixed, adding a "You're linked" screen.
- [10-25] **Error-message audit**, from the user's rule: "subtly tell them why the error coming in 3 4 words and tell them what they should do". The user's own example: pairing with Wi-Fi off showed "Couldn't pair · The Mac didn't respond in time"; it now reads "Not on the same Wi-Fi · Connect both to the same Wi-Fi and try again" with a Wi-Fi settings button.
  - 44 cases (20 phone, 24 Mac). Raw text like "EHOSTUNREACH" and "Frame too large: 1213486160" removed. Reset-Mac infinite retry fixed.
  - Shared error codes between apps, so "1 of 3 didn't arrive" became "Mac is out of space" / "2 of 3 sent", with Try again resending only the failed files.
  - 11 new wording tests.
- [10-25] Senior-dev cleanup pass over every file (read all 31 Swift files). Later recorded as postponed until the closed test ends.

## 6. Craft details

### Motion and haptics
- [10-22] "Wow" craft pass on the chain-link animation, before → after:
  - three swapping objects (spinner → ring → links) → one continuous object;
  - three timed steps → one gesture (wind-up → throw → impact → settle);
  - fixed easing → a real spring with overshoot;
  - added a 90 ms anticipation pull-back and a 130 ms squash on the impact frame;
  - the haptic click moved from ~300 ms after contact to the exact impact frame (~240 ms), computed from the spring;
  - tilt follows on a separate, slower spring.
- [10-22] LinkCatch spec:
  - 80 ms wind-up to apart + 8, then spring (damping 0.58, stiffness 130);
  - at contact: click haptic (CLICK 1.0 + TICK 0.35 + TICK 0.18), squash, lit, glint;
  - the soft hook lights up on connect;
  - Mac uses NSHapticFeedbackManager;
  - pauses when hidden or under Reduce Motion.
- [10-23] **Liftoff file-transfer animation**, from the user's sketch ("like rocket launching… very premium and smooth"):
  - 6 variants → 6 Liftoff variants → "the first version itself looking good".
  - The link crouches, hovers on thrust with speed lines, then blasts off and lands with a click on completion. Launch 260 ms, done 1150 ms.
  - Phone gets its own sending screen ("a separate screen should appear with very premium look"): Home scales to 0.92 and dims; a 64 sp percentage plus total size; a file thumbnail chip (video play mark and duration, fanned photo stack); Cancel → Done.
  - Receiving on the phone is a small top banner, not a takeover ("it doesn't take over your screen for something you didn't start").
  - Mac notch card plays the same animation in both directions.
  - "show what we are sending… everywhere": real thumbnails on both devices.
- [10-19] App-wide micro-animations ("smooth animation like all over the mac and mobile"):
  - odometer-rolling code digits;
  - copy → check;
  - rolling live numbers;
  - list insert/remove;
  - shake on failure;
  - the panel grows out of the notch;
  - the notch swells on drag-over.
  - Nothing animates while idle; Reduce Motion gives fades.
- [10-22] Mac Copy: only a smooth mint tick (doc → checkmark symbol replace, reset after 1.4 s), no toast, no size change. The user: "only the tick should come and disappear that too very smoothly".
- [10-23] Motion tokens:
  - Android durations: Fade 200, Quick 150, Highlight 250.
  - Mac WMotion: press 0.22/0.7, snappy 0.28/0.82, smooth 0.38/0.86.
  - Rules: ease-out, under 300 ms for UI, never animate from scale 0 (pops now start at 85% instead of 50–60%), exits faster than entrances.
- [10-19] Glyph:
  - Glyph-light phones pulse twice on connect and keep pulsing while ringing.
  - Glyph Matrix phones (Phone 3, 4a Pro) show the droid, drawn pixel by pixel at 13×13 and 25×25. It blinks on connect and bobs while ringing.
  - Only plays after 2+ min disconnected, to avoid flicker on short drops.
  - The settings section only appears on Glyph phones.

### Copy rules
- Sentence case only, no all-caps (10-19).
- Remove eyebrow/overline labels (10-25: "lot of unnecessary text and unnecessary eyebrow text remove all these").
- Onboarding: headlines of 5 words or fewer, plus one line of 10 words or fewer.
- Errors: a 3–4 word reason, then one next step, then a fix button.
- Final onboarding lines:
  - "Your phone, on your Mac."
  - "Codes, already copied."
  - "Send it. Paste it."
  - "Calls, on your Mac."
  - "Same code on your Mac?"
  - "You're linked."
  - "Let Lync find your codes." / "Only the code goes to your Mac, never the message."
  - The Mac's first step: "Lync lives here."

### Onboarding (v1 → v3)
- [10-23] v1 plan: 10 phone screens + 3 Mac screens. The user: "i dont want it to be long and i am fine if users wants to skip it and… real app screenshots… like a proper premium application" → 7 screens with real renders.
- [10-25] Research applied:
  - NN/g study: 70 users; tutorial readers were no more successful (91% vs 94%) and rated apps harder (4.92 vs 5.49/7).
  - Google: explain each permission in context.
  - Target about 60 s.
  - References: Shiftr (true black, one accent), Zerocam (one object morphing), Aave (fixed layout), Opal (one glow), Raycast (have users press the hotkey rather than read about it).
- [10-25] v3 "Clean":
  - pure black, mint the only accent;
  - one object per screen, layout locked, each animation plays once;
  - 4 skippable intro slides, then Pair (camera frame, "Get Lync for Mac"), code tiles, "You're linked" with a ring of light (auto-advances after ~2 s), and a single permission ask (codes) with "Another time";
  - the rest are asked later in context.
  - Mac: two steps; pressing the real ⌥⌘L advances, with a haptic.

### Other
- [10-19] The Mac app is hidden from capture by default; it's a privacy feature.
- [10-19] Wallpaper gradient was validated against Spotify, YouTube Music and Apple Music (artwork colour fading to near-black).

## 7. Shipping

- [10-19] First GitHub push: a public repo with the apps, brand kit, Play prep and Glyph. Checked that no keys, password, Glyph SDK or test screenshots went up. A licence was still open (GPL-3.0 vs Apache-2.0).
- [10-19] Signed release AAB + APK 1.0.0, targetSdk 36, minSdk 29 (Android 10+). Mac: universal (Intel + Apple silicon), ad-hoc signed DMG.
- [10-19 → 10-25] Commit cadence: initial → Glyph → Home card → pre-release fixes → motion → sheets/notch → audit fixes → code icon → ownership. 10-25: one commit of 94 files, "Onboarding v3, clear error messages, smoother motion, Bluetooth backup".
- [10-21] Shareable preview APK (sample data, separate app ID) for friend feedback.
- [10-23] Bluetooth LE fallback was built in a parallel session and shipped in the 10-23 phone build. At that point it was untested on devices; the user later confirmed it "worked".
- [10-25] Project moved to a durable folder (~/Documents/Lync) from a temporary session workspace.
- Brand assets: icons regenerated from one script (icns, adaptive/monochrome/notification icons, menu bar 18 pt, Play 512 px); Figma logo sheet with components and size instances.

---

## Best story moments

1. **The founding sentence (≤10-18):** a designer with a Nothing phone and a Mac wanted "KDE Connect but with better UI and UX", built it alone while "new to dev", and widened it at once to "all the android users… all countries".
2. **Killing my own Liquid Glass (10-18 → 10-19):** wrote a 13-property spec, built it, measured 22–26 ms frames against an 8 ms budget, then said "not apple design… fun app" and deleted it. The perf problem disappeared with it.
3. **Seven style rounds in 25 minutes, ending on a reference (10-19):** "use only colors… something very minimal" became Material You from your own wallpaper, and the Mac app inherits the phone's colours over the link.
4. **The clipboard rule I defended three times (10-19 / 10-22 / 10-23):** "it will be copied to the clipboard of mac so they can just click command v". This is the product's core interaction, and the protocol doc had it right while the code drifted.
5. **The logo that went from droid to one link (10-19 → 10-23):** about 20 concepts. Chain links were rejected as a category cliché, the user's own sketch was rebuilt to exact geometry (30° antennae, head centred to the bar line), and it ended as "one link singular link", a rounded tube on deep mint. The connect animation, logo and haptic became the same object.
6. **Making a haptic land on the frame (10-22):** "its not giving wowwww feeling". The fix was anticipation, a squash, and moving the click from ~300 ms late to the exact impact frame.
7. **Liftoff (10-23):** a rough sketch of a "rocket launching" link became the transfer system. The phone gets a premium sending screen; the receiver gets a quiet banner, because "it doesn't take over your screen for something you didn't start". Speed, ETA and progress bar were cut by the designer.
8. **Errors in four words (10-25):** the designer's own failed pairing ("Couldn't pair · The Mac didn't respond in time") became a 44-case audit and shared error codes across two apps: "Not on the same Wi-Fi · Connect both to the same Wi-Fi and try again".
9. **A PM review of my own onboarding (10-23 → 10-25):** a confidence curve and NN/g evidence (91% vs 94%) cut it from 10 screens to 4 skippable slides, one permission, and a "You're linked" moment.
10. **Notch and menu bar as equals (10-19):** "some people already using their notch". Every notch behaviour, including the drag glow and drop zone, was given a menu bar twin.
# Mined evidence — batch B (2026-10-23 → 10-26, 2026-11-06 → 11-08)

Sources: three session extracts (10-23→10-25; 10-25→10-26 incl. Figma + onboarding v3; 11-06→11-08). Personal data (pairing codes, device addresses, Mac name, real codes, contacts) deliberately left out.

## 1. Problem & audience

- [2026-10-23] Users not on the same Wi-Fi got no OTPs. The designer asked whether codes arrive off-Wi-Fi; the answer was no, so a Bluetooth LE fallback was started. Pairing once on Wi-Fi creates the keys; after that codes, calls and notifications work over BLE while the devices are near each other.
- [2026-10-23] No accounts, no servers. The designer confirmed "no login or signup". The privacy wording was made more precise: "nothing leaves your devices, no account needed", not "we store nothing", because pairing keys, settings and recent codes do stay on each device.
- [2026-10-23] Files from the phone should not land in Downloads. The designer's mental model: "it will be copied to the clipboard of mac so they can just click command v". The core promise is ⌘V-to-paste.
- [2026-10-25] Overview for explaining the project: two native apps. Android is Kotlin + Jetpack Compose + Material 3 (~65 files, ~15,600 lines, Android 10+). Mac is Swift + SwiftUI + AppKit for the notch and menu bar (~31 files, ~11,000 lines, macOS 14+). No Dock icon. Bonjour discovery, TCP, QR pairing plus a 6-digit confirm, X25519/HKDF/ChaCha20-Poly1305 end-to-end encryption, BLE backup. Files and texts wait for Wi-Fi.
- [2026-10-25] Competitive framing in the PM review: Phone Link is the direct competitor, and "a reminder that long permission walk-throughs lose people". KDE Connect and Link to Windows were cited as Play-approved precedents for the SMS companion exception.
- [2026-11-07] AirSync was identified as the closest open-source rival (QR pairing, notifications, clipboard, paid mirroring tier). The designer shared AirSync's onboarding screens and asked "what differently we are doing… and whats the best way".
- [2026-11-08] The launch film opens on the question "Why should only iPhone and Mac users have all the fun?". This is the audience thesis: Android owners with Macs.

## 2. Constraints

- [2026-10-25] Play SMS/call-log policy. The PM-style review first flagged SMS as a launch blocker, then corrected itself: Play has a connected-device companion exception (Link to Windows and KDE Connect use it). SMS Retriever only catches messages carrying the app's own hash, so bank codes never match. SMS User Consent needs the app open and a tap per message. Neither fits.
- [2026-10-25] Plan A: submit as a companion with a Permissions Declaration Form and a video of a text and a call arriving on the Mac, leading with calls and texts ("reading texts only to find codes is not an accepted reason on its own"). Plan B: a `play` flavour without SMS/call-log permissions; codes then come only from notifications, and Android 15+ hides many of those. Play also forbids pointing users to a GitHub build.
- [2026-10-25] The name "Lync" was Microsoft's chat product before Skype for Business, so a trademark search was flagged as a launch risk.
- [2026-10-25] Android permission rule: two denials block a permission for good, "so every ask has to count".
- [2026-10-26] macOS ties Bluetooth/TCC grants to the code signature. Ad-hoc signing changes on every build, so the Mac lost Bluetooth permission and re-prompted after each reinstall.
- [2026-11-06] Fix: a stable self-signed "Lync Local" certificate in the build script, so permissions stick. Downloaded releases ask once.
- [2026-11-07] Mac permissions are deliberately minimal: Local Network (required), Bluetooth (only for the backup), Login Items (optional). No Accessibility, Contacts, Screen Recording or Full Disk Access, because codes go on the clipboard and the user presses ⌘V, so the app "never types or reads anything on your Mac".
- [2026-11-07] Without Apple notarization, Sparkle still works; the cost is a one-time "Open Anyway" step on first install. No paid Apple Developer ID needed.
- [2026-11-07] Play developer account: a personal account must run a closed test with ≥12 testers for 14 consecutive days. An organisation needs a D-U-N-S number. $25 one-time fee plus ID verification. This set up the later 12-tester / 14-day closed test.
- [2026-11-07] Android battery quirk: the "Allow background usage" switch only grants *Optimized*. *Unrestricted* is a separate choice made by tapping the words. The designer reported "even if i on and came back to app it is turning off immediately again".
- [2026-10-25 / 11-07] Wi-Fi physics: both devices sat on 2.4 GHz 802.11n, 20 MHz. Every byte crosses the air twice (phone→router→Mac), so the ceiling is ~1.5–3 MB/s. On 5 GHz, 15–40 MB/s is expected (1 GB in under a minute instead of ~8).
- [2026-10-26] Glyph Matrix: a 13×13 round display with only 137 lit cells. There is no glow or sub-pixel motion, so the app's Liftoff "can't be an exact copy".
- Solo builder, testing on one phone and one Mac: every install has to check there's no active call, never press system Back, and never touch the phone unless Lync is in front. One slip on 11-07 brought Lync over a game during a replay; afterwards the rule was "won't touch the phone again until you say so".
- [2026-10-25] Reference images: other companies' screenshots weren't pasted into the moodboard canvas for copyright reasons. Pattern sketches plus links to Mobbin, Screensdesign and Page Flows were used instead.

## 3. Decisions

### Files / clipboard
- [2026-10-23] Phone→Mac files go to the Mac clipboard only. The card reads "Copied · ⌘V to paste", then "3 photos ready to paste" with Copy and Save (Save goes to Downloads › From Phone). Unsaved files are removed from the private folder after 1 day. Before: the code had drifted to auto-saving to Downloads as well. Mac→phone still saves to Downloads › Lync, because Android can't paste files from the clipboard.
- [2026-10-23] The OTP notch popup shows for 1 second, for OTPs only (not files or calls).

### Onboarding (v1 → v2 → v3)
- [2026-10-23] Baseline problem: first launch landed on "Connect your Mac" and asked to pair before explaining anything. Then came 7 permission screens, each an icon plus a paragraph. The Mac had no welcome at all.
- [2026-10-23] v1 plan: 10 phone screens (Welcome, 3 feature slides, Private by design, Get Mac app, Pair, Permissions) plus 3 Mac steps, prototyped on a canvas first ("go ahead with the prototype first do it in canvas").
- [2026-10-23] Designer pushback: "i dont want it to be long and i am fine if users wants to skip it… real app screenshots… like a proper premium application." Result, v2: 10 screens cut to 7, Skip on every intro screen. Private / Get-the-Mac-app / All-set screens were removed, and privacy became one line on Welcome. Real screenshots were taken in a sample-data mode so no personal data shows.
- [2026-10-23] The designer asked for a PM-style audit of v2. Findings: squashed buttons; inconsistent sample data (two phone models, pairing code equal to the bank code, 1 vs 3 photos); personal Mac name visible; no success moment; three colour schemes at once (mint onboarding, pink phone, purple Mac). The doc charted confidence per screen; the biggest dip was on Pair for people without the Mac app.
- [2026-10-23] Fixes for all P0/P1: one consistent sample world; a new "You're linked" screen where the link snaps shut, mirrored on the Mac with the link-catch animation, haptic and Glass sound; every screenshot retaken in mint.
- [2026-10-25] "lot of unnecessary text and unnecessary eyebrow text remove all these". All uppercase eyebrow labels were removed: one short title plus at most one line. Examples: "Login codes, already copied." / "Send it. Paste it." / "Same code on your Mac?" / "Let Lync find your codes." with "Only the code goes to your Mac, never the message."
- [2026-10-25] References research. The designer redirected: "not only something related to our app feature anything that is dark theme". The designer pointed to Shiftr's onboarding and two X posts (an iOS onboarding by Hamad, Zerocam via 60fps). Takeaways: true black with one accent (Shiftr); permission asked over a lock screen of real notification cards with "Another time" (Hamad); one morphing object carrying the story (Zerocam); locked layout (Aave); glow used once (Opal).
- [2026-10-25] Research cited: an NN/g study of 70 users found tutorial readers were no more successful (91% vs 94%) and rated the app harder (4.92 vs 5.49 out of 7). Hence fewer slides, a prominent Skip, and teaching in the app.
- [2026-10-25] The designer: "very polished and clean and minimal doesnt matter what u use". Chosen direction, v3 "Clean": one hero object per screen on pure black (a real notch card or the link mark) with a soft mint glow. Title, one line and button sit in exactly the same place on every screen. Mint is the only colour. Each animation plays once and stops. v2 was kept on its own canvas page for comparison.
- [2026-10-25] v3 phone (8 screens): Intro (the link snaps shut with a ripple; "Your phone, on your Mac."), Codes, Files ("Send it. Paste it."), Calls, Pair (only a camera frame, plus a quiet "Get Lync for Mac"), Check the code (no button), Linked (a ring of light runs once, then it auto-advances after ~2 s), Turn on codes ("Another time" as the secondary).
- [2026-10-25] v3 Mac (2 steps): "Lync lives here." with ⌥ ⌘ L keycaps; pressing the real shortcut advances, with a haptic. The idea came from Raycast: learn the shortcut by pressing it. Then "Scan with your phone." Removed: numbered steps, help paragraph, "See how it looks", the small download QR.
- [2026-10-25] Onboarding shows once. The designer: "only comes once they install… not every single time they open app or every time they disconnect". The tour counts as seen the moment it appears. A phone that ever paired never sees it again. Disconnecting shows a normal "not connected" home.
- [2026-11-07] Separate triggers. The designer: "onboarding should appear only when the app is installed" and the "permission screen should appear when they connecting new device freshly". Tour = fresh install. Permissions checklist = first pairing with a Mac this install hasn't been set up with; reconnecting or re-pairing the same Mac skips it.

### Permissions
- [2026-10-25] The designer's brief: design permissions "without overwhelming users and without making them feel their data is breaching… do a little research". Sources: Android guidance, Appcues, UX Planet, Monterail, Icons8. Principles: ask in context, explain before the system prompt, keep working on "no".
- [2026-10-25] Built: an ask sheet with a real Mac-card preview, a ✓ "what Lync sees" line, a ✕ "what it never sees" line, a small "Only between your phone and Mac, encrypted" label, and Continue / Not now. A blocked sheet replaces the alert ("Calls is off", 3 steps to the setting, Open Settings / Keep it off). Home shows one suggestion at a time (never two on the same day, only while connected). The "Finish setup" row and the red dot on Settings were removed. The old six-step setup was deleted; during onboarding only codes is asked.
- [2026-10-25] The Mac can request a permission: "Texts aren't on yet · Ask my phone" opens the sheet on the phone, or sends a notification if Lync isn't open there.
- [2026-11-07] The designer reversed toward asking everything after first pairing: "it should ask all the permission it needed". First version: 8 sequential steps (Codes, Alerts, Calls, Texts, App notifications, Bluetooth, Background, Full-screen).
- [2026-11-07] AirSync comparison. AirSync asks before linking, uses one long list of "Open" buttons, Android permission names ("Call Log Access"), a red "Missing permissions" banner, and puts haptics/blur toggles and help in onboarding. Lync asks after pairing, one feature at a time, in feature words ("Calls on your Mac"), in a calm tone. Borrowed from AirSync: the at-a-glance overview. Rejected: red banners, settings in onboarding, and permission jargon.
- [2026-11-07] The designer: "make sure the onboarding isn't too harsh". Result: the checklist "Choose what reaches your Mac" with plain one-liners, "Turn on the rest" and "Done for now". No red, no "missing" count, no Android permission names.
- [2026-11-07] The designer: "should be able to turn off some notification and also they can skip some permission". Every row became a switch, and the whole row is tappable. Switching off stops the feature but keeps the grant, so turning it back on is instant. App notifications gets a "Choose apps" link.
- [2026-11-07] Consistency call. The designer questioned "why only codes permission had a separate screen". The separate Codes page was removed and every permission uses the same row → explanation sheet → system prompt pattern. Rationale: a solo Codes page "made it feel required and more important than the rest". The tab bar is hidden during setup. The subtitle under the title was removed, but each row keeps its one line ("needed for each permission cause they need clear understanding").
- [2026-11-07] A mislabel was fixed: the "Full-screen calls" row was really for Find my phone. It now reads "Find my phone — Ring it from your Mac. It rings like an alarm, even when locked".
- [2026-11-07] Battery: the pre-explanation now gives the exact path (tap the words "Allow background usage" › Unrestricted). Coming back with only Optimized shows "Almost: choose Unrestricted" with a button to go back.

### Error messages
- [2026-10-25] The designer's rule: errors should say "why the error coming in 3 4 words and tell them what they should do". The designer's own repro: pairing with phone Wi-Fi off showed "Couldn't pair · The Mac didn't respond in time". It should say "Not on the same Wi-Fi · Connect both to the same Wi-Fi and try again", with a Wi-Fi settings button.
- [2026-10-25] The audit found 44 cases (20 phone, 24 Mac). Raw system text included "EHOSTUNREACH" and "Frame too large: 1213486160". A reset Mac caused endless silent retries. "Your Mac isn't nearby" was shown for network problems. The Mac showed "Waiting for your phone" forever next to a pairing QR, implying re-pair. The Mac threw away the phone's `err` reasons. Timeout, disconnect and refusal were one boolean. Fire-and-forget sends counted as success.
- [2026-10-25] All 44 were fixed. One `Problems` file per app holds the reason, the next step and a fix button (Wi-Fi settings, Try again, Pair again, Storage, Notification/Battery settings, Get update). Shared error codes cross the link, so "1 of 3 didn't arrive" becomes "Mac is out of space" or "2 of 3 sent", with Try again resending only the failures. Mac toasts show both lines for ~6 s instead of one line for 2 s. 11 unit tests cover the wording.
- [2026-10-25] Specific rewrites: "Wi-Fi is off", "Mac not on this Wi-Fi", "Lync isn't open on your Mac", "Your Mac was reset · Pair again"; "Mac storage full" instead of "Too big to send as text"; "Not confirmed · Check your phone before sending again" instead of an automatic resend that could double-send texts.

### Home / IA
- [2026-10-25] Disconnected Mac card: the designer said "when disconnected no need to show this because what if users wants to connect another device". When no phone is connected, the card shows only the pairing code.
- [2026-10-26] Inline status. The designer: "no need to have separate line and text for that". The link icon sits inline with the title; a second line appears only for "Mac is locked" or "Not connected".
- [2026-10-26] The designer: "the three dots at top should be inside your Mac card… or else change the name of the screen… when connected it should show the mac name… when disconnected it should show home again". Built: the title becomes the Mac's name with the link icon, tap opens Mac details, ⋯ sits beside it; disconnected goes back to "Home". The Mac card went from 240 to 280 dp (laptop art 132 to 172 dp).
- [2026-10-26] The designer: "no need to show name in 2 places and also user should be able to explore app even if the designer isn't connected to mac". Interrupted, but the intent is recorded.
- [2026-10-25] The Activity filter "Sent" was renamed to "Files" (files and photos in both directions). The designer: "beside codes in activity it is showing sent not the files or photos".
- [2026-11-07] Clear all went through four rounds of designer iteration: ⋯ menu with per-tab "Clear all codes/files/calls" → "instead of 3 dots… just keep clear all button" → "need red color… visible all the time" → "remove the cross icon… it should disappear when nothing is there to clear". Final: red "Clear all" text pill, hidden when the tab is empty, with Undo.

### Pairing
- [2026-10-26] The designer said scanning only worked very close ("not even 40-60cm"). Causes: the Mac QR was 196 pt with 49×49 modules (<1 mm each), and the phone scanner read at the default 640×480. Fix: the QR became 260 pt (1.31 mm modules) with low error correction, and the scanner reads at 1920×1080, about 4× the pixels per module, aiming for arm's length.
- [2026-10-26] The designer: "no need to have mac address typing connection". Address entry was removed from both apps (sheet, parser, tests, the Mac's "Or type 192.168…" line, docs).
- [2026-10-26] A Mac discovered on Wi-Fi looked like a leftover connection. Three options were offered (label it, hide it, leave it); labelling was chosen. The designer: "it doesn't look like clickable button". Now it's "Pair with <Mac>": filled, outlined, chevron, 48 dp, announced as a button, stacked vertically for two Macs.
- [2026-10-26] Removing the last phone on the Mac now jumps straight to "Scan with your phone". Previously the panel stayed on Settings.

### Notch / Mac interaction
- [2026-10-25] Hover icon motion "just like in telegram". v1 was a generic bounce. v2 followed a frame-by-frame study of the designer's recording at 44 fps: a per-icon semantic motion (bell swings ~15° from the top over ~300 ms, arrows slide the way they point, pencil wiggles).
- [2026-10-25] The designer: "it is kind of playful i need smooth and very minimal movement", and none on player controls or the back button. v3: one move out and a smooth return, no overshoot, ~0.4 s. Bell tips 7°, arrows move 1.5 pt, pencil tilts 5°, refresh 40° / settings 30°, everything else scales 7%. Play/prev/next/back stay still. Nothing moves with Reduce Motion.
- [2026-10-26] The designer: "notch no need to move whenever hovered on it". The notch hover swell was removed.
- [2026-11-06] Call popup: the designer said it was "very hard to see which is underneath it so i want it to be very less height". A compact one-row card is used during active calls. Then "it shouldnt disappear should stay there if they want they can close that": call cards get a ✕, and missed calls stay until closed.
- [2026-11-06] Theme parity over Bluetooth. The designer: "when connected over bluetooth still the color of app in mac is same as phone one?" The Mac now takes the phone's wallpaper theme on a BLE connection too.
- [2026-11-07] Code card colours follow the phone wallpaper: a deep card plus bright digits in the same hue. Digit contrast never drops below 5.6:1 (target 4.5:1), guarded by an Android contrast test. Before a phone connects, the brand forest/mint is used.

### Visual system
- [2026-10-23] Galindo is the wordmark and page-title face (the designer chose "Big page titles"). Type scale: page title 30/38 and section 18/24 in Galindo; Figtree for the rest.
- [2026-11-06] The designer saw problems during stress testing: "follow 8 pointer spacing and also make everything consistent both in app and mac app". Spacing scale 4/8/12/16/24/32/40/48/64; gutter 16, card padding 16, section gap 24, rows 48 min. Trailing controls are centred on the title row.
- [2026-11-06] "yes fix the corner radius too". Shared radius scale 8/12/16/24/32 on both apps. Odd values were removed (26→32, 18→16, 20/28→24, 3→4).
- [2026-11-06] The designer: "use icon-library to take icons from its a folder in my mac". One `icons.json` manifest plus a generator builds both platforms' icons from the designer's own library. Stroke 1.5. Solid for tabs/status/call buttons, outline for small controls. 68 Mac SVGs, 36 Android vectors. The Phosphor dependency and its licence were removed.
- [2026-11-07] Undo toast unified across Mac and Android: a pale pill in the phone's colours, Undo as a solid button with a countdown ring that pauses on hover/hold. Duration 5–6 s → 3.5 s after the designer said "no need to be there that long". Accessibility timing preferences are still honoured.

### Transfer animation (Liftoff)
- [2026-10-23] Liftoff (the rocket-launch link) was chosen from variations: the designer "chose the original Liftoff". Removed: the Sending pill, the "A video" line, the progress bar, speed/time-left. Total size shown beside the percentage; thumbnails of what's being sent shown everywhere; same animation in both directions.
- [2026-10-25] After testing, the designer asked: "fix the sending animation and no need to add speed and time left fix the slow sending speed". The designer rejected the suggested speed/time-left readout and kept the minimal screen.
- [2026-10-25] Battery fix v1: streaks stop after 2.5 s. CPU 121% → 33%. The designer rejected it: "the animation is stopping in between… the background rocket thing is not showing". v2 restored full-length motion, drew the link path once and capped at 60 fps. CPU ~70%: a compromise between the designer's intent and battery.
- [2026-10-25] Pull-down-to-hide on the sending screen (from the Apple-physics pass) was removed. The designer: "i am able to move the screen… i was able to see the background screen". The ⌄ button and Back still hide it.
- [2026-10-25] New cancel and fail animations. Cancel: thrust cuts, streaks stop, the link sinks and loosens under "Cancelled". Fail: the link jolts, its two hooks come apart and stay separated with the glow dimmed under "Didn't send"; Try again clasps them and lifts off. The Mac notch card mirrors both ("Cancelled on your phone").
- [2026-11-07] Speed lines decluttered (the designer: "sparks that are kind of cluttered and overlapping"). Before: 26 lines/s, random positions and speeds, flying over the percentage and file card. After: 5 fixed lanes taken in turn, ~9 lines/s, uniform width and speed, fading within the glow.

### Glyph Matrix (Nothing phones)
- [2026-10-25] The Glyph section shows only on Nothing phones (Android 14+, with Glyph hardware; builds without the SDK don't include it). The original droid was replaced by the link mark, drawn pixel by pixel for 13×13 and 25×25. A 1-px gap keeps the two hooks from blurring into an oval. On connect the hooks slide in from opposite corners and clasp; on ring they squeeze.
- [2026-11-07] The designer: "animation for connecting and animation for sending should be different". v1: arrows streaming plus a rising fill, then a tick. The designer: "can we do sending animation something just like the phone and mac one". v2: a pixel Liftoff (crouch, speed lines, blast off top-right, drop back in).
- [2026-11-07] The designer: "the animation u did… isn't that good like all thing is getting hidden… link icon will be small so all the… things left behind will be visible". A 7×7 small link offset up-right, sub-pixel blended speed lines, 16→25 fps.
- [2026-11-07] Pixel-perfect loop. "two pixels are going off" → 9×9 redraw → "now it is way way off" (pushed into the round display's dark corner) → "work until it looks pixel perfect". Final: the outline was traced from the real app icon. The insight: each hook's short end is collinear with the other's long arm, with a gap, and that gap makes them read as interlocked. Fitted to the exact 137-cell circle. The exhaust became a soft glow with a 1-px dark gap. Tests now check the link stays inside the circle and never touches the glow. The designer: "cool works".
- [2026-11-07] Ring settings copy reworded. "Ring over the lock screen" became "Find my phone — Ring this phone from your Mac to find it. It rings like an alarm, even when locked or on silent". The Glyph rows describe what you see on the back: "The link snaps shut", "The link flies with a trail behind it…".
- [2026-11-07] The designer: "remove turn on only what you want that text in setting". The Settings footer was removed.

### Motion system (Apple-style interaction)
- [2026-10-23] 60 fps animation audit. HIGH issues: the ⋯ menu, the little-Mac notch and the progress bars re-measured every frame; a never-settling spring on the progress bar; Home recomposing 10×/s while hidden; Liftoff allocating hundreds of objects per second; the Mac header link redrawing 60×/s for 0.2 pt of movement. Fix: transforms and draw-only animation; exits faster than entries; checkmarks pop from 85% not 50–60%.
- [2026-10-25] The designer: "i want apple style intuitive design… not the ui look but the intuitive design… take ur time". Two audits produced ~110 findings, planned as phases ordered by how often each is felt.
- Phase 1 (phone physics): sheets track the finger 1:1 with flick-velocity dismiss, rubber-band resistance and a scrim that follows the drag; tap the active tab to scroll to top; content no longer re-animates on every tab visit; pinned back/⋯; predictive back; haptics only for meaningful events (no buzz on tab switch).
- Phase 2: swipe-to-delete with Undo; long-press menus grow from the row; the Apps list doesn't reshuffle under the finger; QR success closes the frame and turns it mint.
- Mac: Increase Contrast and Reduce Transparency support, arrow-key navigation, double-click to open a file, click-anywhere-to-copy on the code card, Return/Esc on the call card, the ⌘L keycap presses 3 times then rests (instead of looping forever).
- [2026-10-25] Existing Mac motion tokens kept as the spring language: press 0.22/0.7, snappy 0.28/0.82, smooth 0.38/0.86, bouncy 0.42/0.68. Reduce Motion turns them into a 120 ms fade. The panel grows out of the notch (interruptible); ⌥⌘L opens with a plain 100 ms fade, "the right call for the keyboard".

### Tech / process
- [2026-10-25] Repo cleanup. Retired logos (droid kit, v1–v8), old builds and old docs moved to a git-ignored `_trash/` (19 MB). The designer: "keep that but separately dont mix it up". The icon source was renamed to `brand/icon`.
- [2026-10-25] Dead-code passes: Mac −63 lines across 13 files, snapshot renders byte-for-byte identical; Android ~−1,000 lines across 42 files (unused glass/backdrop code, old floating tab bar, Doto font, two unused libraries). The licences screen now credits only what ships.
- [2026-10-25] Now Playing lag fixed. The phone had watched only one media app; the Mac kept stale album art; a 250 ms batch delay; play/pause waited for confirmation. Now every media app is watched, a "track changed" message clears the art, and play/pause updates optimistically on click.

## 4. Pivots and failures

- [2026-10-23] The v1 onboarding at 10 screens was too long. Cut to 7, then rebuilt as v3 (8 calm screens on black) after the reference study.
- [2026-10-25] The first hover animation was a generic bounce, then Telegram-style per-icon motion, then judged too "playful" and calmed to minimal moves.
- [2026-10-25] Speed/time-left readout proposed twice; the designer rejected it both times.
- [2026-10-25] The battery-saving still-link was rejected; full motion was restored at lower cost (121% → ~70% CPU).
- [2026-10-25] Pull-down-to-hide on the sending screen was added in the Apple-physics pass and then removed after the designer tested it.
- [2026-10-25] Drag bug introduced by the physics pass: late finger updates cancelled the release spring, freezing sheets and the sending screen partway. The designer's screenshots exposed it. Fix: apply drags instantly so nothing can cancel the spring. The same fix went into sheets, toasts and swipe-to-delete.
- [2026-10-25] Swipe-to-delete rows stuck red after a quick multi-delete. The designer: "it stuck like this… the delete and undo thing… adds cognitive load to brain". Root cause: rows keyed by position. Fix: stable keys, one slide-off motion, one counting toast ("2 deleted", "3 deleted") with a single Undo, and Undo as a bold word rather than a pill inside a pill.
- [2026-10-25] Cancel left a 102 MB half-file on the Mac indefinitely. Now the phone tells the Mac, which deletes the partial file and shows "Cancelled on your phone". Verified: a 300 MB send cancelled at 93 MB left nothing within 1 s.
- [2026-10-25] The PM review's SMS blocker claim was wrong and publicly corrected. The SMS Retriever / User Consent recommendation was withdrawn.
- [2026-10-25] Figma Home v1 was measured from a screenshot at an assumed 360 dp width. The real width was 411 dp (1080 px / 2.625), giving odd decimals. The designer caught it: "text sizes… spacing all are off like odd numbers and decimal values is it also same in dev app??" Rebuilt from code tokens in whole numbers.
- [2026-10-26] Bluetooth dead-link bug. The designer: "opened app after some hours… codes isn't appearing". Reconstructed from logs: the Mac DarkWake-connected over BLE at 5% battery, slept holding the link, and the phone kept sending codes into it until they expired after 5 min. Fix: a 15 s ping / 45 s timeout on both sides; an unconfirmed code drops the link and re-advertises; a wake check with a 6 s timeout. Verified by freezing the Mac app (SIGSTOP): the code arrived ~6 s after recovery.
- [2026-10-26] Second BLE bug after mobile-data use. The Mac never re-subscribed over a radio link that hadn't dropped, stopped scanning, and ignored "services changed". Fix: re-subscribe, rescan every 10 s, honour services changed.
- [2026-10-26] "Forget Mac" over Bluetooth never reached the Mac: it only sent over Wi-Fi. Now it goes over whichever link is up (waiting ≤1.5 s), and the Mac jumps to the QR code.
- [2026-11-08] BLE regression after a reinstall. (1) Android silently stopped advertising while Lync trusted its own flag. (2) The first fix restarted advertising so often it rotated the BLE address. (3) The phone rejected the Mac's new privacy address as "a second Mac". (4) A stale Mac central got stuck. Fixes: restart advertising when there's something to send (at most every 20 s); a dead old link yields to the new one; the Mac self-heals by restarting its central after 2 failed opens. The designer then asked whether Play would object; no new permissions or background exceptions were added.
- [2026-11-07] The wireless debugging pairing kept failing. The diagnosis pointed to the macOS Local Network permission or AP isolation; USB was the fallback.
- [2026-10-25] An onboarding renaming mistake: random frame names overwrote 12 frames the designer had named themself. They were restored, and only new frames get random names.

## 5. Feedback

- [2026-10-23] Self-audit as PM of onboarding v2: "the story is right, but the finish isn't there yet". P0/P1 list in §3.
- [2026-10-25] PM-style UI review ("honest… how a Google PM gonna look at this"):
  - Praise: the copy ("Codes, already copied." "Same code on your Mac?"); permission explanations matching Google's guidance; every failure offers a fix; real Material You theming.
  - Pushback: iOS patterns on Android, including a tab bar without labels; Home spends ~240 dp on a MacBook picture while the latest code gets 72 dp; three visual systems with five button styles; Galindo overused; 12–13 sp text at 68–78% white; repeated names and Recent; the full-screen sending takeover; "64% 12 MB" is ambiguous; mismatched icons (the code icon reads as a password field); four intro pages before value.
  - Recommended: labels on tabs; Home leads with status then the full-width latest code; one button system; Galindo only for page titles; secondary text ≥14 sp at ≥78%.
- [2026-10-25] 15-min stress test (checklist from a GeeksforGeeks article, at the designer's request: "first make… a check list"). 0 crashes, 0 ANRs, 0 frozen frames. 50/50 codes arrived in bursts of 5→10→20. Relink after force-stop in 3.2–3.4 s (target <10 s). Phone memory 80 MB → 78 MB, no leak. Mac 32–68 MB, CPU ~0% with blips <4%. Jank 0.9–3.4% (target <5%); two outliers at 5.9% (text sheet) and 5.8% (first frames after restart).
- [2026-10-25] File tests: all 8 files byte-identical by checksum (3 photos + 2 videos as a batch, 300 MB ×2, 1 GB in ~8 min).
- [2026-10-25] The designer: "why does it taking too long for transferring files". Raw network 2.4–3.5 MB/s; Lync reached ~86% of it. The sending thread used only ~4% CPU; animation drawing used ~55% graphics + ~30% main.
- [2026-10-25] Transfer fix: hold a Wi-Fi high-performance lock and CPU wake lock during transfers; on the Mac, opt out of App Nap and idle sleep. 300 MB went from 145 s → 77 s (3.88 MB/s), matching or slightly exceeding the raw network test.
- [2026-10-25] Screen-off test: 300 MB in 86 s at ~3.5 MB/s; asleep throughput 3.6–3.9 MB/s, the same as awake.
- [2026-11-06] 30-min Mac stress test: 71 sessions, 382 files (475 MB), 214 calls, 220 codes, 194 texts, 413 notifications, 256 media updates, 191 malformed messages, ~2,300 junk connections. No failures, crashes or leaks. Visual checks during the run caught the ✕ not level with the title and a floating action button; both fixed.
- [2026-11-07] Second speed question: 13 photos (9.1 MB) were slow. Same diagnosis (2.4 GHz ch 11 for both, ~28–38 Mbps link). Lync already streams 256 KB chunks without per-chunk acks.
- Designer self-testing generated most fixes: QR range, address typing, notch hover, the "Pair with" button, Home title, Clear all, the Glyph pixels, sparks, and the call popup height.

## 6. Craft details

- Motion language: springs (press/snappy/smooth/bouncy), exits faster than entries, interruptible, start from the current value, Reduce Motion → 120 ms fade. Android sub-page transitions crossfade with a 24 dp drift (380 ms in / 300 ms out) instead of sliding in from the right, as the designer asked ("like the tab switch").
- Link mark as the one recurring hero: it snaps shut on intro and Linked (ring of light once), lifts off in Liftoff, loosens on cancel, comes apart on failure, and clasps on the Glyph connect. On the Mac, "Linked with …" plays the link-catch animation with a haptic and the Glass sound.
- Copy rules: one title plus at most one line; no eyebrows; feature words over permission names; errors as a 3–4-word reason plus a next step plus a button; the honest privacy claim "nothing leaves your devices". The designer: "if u think everywhere the title itself enough to understand remove subtext".
- Sample-data hygiene for screenshots: demo mode with a fixed sample world, one consistent fake phone/Mac, a fixed 11:24 PM clock chosen by the designer, and an affectionate placeholder caller name the designer chose.
- Bluetooth fallback UX: Home says "Connected over Bluetooth". Over BLE, notifications come without app icons (the Mac reuses cached ones) and are read-only. Files and texts wait for Wi-Fi. Undelivered codes show "Didn't reach your Mac · tap to copy it here" after 5 min. Theme parity over BLE.
- Notch + menu bar parity: the first-run hint says where Lync lives (notch or menu bar); the film shows switching to Menu bar in real Settings.
- Quick Settings tile "Clipboard to Mac" sends the phone clipboard for ⌘V without opening the app.
- A Mac drag-to-send glow was rebuilt: the old one was a blurred shape behind a solid black box, so only a thin edge showed against a light menu bar.
- Widget designs (in parallel): a Nothing-style version in black and white, dot-matrix type and a single red "live" dot, with the Mac battery as a ring of dots.
- Figma: all screens rebuilt from code tokens (420×933 frames, 28 text styles, colour variables, 36 icons, ~25 components, 30 screens) in full auto layout with no spacer frames. The designer: "make sure it is human designed", frames named "Frame <random number>", and "I need everything in proper auto layout every screen".
- Accessibility: TalkBack actions for swipe-delete; Increase Contrast/Reduce Transparency on the Mac; contrast tests for code digits; 48 dp targets.

## 7. Shipping

- [2026-10-25] Commits: b5a755a "Onboarding v3, clear error messages, smoother motion, Bluetooth backup" (94 files); cd58e89 dead-code removal (56 files, ~1,160 lines); fb5d002 "Fluid interactions, calmer permissions, faster transfers" (137 files).
- [2026-10-26] Commits: 93a2f4e (BLE recovers after Mac sleep; cancel/fail animations); 3e30be4 (QR at arm's length, no typed addresses); 73834ca (forget over BLE); 54c4542 (Home takes the Mac's name). The designer's standing rule: no assistant credit in commits; signing keys and the Glyph SDK never committed.
- [2026-10-25] The project moved from a scratch workspace into a proper `~/Documents/Lync` folder. The designer: "i want proper code folder where all the things exist".
- [2026-10-25] Social mockups for X. v1 was a dense 3200×1800 composition with the headline "Your Android, in your Mac's notch." The designer: "nah not like this… very simple and clean with white background". v2: five phones in a row on light grey, no text. Note: v1's headline is notch-only phrasing, against the later "notch and menu bar equally" rule.
- [2026-11-07] Play developer account path explained (personal → 12 testers × 14 days closed test). This is where the closed test came from.
- [2026-11-07] Sparkle updates work without notarization (a one-time "Open Anyway").
- [2026-11-08] Launch film iterations: cut 3 at 1:22, 60 fps, real Mac panel growing out of the notch; then real music pause and the Notch/Menu bar switch in real Settings; then one continuous take with no cuts (1:21), opening on "Why should only iPhone and Mac users have all the fun?". A sound study of a reference film found a loud music track plus hits synced to on-screen events, and "our film has no music"; pending a music track and swish/tick/shimmer sounds. 4K master plus 1080p.
- [2026-11-08] The designer asked "whats left for publishing this or sending for playstore". The question was interrupted and is unanswered in this batch.

## Best story moments

1. Error copy rule from the designer's own repro (2026-10-25): turning Wi-Fi off and pairing gave "Couldn't pair · The Mac didn't respond in time". The designer's rule ("why in 3–4 words, then what to do") led to a 44-case audit across both apps and shared error codes so the Mac can say "Mac is out of space" instead of "1 of 3 didn't arrive".
2. Onboarding cut from 10 screens to 7 to v3 (2026-10-23→25): "I don't want it to be long", a PM audit of the designer's own prototype, a reference study (Shiftr, Zerocam, Raycast, NN/g data showing tutorials don't help), then one object per screen on pure black, and teaching ⌥⌘L by having people press it.
3. Permission philosophy vs AirSync (2026-11-07): one calm checklist of switches in feature words ("Choose what reaches your Mac"), no red and no jargon, and an explanation sheet before every prompt. The designer then insisted Codes lose its special full screen "for consistency", which made everything optional.
4. "The animation is stopping in between" (2026-10-25): the battery-saving fix cut CPU from 121% to 33% but killed the rocket. The designer chose the experience; the motion was rebuilt to run to the end at ~70%. Then the designer declined the speed/time-left readout twice to keep the screen minimal.
5. Speed was the Wi-Fi, not the app (2026-10-25): measuring showed 4% CPU on sending vs 85% on drawing. Wake/Wi-Fi locks and App Nap opt-out took 300 MB from 145 s to 77 s, matching the raw network.
6. The Glyph Matrix pixel hunt (2026-11-07): "two pixels are going off" → "now it is way way off" → "work until it looks pixel perfect". The fix came from tracing the real icon and finding that the gap between collinear hook ends is what makes two links read as interlocked, on a 137-light round display.
7. The overnight Bluetooth ghost (2026-10-26): codes vanished because the Mac, half-asleep at 5% battery, held a dead BLE link. It was reconstructed from logs, fixed with a heartbeat, and verified by freezing the Mac app mid-link.
8. The Telegram hover study (2026-10-25): a frame-by-frame look at 44 fps gave each icon its own meaning-based motion, then the designer pulled it back to "smooth and very minimal": a 7° tip, 1.5 pt slide, 7% grow.
9. The honest Google-PM review (2026-10-25): it praised the copy and permission sheets, flagged an iOS-on-Android feel, the Home hierarchy and the name risk, and publicly corrected its own wrong SMS-policy claim.
10. Stress and file evidence: 15 min with 0 crashes, 50/50 codes, relink in 3.3 s, no memory growth; a 30-min Mac run with 382 files and ~2,300 junk connections and no failures; files byte-identical up to 1 GB.
# Mined C — 2026-10-23 → 2026-11-14

Sources: b8d7a23f (Bluetooth fallback, drag glow, reply fix, widget, Sparkle, Mac tabs, launch film one-take + sound), df632c82 (Figma rebuild, PM review, BLE dead-link bugs, QR range, unpaired Home, "From the code" pairing animation, Noise + Play prep, Glyph, 8-pt system, icons, permission checklist), bb3253bf (short + 16:9 film, landing site, wallpaper-coloured Liftoff, Bluetooth calm states, Mac micro-motion, UX audits, light-phone Glyph strips, text over BLE, testers).

---

## 1. Problem & audience

- [2026-10-23] Core promise stated as "no accounts, no cloud": the phone talks only to the user's own Mac. Before this window the link was LAN-only, so OTPs never arrived when phone and Mac were on different networks — the gap that triggered the Bluetooth fallback.
- [2026-10-23] Designer's test framing: "so does this work only if i connect mobile with mac at least once…" — wanted codes and calls to arrive without being on the same Wi-Fi after a single pairing. Answer: pair once on Wi-Fi (creates keys), then Bluetooth carries codes/calls/notifications within ~10 m; no relay means "not anywhere in the world".
- [2026-11-07] Competitor recall: designer asked for "the app… with name like air". Closest open-source rival = AirSync (QR pairing, notifications, clipboard, paid mirroring). AirDroid rejected as a model because it needs sign-up and routes through its cloud with a Premium tier; Lync never touches a server.
- [2026-11-07] Full competitor set catalogued: AirSync, KDE Connect (studied most; "Mac support is rough"), AirDroid, Bounce Connect, MacDroid, Pushbullet (cloud); benchmarks Microsoft Phone Link (Windows only, "gold standard"), Intel Unison (discontinued), Apple Continuity (the target experience); file-only tools LocalSend, Quick Share/NearDrop, Snapdrop/PairDrop, OpenMTP; OEM features Nothing X, Samsung Flow, OnePlus.
- [2026-11-07] Film hook chosen by the designer: "why only iPhone and Mac users have all the fun" → opening line "Why should only iPhone and Mac users have all the fun?" — names the audience: Android owners on Macs who envy Continuity.
- [2026-11-07] Designer also wanted the film to reassure people already using a notch utility: "no need to abandon your current notch application" → caption "Already have a notch app? Keep it."
- [2026-11-13] A Reddit commenter said "so just KDE Connect". Positioning reply chosen: agree it's great, then name the gap — native on Mac, codes instantly, keeps working over Bluetooth off Wi-Fi. Explicitly avoided claiming "Lync does more" (KDE Connect has more features).
- [2026-11-12] Testers: 7 at first (6 friends without a Mac, 1 Reddit tester with a Nothing Phone (3)); Play requires 12 testers opted in for 14 consecutive days.

## 2. Constraints

- [2026-10-23] No cloud or relay server — Bluetooth LE is the only off-Wi-Fi path; range ~10 m; Mac must be awake.
- [2026-10-23] BLE payload limits: 1-byte fragment header, 16 KiB max message → notification icons not sent over Bluetooth; files stay Wi-Fi only.
- [2026-10-23] Android 12+ needs BLUETOOTH_ADVERTISE/CONNECT ("Nearby devices"), requested through the existing disclosure-sheet pattern; never used for location.
- [2026-10-26/29] Android Doze pauses coroutine timers: the rotating BLE ID tag (15-min window) went stale after hours asleep; dead-link checks on the same paused timer never fired.
- [2026-10-26] macOS "DarkWake": a sleeping Mac (at 5% battery) wakes every ~52 s and reconnected BLE mid-sleep, leaving a zombie link.
- [2026-10-26] macOS ties permissions to code signature; ad-hoc dev builds made macOS re-ask Bluetooth/Local Network on every install (user: "everytime those both are connected it shouldnt ask for permission in mac always").
- [2026-10-27] Play policy: SMS/call-log only under the "cross-device synchronization of SMS or calls" exception; "reading SMS to find login codes" alone is a forbidden use → codes must be presented as part of a companion sync.
- [2026-10-27] Play: battery-optimisation exemption permission only allowed when the companion provides internet to the peripheral → dropped.
- [2026-10-27] Play: apps from Play may only update through Play → "Update" buttons pointing to GitHub would be a rejection risk.
- [2026-10-27] Android 14+: full-screen intent not auto-granted → Find-my-phone full-screen ring needs a user-enabled setting.
- [2026-11-07] Solo builder budget: "I am not paying for apple dev id, only for playstore" → no notarization, no Mac App Store; distribute DMG from a website with Sparkle updates.
- [2026-11-07] Android widgets (RemoteViews) ignore app fonts and disallow `Space` → text drawn to bitmaps in Figtree/Galindo; `Space` caused "Can't load widget".
- [2026-11-07] Nothing Glyph Matrix: 13×13 (137 lights in a circle, corners dark) on (4a) Pro, 25×25 on (3); no glow, no sub-pixel motion; Glyph Toys take priority over apps.
- [2026-11-08] Film must show "nothing personal of mine" — all demo data fictional (bank, contacts, song, websites), clean 9:41 status bar.
- [2026-11-09] Remotion full-length renders crashed from memory → chunked rendering (4–5 parts) and concat without re-encode.
- [2026-10-27] Privacy: the code is "most sensitive of all" — leads to masking on screen; clipboard marked concealed/transient so clipboard managers skip it; clears after 60 s.
- Standing working rules the designer set: don't remove features ("everything is imp"), don't uninstall (unpairs), check no call active before installing, never bring Lync to the front over a game, name Figma frames "Frame <random number>".

## 3. Decisions

### Bluetooth fallback and connectivity
- [2026-10-23] Phone = GATT peripheral, Mac = CoreBluetooth central; Wi-Fi always wins, BLE only after the TCP link is down 5 s; pending codes flush over BLE immediately. Alternative (always-on BLE backbone) dropped in favour of fallback-only.
- [2026-10-23] Unknown-device rejection: phone advertises a rotating 8-byte HMAC tag (changes every 15 min) only the paired Mac recognises; every frame encrypted (ChaCha20-Poly1305, keys from pairing + ephemerals).
- [2026-10-23] After first real test failed, Mac changed to scan always (instead of only when no Wi-Fi phone), because the Mac took ~1 min to notice TCP death; BLE opening now closes the stale TCP link.
- [2026-10-23] Phone Home card wording changed from "isn't connected" → "‹Mac› is connected over Bluetooth" while backup works.
- [2026-10-23] Onboarding honesty rule: designer wanted "no login or signup… as we are not storing any data"; refined to "nothing leaves your devices, no account needed" because pairing keys/settings/recent codes are stored locally. Copy added on 4 surfaces (Connect screen, Bluetooth setup step, Settings row, Mac "Add a phone").
- [2026-10-29] Mac accepts the phone's ID tag from the last 24 h (96 windows) instead of ±15 min; phone refreshes advertising on every send and screen-on, holds a wake lock up to 30 s; notifications wait 10 s for a link instead of dropping.
- [2026-10-31] Missed-code hold extended 5 → 10 minutes (designer: "yes make it 10 minutes") because many login codes live 10 min and the Mac already kept codes 10 min; separate 5-min "too old when first seen" rule kept to stop codes resurfacing after reboot.
- [2026-10-26] "Forget this Mac" must fully forget even over Bluetooth (designer: "it stays over bluetooth all the time if user didnt click forget"). Forget now sent over every available link; Mac stops scanning when no phones remain.
- [2026-11-01] Mac panel keeps the phone's wallpaper colours while on Bluetooth (designer asked), using last colours received over Wi-Fi.
- [2026-11-11] Text, clipboard and links over Bluetooth (designer: "make text and clipboard work over bluetooth"); limit ~12,000 chars; photos/files/SMS window still need Wi-Fi. Rationale: text is tiny and the BLE link carries 16 KB; a code went across in ~0.1 s.
- [2026-11-12] Find-my-phone ring works over Bluetooth too (within range).

### Pairing and onboarding
- [2026-10-26] QR range fix: Mac QR 196 pt/49×49 modules (<1 mm each) → 260 pt, error correction L (1.31 mm modules); phone analysis 640×480 → 1920×1080; ~4× pixels per module → scans from arm's length (designer couldn't scan beyond "40-60cm").
- [2026-10-26] Typed-address pairing removed from both apps (designer: "no need to have mac address typing connection"). A Mac found on Wi-Fi kept as an explicit "Pair with ‹Mac›" button (designer: "it doesnt look like clickable button so make it look like a button") — 48 dp, filled, outlined, chevron.
- [2026-10-26] Notch hover swell removed (designer: "notch no need to move whenever hovered").
- [2026-10-26] Unpaired users: first a "Look around first" button was added; designer rejected it ("it shouldn't be like look around first, give a button in home") → unpaired phones land directly on Home with a "Connect your Mac" card; Send buttons show "No Mac yet · Pair your Mac". Scanner is no longer the only option.
- [2026-10-26] Home title = Mac's name when connected, "Home" when not; ⋯ menu sits beside it (designer: the dots are about the Mac, "not whole home screen"); name shown once only (designer: "no need to show name in 2 places"); Mac card +40 dp (240 → 280).
- [2026-10-26] ⋯ menu hidden when no Mac paired (designer: "it should not show forget this mac or mac details").
- [2026-10-26] Pairing animation: three directions prototyped (A "From the code", B "Gathering dots", C "Two orbits"), each ending with ~360 uniform dots forming the two link hooks that spring together. Designer picked A ("yea i likes the from the code one") — the scanned QR literally becomes the link.
- [2026-11-07] First-run: onboarding shows only on a fresh install; permission setup only when pairing a NEW Mac, never on reconnect (designer: "only should come when they are connecting a device freshly and newly").
- [2026-11-07] Permissions approach compared with AirSync screenshots. Kept Lync's model (ask in context after pairing, feature words, see/never-see explanations) over AirSync's (pre-pairing list of Android permission names, red "Missing permissions" banner, settings toggles inside onboarding). Borrowed AirSync's at-a-glance overview → checklist "Choose what reaches your Mac."
- [2026-11-07] Checklist iterations: (a) Codes full screen then checklist with Turn on buttons; (b) designer asked for switches, the ability to skip and turn off ("they can skip some permission if they want") → every row is an on/off switch, "Done for now" anytime; (c) designer: "why only codes permission had a separate screen" → Codes screen removed; one consistent list, each row → short explanation sheet → Android prompt → back. Codes standalone made it feel mandatory.
- [2026-11-07] Tab bar hidden during the permission list (designer: nav bar shouldn't appear).
- [2026-11-07] Subtext rule: "remove unnecessary subtext… the title itself enough"; but per-permission one-liners kept "cause they need clear understanding of what it is".
- [2026-11-07] Battery: Android only gives "Optimized" when you tap the switch; "Unrestricted" requires tapping the words → explanation now gives the exact path and an "Almost: choose Unrestricted" nudge (designer's switch kept turning off).
- [2026-11-11] Mac first-run QR got instructions: "Open Lync on your phone and tap Pair with QR code. Use the same Wi-Fi as this Mac." (audit finding).

### Privacy of codes
- [2026-10-31] Codes masked in the notch: designer — "the code shouldn't be displayed on top of the mac when it arrived cause it is most sensitive of all" → notch card shows "••• •••" + "Copied" + sender; copy tooltip "Copy code"; VoiceOver still reads digits; right-click menu "Copy latest code from ‹sender›" (no digits).
- [2026-11-07] Widget rule: code never on the home screen ("a home screen is even more public than the notch").
- [2026-11-10] Designer: "should the number show or not we will leave it to the user in settings" → Mac setting, default off; later renamed "Show code digits on the card" after audit found the original name misleading.
- [2026-10-27] Screenshot-hiding feature removed at designer's request ("remove the you need to keep this in screenshot or not feature").
- [2026-11-11] "Hide notification and text previews" now also hides text on the live notch/menu-bar card (was a screen-share privacy leak).

### Mac UI
- [2026-10-25] Drag-to-send glow: designer wanted phone-theme colour (not purple), "not very pushy… if user is just moving files within mac… that pushy feel kind of irritates the designer". → nothing appears for drags elsewhere; glow only within ~260 pt of the notch after 0.25 s hold; text only near the end; drops pass through.
- [2026-11-07] Mac panel: Notifications as a separate tab beside Recent (designer), styled like phone filter chips with sliding pale pill and count badge; Clear moved into a list header ("3 items" left, Clear right); calls listed in Notifications; list cap 6 → 30.
- [2026-10-27/11-02] Notifications leave the notch after 2 s (was 6 s; designer: "notification should disappear in 2 seconds in mac"); call popup shrinks to a one-row "On phone" bar during a call (designer: "very less height"); call cards stay until closed with ✕ (designer: "it shouldn't disappear… if they want they can close").
- [2026-11-10] Bluetooth header calmed (designer: "looks distracting") → same "Connected" line in grey + one line "Files and texts need Wi-Fi"; new "Bluetooth is off · Turn on" line while on Wi-Fi (previously silent failure risk).
- [2026-11-10] Single-item delete × on hover in Recent and calls; designer caught that × shifted Copy left ("bad ux") → × placed before trailing buttons.
- [2026-11-10] Scrollbar removed (designer); audit later found hidden overflow → soft edge fade instead of bringing the bar back.
- [2026-11-11] Forget phone from the Home card (designer: "no need to go until the settings"); then "only one button forget phone… inside the card", red, top right; name removed from card; panel title = phone name.
- [2026-11-11] Multiple phones: designer asked "why even that needed" → option 1 chosen: keep multi-phone support but hide Settings › Phones list unless 2+ phones paired.

### Android UI
- [2026-10-31] Mac card redesign to match designer's mock: "Your Mac ›", MacBook cut off by darker panel, one status line "Connected for X • Mac N% charging"; phone battery dropped.
- [2026-11-07] Activity: ⋯ menu replaced by a red "Clear all" always visible (designer), ✕ icon removed (designer), dimmed when empty, Undo.
- [2026-11-07] Undo toast shortened to 3.5 s (designer: "no need to be there that long"), ring countdown pauses on hold; respects Android accessibility timing.
- [2026-11-07] Code card takes wallpaper colours with contrast ≥5.6:1 for every hue (test added).
- [2026-11-11] Home shows MacBook name instead of "Your Mac"; card min height 280 → 228 dp (designer: "fix the card height bruv"); latest item (code/text/link/file) sits right of the Mac card — designer reversed an audit-driven "code first" ordering.
- [2026-11-11] "Ready to paste on your Mac" removed from Recent rows (designer).
- [2026-11-11] Tab bar labels added (Home, Activity, Settings) after audit.

### Widget
- [2026-11-07] Designer first asked for two widget sets (Nothing + normal Android); after seeing both the designer narrowed scope: "we only need one widget… to send images or files and know about mac like charging and connected… nothing about code". → one widget, Mac name + status + battery/charging, Photos (pale pill) + Files; app fonts only; "just show not connected" (no last-seen); 4×2 and 2×2.

### Mac distribution
- [2026-11-07] Sparkle 2.10.0 + EdDSA key + appcast on GitHub Pages (later lyncapp.vercel.app); self-signed "Lync Local" certificate so every build is the same app to macOS (permissions persist); disable-library-validation entitlement; users do one "Open Anyway" on first install, then in-app updates.
- [2026-11-12] Single domain: "use lyncapp.vercel.app everywhere" (apps, feed, site, films).

### Visual system
- [2026-11-06] 8-pt spacing scale 4/8/12/16/24/32/40/48/64 shared by both apps; rules: 16 edges/card insets, 24 between sections, 8 under section titles, 12 icon-text, 4 title-subtitle, 48 min touch; controls centred on title line; truncate with "…".
- [2026-11-06] Radius scale 8/12/16/24/32 (designer: "yes fix the corner radius too"): Home cards 20/24/28 → 24; Mac panel 26 → 32; text fields 20 (phone)/14 (Mac) → 16.
- [2026-11-06] Icons from the designer's own icon library (designer: "use icon-library… a folder in my mac documents") via one shared manifest `icons.json` + generator; Phosphor removed; solid for tabs/status, outline 1.5 for small controls; 36 Android icons, 68 Mac SVGs.
- [2026-11-09] Send screen + Liftoff animation adapt to wallpaper (designer asked "should we do this… in ux perspective"). Decision: yes, because it's the most-seen moment and was the only hard-coded green screen; limits: Done = pale pill (never red), errors stay fixed red, grey wallpapers get tinted grey. Designer: "show me design first" → 5-colour HTML board → "build it in the app" → "same animation should be same as phone in mac also".

### Glyph (Nothing)
- [2026-10-27] Connect animation: link snaps shut on Matrix (~1.8 s); settings shown only on Nothing phones with Glyphs (designer).
- [2026-11-07] Designer: connecting and sending must differ → first arrows+fill, then a pixel Liftoff mirroring the app; designer asked for smaller link so the trail stays visible and smoother "rocket fire".
- [2026-11-11] Light phones (1)/(2)/(2a)/(3a)/(4a)/(4b) get real progress on the one SDK-allowed strip in 24 steps (designer: "add real progress on the strips"), fallback to breathing if refused.

### Settings copy
- [2026-11-07] "Ring over the lock screen" → "Find my phone — Ring this phone from your Mac to find it…" (designer: "explain that in better way"); Glyph rows describe what you'll see; mislabelled "Full-screen calls" fixed to "Find my phone"; "Turn on only what you want…" line removed.

## 4. Pivots and failures

- [2026-10-23] First BLE test: code didn't arrive after Wi-Fi off — Mac still believed TCP alive for ~1 min. Pivot to Mac scanning always.
- [2026-10-26] Codes expired while Home said "connected over Bluetooth": Mac had reconnected during DarkWake then slept; no BLE heartbeat, unconfirmed codes didn't break the link, phone stopped advertising once "connected". Fix: 15 s ping / 45 s dead on both sides, unconfirmed code tears down and re-advertises; wake check drops link if phone silent 6 s. Frozen-Mac test: code arrived ~6 s after unfreeze.
- [2026-10-26] Second sleep bug: Mac's re-subscribe never confirmed on a never-dropped radio link; Mac stopped looking; ignored "services changed". Fixed with resubscribe, 10 s rescan, clean reconnect.
- [2026-10-28/29] Emulator sleep test matrix (designer requested): both wake → ~1.2 s at +30 s…+20 min (incl. after a real 4 h Mac sleep); phone Doze + unrestricted → ~1.1 s; restricted battery at ~20 min → lost; code while Mac asleep, wake 3 min later → arrives 15 s after wake; wake 7 min later → lost (>5 min window). Led to 10-min hold and stale-tag fix.
- [2026-10-29] Designer's real report: "when both are not on same wifi the code or notification didnt came to my mac after few hours of sleep" → found stale BLE tag (Doze-paused timer) + Mac's ±15-min acceptance.
- [2026-11-11] Codes off Wi-Fi failed again: the Bluetooth backup switch had silently turned off (closing the explanation sheet turned it off even when granted) + stuck advertisements surviving reinstall. Fixed + new Home line "Bluetooth backup is off · codes need Wi-Fi · Turn on"; verified code delivered over BLE in ~5 s link-up.
- [2026-10-25] Drag glow iterations: (1) dull — blurred shape hidden behind an opaque black box (designer: "a bit dull and off"); (2) bloom + chevron + pill; (3) "very dull and saturates" — brownish because rose + near-complementary accent mixed as translucent layers, white core washed out; (4) only blend neighbouring hues (within 60°, else main ±35°), fully vivid, additive `.plusLighter`; (5) black drop card at the notch replaced so glow grows into the drop target ("Release to send · N files").
- [2026-10-27] "Notification is gone" after replying: root cause an elvis bug turning success into "gone"; plus own replies bouncing back as notifications → skip messages that are the user's own or match a reply sent in the last 2 min; Mac shows "Reply sent".
- [2026-10-25] Figma rebuild first done from a screenshot at wrong scale (assumed 360 dp; actual ~411 dp) → odd decimals (designer: "font sizes and spacing all are off like odd numbers and decimal values") → rebuilt from code tokens: 30 screens, 28 text styles, ~25 components, full auto layout (designer: "before going to mac I need everything in proper auto layout").
- [2026-10-25] A bulk rename overwrote screen names the designer had set; restored 12; rule saved to only name new frames randomly.
- [2026-10-25] Earlier Twitter mockup rejected: "nah not like this… very simple and clean with white background".
- [2026-10-26] "Look around first" button built then reversed in favour of landing on Home.
- [2026-10-26] Pairing animation feedback: from a distance the QR turned green instantly — designer wanted it to travel forward from its camera position and turn mint midway → scanner computes the code's location from its three finder squares; then "smoother… a bit faster… settings that apple follows" → critically damped springs, overlapping steps, no holds, 0.6 → 0.5 s forward, links form ~1.9 → 1.2 s; only the clasp keeps a small bounce ("the moment that has real momentum").
- [2026-10-27] Glyph connect animation didn't show after re-pairing: a 2-min debounce rule skipped it → fresh pairing always plays.
- [2026-11-07] Glyph sending link: designer "two pixels are going off" → 9×9 redraw; "now it is way way off" (pushed into the dark round corner of the circular Matrix) → "work until it looks pixel perfect" → traced from the app icon at Matrix size, centred within 137 lights, one-pixel gap kept so hooks read as interlocked; tests that link stays on the round display and glow never touches it. [2026-11-11] still "pixels misplaced" on the Lab → Liftoff link = clasp link with arms 2 px shorter, 2-px strokes (16 → 28 px).
- [2026-11-07] Mac tab spacing: designer "too clumsy… inserted with no space and hierarchy, follow proximity rule" → header row; 16 below tabs, 8 above list.
- [2026-10-27] Play prep removed the full-screen intent; designer objected ("make sure none of the features u are removing") → restored, later surfaced as an opt-in setting.
- [2026-10-25] PM-style review wrongly claimed SMS permission would be blocked; corrected — Play's companion exception applies; SMS Retriever/User Consent can't catch bank codes.
- [2026-10-30] "Firewall may block Lync" warning was a heuristic false alarm (firewall off) → now only when actually blocking, wording "Firewall is blocking Lync".
- [2026-11-07] First Lync Local build crashed (Sparkle library validation) → entitlement fix.
- [2026-11-12] Pushing to main triggered a Vercel auto-deploy that served an empty site (404 for every page and the DMG) → deploys only via `scripts/site.sh`; advise disabling Git auto-deploy.
- Launch film pivots — see section 7.

## 5. Feedback

- [2026-10-23] Designer's first-hand test: BLE worked ("yea i tested it worked"), immediately turned it into an onboarding-copy requirement.
- [2026-10-25] PM-lens review (designer asked for "honest… how a google PM gonna look at this"). Praise: copy ("Codes, already copied."), permission explanations (see / never-sees), every failure offers a fix, real Material You. Push-back: feels like a ported iOS app (grouped cards, unlabelled tab bar), Home spends best space on a 240 dp MacBook illustration while the latest code was 72 dp visible, three visual systems (onboarding/main/sending, 5 button styles), Galindo overused, 12–13 sp text at 68–78% white, repetition (name twice, Recent duplicates Activity), sending screen blocks the user, name "Lync" trademark risk (Microsoft). Several later fixed: tab labels, name once, Mac card/latest code layout, one button system via pale pill on send screen.
- [2026-10-27] Code review of the Noise work found 7 bugs incl. a path that could destroy the Mac key permanently (Secure Enclave open failing → new key overwrites) — fixed.
- [2026-11-06] 30-min Mac stress test: 71 sessions, 382 files (~475 MB, 25 cancelled, 22 cut mid-transfer), 214 calls, 220 codes, 194 texts, 413 notifications, 256 media updates, 191 malformed messages, ~2,300 junk connections; 0 failures/crashes; memory peaked 137–168 MB, ended 76 MB; ~68 open files, 7 threads flat. Visual check found notification ✕ not level with title and floating action button → triggered the 8-pt pass.
- [2026-11-11] UX audits: Mac 20 findings, Android 19 (39 total). Top nine fixed: text-preview privacy leak, hidden scroll overflow (edge fade), misleading code-digits setting, first-run QR lacking instructions, three different "Clear" behaviours unified (with Undo), latest code cut off on phone Home, rows whose tap opened a menu with only "Delete" (now missed call → dialer, sent text → copy), unlabelled tabs, Cancel→Done in the same spot (tap guard).
- [2026-11-07] Designer on film v1: dotted transfer lines "giving an off feel"; video "a bit blurry" → 4K lossless master.
- [2026-11-08] Designer on sound, repeatedly: "not giving premium feel at all", "clicking sound is a bit thud a bit harsh", "still work on the sounds it isn't good at all"; then specific rejections (vibration, whooshes, notch-appear, phone click, promise sound, logo reveal).
- [2026-11-08] Designer: cursor "isn't touching the buttons actually" → measured hit targets; it had stopped ~40 px below Answer/Reply/Send.
- [2026-11-09] Website: "we are not focusing only on notch remember that" → headline "Your phone, on your Mac."
- [2026-11-12] Tester message crafted around the designer's identity ("i'm a product designer, so i really care about how it feels") asking about setup friction, clutter, animation amount, discoverability; optional first-setup screen recording with a warning about personal content.
- [2026-11-13] Public Reddit reaction "so just KDE Connect" (see section 1).

## 6. Craft details

### Motion
- [2026-10-26] Apple-style rule set for pairing: critically damped springs, no bounce except the clasp, overlapping phases, no frozen frames; light haptic when links touch, stronger when they light up; Mac plays trackpad tap + "Glass" sound.
- [2026-10-26] "From the code" sequence: QR comes forward from camera spot (0.5 s), white → mint midway, modules round into mint dots, stream along curves into two held-apart hooks, melt into solid links, clasp with LinkCatch spring + small squash, glint, ring sweep, "You're linked." word by word. Mac mirrors it in place on its QR (~4.5 s total, both screens close together).
- [2026-10-25] Drag glow motion: brightens with approach, chevron bobs when close, breathes at target; Reduce Motion → fades only.
- [2026-11-10] Mac clear sweep: rows slide 28 pt right and fade, 35 ms stagger top-down, capped at 7–8 rows (~0.5 s max), live calls stay, Undo slides back, Reduce Motion clears instantly.
- [2026-11-10] Mac micro-motion on every click (designer: "every action… a bit of animation very minimal not too heavy"): icon moves in the direction it means (bell tips, send arrow nudges, gear turns, back/forward skip sideways, play/pause pops), Save crossfades to Show, cancelled clicks don't move, Reduce Motion respected.
- [2026-11-10] Copy button: fixed width "Copy"→"Copied" with tick pop (spring from 0.5 scale), icon buttons fill with accent, trackpad haptic, resets after 1.4 s; fixed mint-on-mint invisible tick.
- [2026-10-25/26] Earlier session work referenced: swipe-to-delete with velocity (−800 dp/s or 50% width), rubber-band 120 dp, merged undo for quick deletes, sending screen made non-draggable, continuous Liftoff with cached bitmaps (CPU 121% → ~70%), cancel/fail animations (shudder and part; sink back).

### Glyph
- [2026-11-07] Three distinct effects: connect = full-size clasp; sending = small link (7×7 → 9×9 → traced) with soft exhaust and pulses, frames 16 → 25 fps, sub-pixel blending; landing = blast off top-right, drop back bottom-left with overshoot; Find my phone = pulsing squeeze up to 30 s.
- [2026-11-11] Glyph Lab: an interactive board showing every Nothing phone's back and each Lync moment, so the designer could judge all devices without owning them (designer: "if I can visualize I can get back to any new changes").

### Copy and wording
- [2026-10-23] Accurate privacy claim: "nothing leaves your devices" rather than "we store nothing".
- [2026-11-07] Feature words over permission names ("Calls on your Mac" not "READ_CALL_LOG"); calm tone, no red, no "missing".
- [2026-11-09] Site copy subtraction pass: removed every line repeating something shown nearby; hero intro limited to 3 lines; "media" instead of "music" (designer).
- [2026-11-11] Bluetooth wording updates: "Text and clipboard go over Bluetooth. Photos and files wait for the same Wi-Fi."
- [2026-10-30] Problem wording precision: "Firewall is blocking Lync" (only when verified).

### Notch + menu bar parity
- [2026-11-07] Film shows the real Settings switch Notch ↔ Menu bar; [2026-11-09] site hero has an interactive Notch/Menu bar segmented switch with real panel screenshots, autoplay alternates modes; feature mini-cards lost their notch nub so they read correctly in either place; menu-bar panel shown in the features grid.
- [2026-11-10/11] All Mac changes (privacy hide, Bluetooth notes, clear sweep) applied equally to menu-bar mode.

### Colour
- Brand mint (glow #33ffab, mint #7fe3b0, pale #dafbee) used where no wallpaper colour exists; otherwise everything follows Material You; monochrome Nothing themes → soft white/grey.
- [2026-11-09] `LinkColors` recipe shared by Android and Mac (`LinkPalette`), with AA contrast test for every seed.

### Timings (designer requested a table, 2026-11-07)
- Notification popup 2 s; code card 2.5 s; Latest code card 10 min (Mac) / 1 min on phone Home matched to 60 s clipboard clear; incoming call until handled; missed call until closed; notifications kept up to 30.

## 7. Shipping

### Play
- [2026-10-27] Play prep: encryption rebuilt on Noise IK (official test vectors, byte-identical handshakes Android/Swift), Mac key sealed in Secure Enclave, BLE device keys/names encrypted (no tracking), release builds disable debug switches, Mac rate-limits pairing and floods, Apache 2.0, privacy policy, feature graphic, signed AAB with 16 KB alignment.
- [2026-10-27] Permissions audit: battery exemption dropped (opens battery settings instead), Find-my-phone setting added, update buttons route by installer (Play install → Play page; GitHub build → releases), "Send Mac link" button for Mac updates.
- [2026-10-27] Five store screenshots (Home, Sending, You're linked, Activity, Settings) at 1080×1920 with captions, from demo data; personal status bar cropped.
- [2026-11-07] versionCode 4 first upload; [2026-11-11] 5; [2026-11-12] testers on build 8 (verified matches current code; Glyph SDK + permission present; no API key needed at targetSdk 36).
- [2026-11-12] Closed test logistics: email list for friends, Google Group for newcomers; 12 testers × 14 days.

### Mac
- [2026-11-07] DMG + Sparkle + release script (`release-mac.sh` refuses without cert or bumped build); GitHub Pages hosted appcast, privacy page, download page with an "Open Anyway" drawing.
- [2026-11-12] Moved to lyncapp.vercel.app; site deploys via `scripts/site.sh`.

### Website (2026-11-09)
- Brief from designer: "very clean… not AI slop, check our product design quality and launch video quality", Play + DMG buttons.
- Same language as the app: ink background, phone greens, pale pill buttons, Figtree, Galindo only for accent words; no gradient text, emoji labels or all-caps; real app screenshots.
- Hero headline evolved "Everything from your phone, in your notch." → "Your phone, on your Mac." (not notch-only).
- Interactive hero: cards spring out of a working notch; click notch/menu-bar icon to open real panels; autoplay.
- Nav links and "Get Lync" removed (designer: "remove all the buttons", "remove get lync also"); footer adds maker links.
- Activity screenshot recaptured because the app no longer has Today/Yesterday labels (designer caught it).

### Launch film (Remotion, 2026-11-07 → 11-12)
- [2026-10-28] Studied six Flowjam launch films first (designer: "don't do anything, understand the visual direction"): one idea per frame, product UI as the set, text tells the story, one world of colour, soft depth, hook → reveal → 2–4 features → wide → logo arc.
- [2026-11-07] Direction "Light from the notch": dark world, only light is the phone's colour; 13-shot storyboard as a visual board.
- [2026-11-07] Designer pivot: screen recording → everything built in code ("it will be more cleaner and I guess that's how people make launch video") — crisp at 4K, true slow motion, cursor lands exactly, nothing personal by design; drift risk managed by comparing each rebuilt card to the Mac app's own snapshot renders.
- [2026-11-07] v1 56 s; v2 1:10 with opening question, music control, notch↔menu bar, dotted lines removed, 4K; v3 1:22 with the REAL Mac panel (3× snapshots) and real Android app in demo mode (designer: "i need show real app").
- [2026-11-08] Designer: features must happen "in app by going in app" (pause in the real panel, switch in real Settings) → v4.
- [2026-11-08] Designer: "nothing feels like a break or immediate cuts" → rebuilt as one continuous take: one world, one camera path, each moment closes its own cards; time-insert for the photo flight.
- [2026-11-08] Designer: show turning Wi-Fi off in quick settings with Bluetooth staying on; files physically flying into the notch with the Mac's real Liftoff (ported line for line, frame-deterministic); clean "No account / No cloud / No tracking" pills; hero shot of five cards streaming out of the notch, camera level.
- [2026-11-08] Sound saga: code-generated SFX → removed → library SFX → designer rejected most → audition page across 9 styles (UI SFX CC0 "Minimal") → analysed a reference film's soundtrack numerically (~36 SFX in 47 s ≈ one every 1.3 s, mostly <0.1 s bright ticks, loud ~184 BPM music, gaps before key moments, logo with no sting) → synth glass-bell palette rejected as "not premium" → realistic device recordings only (trackpad, finger tap, keyboard), peak ~−13 dBFS; flowing aurora background instead of black; 15% faster (85 → 74 s).
- [2026-11-09] Vertical 44 s short (1080×1920) in the reference's fast style, music "So Fresh" (135 BPM) cut on bars, drop on logo; fixed a slow-sounding intro by starting in the energetic section; 7 features at 2.7 s each.
- [2026-11-09] 16:9 film in the short's style, 53 → 62 s: 11 features on beat grid, new logo reveal (streaks, shockwave, wordmark slides from behind icon, glint) replacing the ring, Aurora background (Silk rejected — looked like the laptop wallpaper), "Your colors" segment showing wallpaper changes re-tinting widget and Mac panel, "Already have a notch app? Keep it. Lync moves to your menu bar." during the switch.
- [2026-11-12] Added "Pair" scene (Mac QR → phone scans → real linking animation on both screens → "You're linked.") and lyncapp.vercel.app corner link.

---

## Best story moments

1. **The code that died while the app said "connected"** (2026-10-26): reconstructing a Mac DarkWake at 5% battery that left a zombie Bluetooth link; codes expired under a green "connected over Bluetooth" label. Led to heartbeat, fail-fast on unconfirmed codes, and honest status — a design lesson about trusting your own status UI.
2. **"The code is the most sensitive of all"** (2026-10-31 → 11-11): masking OTPs in the notch, never on the widget, a user-controlled digits setting, clipboard managers skipping it, and the screen-share leak caught by audit — a privacy stance expressed through UI.
3. **The QR becomes the link** (2026-10-26): three motion directions prototyped; the chosen one turns the scanned code's own pixels into the logo, then refined from "turns green instantly" to "comes forward from where it was, mint halfway", with Apple-style springs.
4. **Not pushy** (2026-10-25): drag-to-send glow that only appears when you head for the notch, with five colour iterations ending in a hue-neighbour rule to avoid muddy complementary blends.
5. **AirSync vs Lync permissions** (2026-11-07): comparing a competitor's list-of-permissions onboarding and synthesising a calm, optional, feature-worded checklist — then removing the special Codes screen for consistency.
6. **Pixel-perfect on 137 round LEDs** (2026-11-07/11): the designer pushing "work until it looks pixel perfect" on a 13×13 circular Glyph Matrix, tracing the app icon so two hooks still read as interlocked, then extending real progress to strips on 8 other Nothing phones via a visual Glyph Lab.
7. **Shipping without an Apple Developer ID** (2026-11-07): Sparkle + a stable self-signed certificate so permissions persist and updates arrive in-app — a $0 Mac distribution decision made by a solo designer.
8. **The one-take launch film** (2026-11-07/12): moving from screen recording to code-built real UI, then to a cut-free single camera path, and a long sound-design hunt ending with realistic device sounds — showing taste-driven iteration.
9. **"We are not focusing only on notch"** (2026-11-09): repositioning the site headline to "Your phone, on your Mac." and an interactive hero switch proving notch/menu-bar parity.
10. **Stress test as design input** (2026-11-06): 30 minutes, ~4,000 events and 2,300 junk connections with zero failures, whose screenshots exposed misaligned ✕ buttons and seeded the cross-platform 8-pt spacing and radius system.
# Mined D — extracts c22df967 (11-08 → 11-11), 2d08d1b5 + dae411db (11-10 → 11-12)

Sources: c22df967 (incl. compaction summaries covering ~11-07/08 work), 2d08d1b5 and dae411db. The two 11-10 files are identical forks up to 2026-11-11T19:02; 2d08d1b5 continues to 11-12 16:23, dae411db branches at 11-12 16:23 (tester text, install counts, Twitter reply). Deduped below.

---

## 1. Problem & audience

- [2026-11-12] Designer's own framing for the r/mac post: an Android-plus-Mac user who missed "codes just showing up on the Mac" from the iPhone world. Final post opens on the moment: checking out on the Mac → "enter the code we sent" → phone in another room → unlock, read six digits, mistype one. The line "my friends with iPhones never think about this" makes it about parity with Continuity.
- [2026-11-11] Reddit post for the Nothing community: "i use a Nothing phone with a Mac and got tired of the whole 'iPhone people get all the cool continuity stuff' thing", so it's pitched to Nothing users who own Macs.
- [2026-11-11] Launch film brief from the designer: "doing shopping from mac and tired of checking otp again and again… shows the otp getting copied and directly pasted". The OTP moment is the main use case.
- [2026-11-12] r/mac copy: "i built it for those two moments" (codes and calls). Texts, files and music are secondary, so the pitch moved from a feature list to two moments.
- [2026-11-12] Designer pushback: "i dont wanna sound like another app cause they are multiple". There are many phone-to-desktop apps, so positioning has to show what's different (lives in the notch/menu bar and feels like part of macOS, no server, Bluetooth fallback at a café). Competitors are addressed without naming them ("most phone-to-desktop apps skip") so the post doesn't start a KDE Connect argument.
- [2026-11-12] Expected objection "How is this different from KDE Connect?" Prepared answer: built for the Mac (notch and menu bar UI), codes copied automatically, calls with Answer/Decline, Bluetooth fallback off Wi-Fi.
- [2026-11-11] Data safety rationale cites KDE Connect, which does the same job and shows "No data collected" on Play. Used as the benchmark for the privacy claim.
- [2026-11-12] Audience segments for recruiting: (a) tester-swap subs (r/AndroidClosedTesting, r/TestersCommunity), which count toward the 12 but rarely own a Mac or give feedback; (b) real target users in r/macapps, r/NothingTech, r/androidapps and r/mac; (c) India (r/developersIndia), where OTP-heavy shopping makes codes an easy sell.
- [2026-11-12] Unsolicited advice under the designer's tester tweet: recruit people already asking how to get Android notifications on a Mac, give one first task (pair + one test notification), and sort pairing failures apart from feature requests. Designer adopted it: a "first thing to try" message ending "works? reply 'paired ✅'. stuck? tell me where."

## 2. Constraints

- [2026-11-07/08] Play rule for new personal developer accounts: a closed test with ≥12 testers opted in for 14 consecutive days before production. "Engagement matters": testers who never open the app can get production access rejected.
- [2026-11-08] Biggest Play risk: SMS and Call Log permissions. Planned fallback if refused: a Play build without SMS/Call Log, with the full build on GitHub (codes from app notifications would still work).
- [2026-11-10] The SMS/Call Log "Cross-device synchronization" exception is "temporary, case by case". Store copy has to make SMS and calls visibly central; "Don't present Lync as an 'OTP reader'", because reading SMS only for codes is an invalid use.
- [2026-11-09] **Android 17 SMS OTP protection**: texts in WebOTP format ("@domain #code") are withheld from every app for **3 hours** except the default SMS app, the target app and companion-device apps. A real pharmacy-app login code never reached Lync; Android's broadcast history showed Lync was excluded.
- [2026-11-09] Android 17 also blanks code-carrying notification text for notification listeners (a Gmail code notification showed blank even in system records).
- [2026-11-09] `REQUEST_COMPANION_SELF_MANAGED` and `PROFILE_COMPUTER` are signature|privileged, so Lync can't use them. The workaround is a plain BLE association, with the Mac advertising a beacon UUID for 60 s.
- [2026-11-08] Bluetooth: the Android GATT server only sends "Service Changed" to bonded devices, Lync never bonds, the Mac's CoreBluetooth cache goes stale, and macOS rotates its BLE address.
- [2026-11-11] Android allows only ~16 BLE advertising sets. Lync's privacy ID rotates every 15 min; stop/start leaked sets until **14 stale advertisers** filled the slots and new ones failed silently.
- [2026-11-08] Wi-Fi throughput ceiling: both devices on 2.4 GHz channel 11 at 802.11n gives ~1.5–3 MB/s. Slow sends were the network, not the app (already streaming, WifiLock in place).
- [2026-11-09] Over Bluetooth only codes, calls, notifications and ring go across. Files, text and clipboard need Wi-Fi, and the UI has to say so.
- [2026-11-09] Vibrator.cancel only cancels vibrations started through the same Vibrator instance.
- [2026-11-08] Background: if "Run in background" is off or battery is "Optimized", Android kills Lync and the persistent notification disappears. Battery has to be "Unrestricted".
- [2026-11-07, restated 11-10] Designer decided **not to pay $99/yr for an Apple Developer ID**. The Mac app is self-signed ("Lync Local" cert) and updates via Sparkle; every tester must click "Open Anyway" once in Privacy & Security.
- [2026-11-12] The old right-click › Open bypass was removed in recent macOS; only Privacy & Security › Open Anyway works.
- [2026-11-11] **Play Protect enhanced fraud protection (India)** blocks sideloaded apps that request SMS/notification access. The release APK showed "harmful app" and wouldn't install; USB install then also failed (`INSTALL_FAILED_VERIFICATION_FAILURE`). Play internal testing became the only install route, and testers must never get the APK directly.
- [2026-11-11] A leftover data record of an old self-signed build in the phone's secondary profile blocked the Play-signed install (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`), because Play App Signing uses Google's key and not the upload key.
- [2026-11-11] Play Store graphics: Play rounds icon corners itself, so the icon must be a full square. Screenshots shouldn't show other brands (old shots had real bank/food-delivery names).
- [2026-11-11] Play form limit: "Instructions for review" max 500 characters, so it was rewritten to ~440.
- [2026-11-11] Foreground-service declaration requires a video link; release can't go to review without it.
- [2026-11-11] Target audience 18+ only. Ticking under-13 would bring the Families policy, which could block SMS/Call Log.
- [2026-11-10] Solo-builder admin: $25 Play fee needs a Visa/Mastercard with international e-commerce enabled (RuPay/UPI not accepted). Several of the designer's cards failed first.
- [2026-11-11] Designer: "im might make apps in future which are payable… not solely about lync". So developer name is a personal/studio name, not "Lync", and trader status stays "not a trader" (declaring trader would publish a home address in the EU).
- [2026-11-11] Name risk: "Lync" was a Microsoft product, so the store title became "Lync: Android to Mac" (also helps search). A trademark search is still on the to-do list.
- [2026-11-11] Vercel subdomain "lync" was taken: first "lync-theta" → designer: "remove theta in name only lync" → `lync.vercel.app` belonged to someone else → settled on **lyncapp.vercel.app**.
- [2026-11-09] Privacy promise as a hard constraint: listing, landing page and Data safety all say "No accounts… no cloud, no ads, no tracking" / "collects no data".

## 3. Decisions

### Positioning & copy
- [2026-11-09] **"we are not focusing only on notch remember that"**: designer pushed back on a landing-page hero reading "Your phone, in your notch." It became **"Your phone, on your Mac."**, notch-only wording was removed sitewide and the menu-bar version was shown alongside. Saved as a lasting rule for all copy, film and onboarding.
- [2026-11-09] Same fix in the Play listing. Short description: "Codes, calls, texts and files from your Android phone, right on your Mac." (73/80 chars). Calls: "See who's calling in the notch or menu bar". Sending: "drop them on the notch or the menu bar icon".
- [2026-11-09] Designer asked "are we using same design for both notch and menu bar…" and requested a side-by-side table. Answer: one shared view for all 10 card types; only the frame differs (notch: flat top joined to notch, black→phone colour fade, no shadow; menu bar: rounded on all four corners, phone colour all over, shadow and thin border). Rationale: "the menu bar version is the notch card set free of the notch". Macs without a notch use the floating pill, which looks the same as the menu bar version.
- [2026-11-11] Reddit copy: "if you already have a notch app, keep it, Lync just sits in the menu bar". Coexistence with other notch apps is used as a feature.
- [2026-11-11] Store title "Lync: Android to Mac" over plain "Lync", to separate it from Microsoft Lync and help search.
- [2026-11-11] Full description leads with the iPhone/Mac analogy, then codes ("already copied… before you pick up your phone"), calls, texts, send anything, ring your phone, widget, Glyphs, then "Private by design" ("Every feature has its own switch"), then "free and open source".
- [2026-11-11] Category Productivity over Tools ("less clutter and fits better").
- [2026-11-11] Reddit post rewrites driven by the designer: "very casual you know how reddit is" → "not too much explanation needed" → testers join by emailing/DMing their Play Gmail (designer: "for joining i will ask them to send me mail which is easy way"), asked by DM so emails aren't public → "mention about the glyph also one or 2 lines".
- [2026-11-12] r/mac version leads with the Mac side; honest about the unsigned app up front ("since i'm not paying Apple's $99 yet") to head off "is this malware?" comments.
- [2026-11-12] Privacy line in the r/mac copy: "nobody else ever sees your codes (including me)" and "the message itself never comes across, just the code", answering the worry before anyone asks.
- [2026-11-12] Designer rejected a Telugu-script/mixed tweet ("yo just in english man") and went with minimal English tweets for the Telugu tech community.
- [2026-11-12] Tester ask kept light: "if you like it, keep it installed for 14 days". People stay longer when it doesn't feel like a chore.

### OTP / codes
- [2026-11-09] Designer: "how long this code stays here?" → it stayed 5 min (clipboard 1 min, expiry 10 min). Designer: **"it should only stays for 1 minute max"**. Mac code card now leaves the panel at **60 s**, the same moment it comes off the clipboard, even with the panel open. **5 min → 1 min.**
- [2026-11-09] "yes do the same on phone": the phone's Home "Latest" card had no time limit (an old code could sit for hours). A code now holds it for **60 s** (`CODE_CARD_MS = 60_000`), then the card switches to the newest file/text or disappears; the code moves into Recent. Phone and Mac now match: 1 min on screen, 1 min on clipboard.
- [2026-11-09] Clipboard behaviour: after 1 min Lync removes the code and restores the previous clipboard, unless the user copied something new. The Copy button re-arms it for another minute.
- [2026-11-09] Android 17 fix: Lync becomes the Mac's companion app (the exemption smartwatch apps get). First shipped as a separate Settings row "Every code, right away" (Android 17 only) for a quick test.
- [2026-11-09] Designer: "why this is specifically there right now?" then **"i dont want some button to be specifically shown people will wonder why there are 2 settings for same code related features"**. Merged into Codes: turning on Codes asks for SMS permission, then Android's "let Lync manage your Mac" dialog in the same step. If skipped, the Codes row says "Some codes arrive 3 hours late until you link your Mac" with "Link Mac". **2 settings → 1.**
- [2026-11-11] Follow-up: "the code ui text is so large see the button". "Link Mac" moved from beside the switch to a small green link under the Codes description (like "Choose apps"), so the description gets full width.
- [2026-11-11] Mac setting renamed "Show codes when they arrive" → **"Show code digits on the card"**, because new users saw "••• •••" and thought it was broken.

### Settings simplification
- [2026-11-09] Designer: "whats the send clipboard tile" → "make it mandatory one let it be no need specifically to be there in the settings". The Quick Settings tile stays available from the system tile editor; its Settings row was removed.
- [2026-11-08] Removed the "Turn on only what you want…" footer text in Settings (designer request).
- [2026-11-08] "remove unnecessary subtext… the title itself enough". Kept only per-permission one-liners.

### Activity / lists
- [2026-11-08] Designer: "give clear all option in recents in activity in all 4 tabs" → "instead of 3 dots and clear all just keep clear all button" → "need red color… visible all the time" → "remove the cross icon… it should disappear when nothing is there to clear". **⋯ menu → red "Clear all" text button (48 dp capsule), hidden when the list is empty.**
- [2026-11-09] Designer: "remove today yesterday things… work on the spacing… close spacing kind of making it feel clutter". Activity day groups removed (one list; time today, short date older). Mac Texts window drops Today/Yesterday (full date in dividers, e.g. "Sunday 8 November").
- [2026-11-11] Clear all made the header jump. The page title row now always reserves room for a trailing button, so the tabs don't move (also applied to Home and Settings).
- [2026-11-11] Designer: "when the name of the device is long leave the end with dot i want it to be in single line". Activity row titles are now single-line with ellipsis; subtitles stay full.
- [2026-11-11] Review fix: rows whose menu only offered "Delete" now do something useful (missed call opens dialer, sent text copies).

### Mac panel
- [2026-11-11] Designer: "keep this right here and remove android phone and adjust the spacing of the card". "Forget phone" moved into the bottom row (status left, button right). "Android phone" label removed; the connected line was shortened to "62% battery, charging" because "· just co…" was truncating and the header already says Connected.
- [2026-11-11] Mac panel is capped at 600 pt with no scroll bar. Chose a soft fade at the edge that has more content over bringing back the scroll bar.
- [2026-11-11] Clearing a notification worked 3 different ways (Undo / no Undo / card Dismiss). Unified to one behaviour with Undo everywhere.
- [2026-11-11] First pairing screen got instructions ("open Lync › Pair, same Wi-Fi" / where to scan).

### Bluetooth & ring
- [2026-11-09] Designer: "can i make the phone ring when both are not connected on wifi?" Ring now falls back to Bluetooth (~10 m range: "finds a phone lost in the room… not one left across town").
- [2026-11-09] Mac card over Bluetooth said "Not connected" while the top card said Bluetooth. Fixed to **"Connected over Bluetooth"** with the green link icon.
- [2026-11-08] Mac panel takes the phone's wallpaper colours on Bluetooth too, not just Wi-Fi (designer asked for parity).

### Theming
- [2026-11-08] Designer: "when connected these colors also should adapt to the phone wallpaper just like other elements". Code card and code accent now derive from the wallpaper hue (`codeCard = hsl(hue, sat*0.55, 0.13)`, `codeAccent = hsl(hue, 0.65, 0.72)`), with brand forest/mint as the default and a contrast test on the digits.
- [2026-11-11] Designer: onboarding link icon picked up the wallpaper colour, but "that should be green cause it is still onboarding". Onboarding always uses brand green.

### Onboarding & permissions
- [2026-11-08] Onboarding only on fresh install; the permission screen only when connecting a new device ("onboarding shouldn't always come when reconnecting").
- [2026-11-08] Compared against AirSync screenshots ("what differently we are doing… whats the best way"). Chosen approach: after first pairing, one summary checklist ("Choose what reaches your Mac.") with 8 switch rows (Codes, Calls, Texts, App notifications + "Choose apps", Alerts on this phone, Bluetooth backup, Stay connected, Find my phone), plus "Turn on the rest" / "Done for now". Gentle and skippable, every item can be turned off. Designer: "make sure the onboarding isnt too harsh".
- [2026-11-08] Designer: "why only codes permission had a separate screen… everything should be consistent". So: one consistent checklist and no nav bar during the permission screen.
- [2026-11-11] Battery popup covered "Turn on the rest" and was almost unreadable. Now it sits above the buttons and becomes a rounded card with the button underneath for two-line messages; copy "One more step" / "Tap the words 'Allow background usage' and pick Unrestricted."

### Analytics / privacy
- [2026-11-09] Designer asked for in-app heatmaps "even further [than] testing phase… does that affect any user experience or privacy". Rejected: session-replay/heatmap tools would make "no tracking / collects no data" false, would capture OTPs and messages, and would add Play SMS-review risk. Alternatives: Play vitals, watching 3–4 testers screen-record setup ("5 people tells you more than a heatmap"), later an opt-in anonymous counts switch.
- [2026-11-11] Designer asked again: heatmap "only for testers". Same answer (testers install the same build that goes public). Chosen design: **opt-in "Send feedback"** in Settings › About. Counts-only usage summary kept **on the phone**; it leaves only if the tester taps Write email and sends it (they can read/edit it first), so "No data collected" stays true. Report = screens opened, actions (codes/files/calls), setup choices, switches changed, link type, problems shown, app version, phone model. No codes, messages, names, numbers or files. Shipped as **version 8**; privacy policy got a paragraph.

### Distribution
- [2026-11-11] Designer: "the sparkle thing to auto push the updates in dmg file cause we are not uploading app store". One release command builds the DMG, creates the GitHub release, uploads, verifies the download, then pushes appcast.xml (the feed waits for the DMG so installed Macs never fetch a missing file).
- [2026-11-11] Designer: **"main source to download mac app is our website not github"**. Site moved to Vercel and serves the DMG itself (`/download/Lync.dmg` = latest, versioned path too). GitHub keeps a copy, the film end card points to the site, and the old /PRIVACY redirects to /privacy.
- [2026-11-12] Designer: "is it better to lead user through dmg opening from this warning" → "i want to tell in text how to open" → "no no give me text to send them". Chose a plain-text DM over an on-site modal or a DMG background. Steps: drag to Applications → open → "Done" (NOT "Move to Trash") → Privacy & Security › Open Anyway → then Pair my Mac. Rationale: tell people **before** they see Gatekeeper so the warning feels expected; otherwise "many testers will think it's malware".
- [2026-11-11] Sent version 7 for review rather than waiting for the feedback button, so the 14-day clock starts sooner. Version 8 ships as an update during the test (Google looks for updates).
- [2026-11-12] Designer reasoned: "if i send to testers in closed testing already that doesnt make sense right cause that 14 day period wont start". So: collect Gmails now, optionally give the internal-test link for early use, send the closed-test link once approved so everyone's clock starts together.
- [2026-11-11] Closed test available in all countries (Reddit testers anywhere; only listed emails can install).

### Code health
- [2026-11-12] Designer: "how long is our code… dont u think that many lines is unnecessary… review it once". Audit verdict: ~40,500 lines / 210 files / 46 commits since 19 Oct (Kotlin 19.3k, Swift 13.1k, TS/Remotion 4.4k). Only ~450–600 lines (~2%) removable; dead code near zero; real issues are duplicated Wi-Fi vs Bluetooth message handling, notch-position math in 6 places, and 4 oversized files (App.kt's 860-line Tabs(), LinkManager 1,700, PopoverView/AppModel ~2,070 each).
- [2026-11-12] Designer: **"we will do the cleanup after testing phase done"**. Cleanup deferred to after the closed test so nothing destabilises week one. Order: merge Wi-Fi/BLE handlers → remove dead code → split files. Keep OEM workarounds, BLE recovery, notch tricks, security code and Sparkle.
- [2026-11-09] Repo audit requested by designer ("nothing is leaking… cleanly arranged code"): no secrets in history, signing keys outside the repo, test hooks off in release, logs never contain message text or codes. Third-party reference videos and sound effects were git-ignored (licences don't allow redistribution). Internal "Wallhop" name and the long files left until after launch.

## 4. Pivots and failures

- [2026-11-09] **Lost OTP investigation**: a real 4-digit pharmacy-app code never reached the Mac despite an open BLE link. The first fix assumed a swallowed send error: codes can no longer vanish (kept, shown as "didn't reach your Mac", retried), plus a second-chance inbox scan 1.5 s after the SMS app posts, plus step logging. A second code also failed, which revealed the real cause, Android 17's 3-hour OTP hold. Fixed via companion association; the next code arrived "within a fraction of a second". A bug changed the design: a new permission step folded into Codes.
- [2026-11-09] Separate "Every code, right away" row → reversed to a single Codes setting after designer feedback (see §3).
- [2026-11-08] **Mac stuck on Bluetooth**: a stale GATT cache (no Service Changed without bonding). Added self-heal: after 2 failed tries, restart CoreBluetooth. Verified recovery by reinstalling the phone app while linked: dropped and relinked in ~**12 s** with no restart.
- [2026-11-08] Earlier BLE fixes: stale advertising flag, restart churn (first fix over-restarted, so throttled to 20 s), returning Mac rejected (a different-address link is replaced only if the old one is quiet >20 s).
- [2026-11-11] Designer: "when it is not connected on same wifi and bluetooth was on the devices are not connected… why is it repeatedly happening". Root cause: 14 leaked advertising sets from the 15-min ID rotation. Fix: keep **one** advertiser and update its ID in place, retry every minute on failure, and when Bluetooth is busy the Bluetooth backup row tells the user to toggle Bluetooth. Verified after v7: **14 signals → 1**.
- [2026-11-09] Ring over BLE worked, but the bell button was hidden off Wi-Fi (designer: "i couldnt see"). Fixed in 3 places (panel bell, phone-card context menu, notch/menu-bar right-click).
- [2026-11-09] "even after i stopped it is vibrating my phone": Vibrator-instance mismatch. Now keeps the handle and cancels it; the buzz uses USAGE_ALARM so it vibrates through Do Not Disturb like the ring sound (30 s timeout).
- [2026-11-08] Glyph Matrix 9×9 mini link: "two pixels are going off" → first fix "now it is way way off" (pushed into the round matrix's dark corners) → designer: **"work until it looks pixel perfect"**. Fixed with a round mask (137 LEDs within radius 6.5 of a 13×13 grid) and the hooks traced so each short end is collinear with the other's long arm.
- [2026-11-08] Liftoff speed lines "cluttered and overlapping" (designer). Reworked to 5 fixed lanes [0, −0.34, 0.17, −0.17, 0.34], uniform width, distance-based life and fade.
- [2026-11-08] Intro "Send it. Paste it." animation overlapped the text, so it moved toward the middle and up (180 dp, centered, offset y 24).
- [2026-11-08] Battery setting kept "turning off" (Optimized vs Unrestricted): toast plus guided steps.
- [2026-11-11] Mac reinstall crashed twice on launch: wrong signing stopped Sparkle from loading. Rebuilt with the project script.
- [2026-11-11] Store screenshots: first plan was capturing a sample-data "Preview" build. Designer: **"dont take screenshot of my app you know the design right make the designs from that"**. The 5 store screens were drawn in code from the design tokens (Galindo/Figtree, brand green, 24 dp groups, labelled tab bar) with fictional brands (Halo Bank, Pine Market, Orbit Mail).
- [2026-11-11] Store graphics "FIX THESE IMAGES": the icon had its own rounded corners/margin, giving a white frame on Play, so it became a full green square. The feature graphic link was too big and clipped, with noisy dots, so it was made smaller, fully inside the frame, dots removed.
- [2026-11-11] Content rating: "Users can interact" first answered No, then corrected to **Yes**, because replies from the Mac go to other people as real SMS. Result: Everyone/3+ with "Users Interact".
- [2026-11-11] Full-screen intent: first suggested "Alarm", final answer **"Other"** (Find my phone is one feature, not an alarm app; Lync already asks the user for full-screen permission in setup).
- [2026-11-11] Review video v1 masked everything outside Lync's card, but never showed the SMS/call arriving on the phone, a common rejection reason. [11-12] Designer pushback: "is it for sure you need to record with 3rd device?" No: two simultaneous screen recordings are enough. Designer: "try not to cut off the screen there isn't much sensitive information". v2 is full-screen Mac with only the caller's number blurred, 1:25, 1920×1080, silent.
- [2026-11-12] **Site outage ~2 h**: an empty deployment replaced lyncapp.vercel.app, likely a Git-triggered deploy of the wrong folder. Restored with the site script. The script now fetches the released DMG if there's no local copy and refuses to deploy without one; recommended disconnecting Vercel's Git integration.
- [2026-11-11] Reversed in the same minute: a proposed multi-role workflow setup the designer didn't want ("no no revert"). Not product-relevant.
- [2026-11-11] Watercolor visual direction requested ("do one version with watercolors like this", referencing a pink watercolor page) and abandoned/unclarified.

## 5. Feedback

### Designer's own testing (self-dogfooding)
- [2026-11-08] "the notification is disappearing after sometime": explained Run in background / battery; Mac notch notification cards auto-hide after ~2 s by design and stay listed in the panel.
- [2026-11-09] Screenshot UI review (designer: "check these kind of ui issues and get back to me before fixing" → "fix all of them"). 10 issues:
  1. toast text touching the pill edges (always 12 dp padding now);
  2. 3-line message "Join the same Wi-Fi as your Mac." → **"Join your Mac's Wi-Fi."**;
  3. countdown ring read as a loading spinner → a thin outline around the action button that empties;
  4. toast floated flat over the "Recent" heading → soft shadow;
  5. Mac card text cut at the screen edge → full-width cards with a peek;
  6. waiting card with a big empty gap → content on top, Cancel at the bottom;
  7. "0 B of 5.1 MB" with a moving bar → "5.1 MB · sends when your Mac is back", no bar until sending;
  8. hard dark band under the header → longer eased fade (solid + 64 dp);
  9. Text/Clipboard chips looked disabled → undimmed, explanation line under "Send to Mac";
  10. Wi-Fi card buttons misaligned → aligned, shared width, stacked when fontScale > 1.3.
- [2026-11-09] Designer: "i guess there are lot of bugs and problems" after a missed OTP. That led to the Android 17 discovery.
- [2026-11-09] "whats left for publish… everyday im finding issues so i want to push everything at once". Batching fixes into one push; 52 uncommitted files at that point.
- [2026-11-11] Designer screenshot batch (5 images): Activity header jump, onboarding link colour, cramped "Link Mac", battery popup. All fixed → v6.

### Internal UX audit (pre-release)
- [2026-11-11] Review of both apps found **39 issues**, 9 blocking:
  - Mac **privacy leak**: texts showed in full on the live card with "Hide previews" on, which matters during screen sharing; fixed first;
  - panel cut off with no scroll hint;
  - "Show codes" naming;
  - no pairing instructions;
  - 3 different clear behaviours;
  - phone latest code half off-screen (now shows first);
  - Delete-only menus;
  - **tab bar icons without labels** (labels added);
  - Cancel turning into Done in the same spot (taps briefly ignored on the swap).
  - The other 30 were polish (e.g. "1 apps" typo, small touch targets).

### Play review
- [2026-11-12] Closed-test release (v7) **approved in ~40 minutes** (published 10:19 AM). 16 changes submitted (listing, app content, declarations).
- [2026-11-11] The first internal-testing upload only warned about native debug symbols (Android's own libraries), which is harmless.

### Social / testers
- [2026-11-12] Generic advice tweet under the tester call (see §1), used as a recruiting opening; the reply invites them and asks for the 14 days and referrals.
- [2026-11-12] Designer couldn't see download counts. Play stats lag 1–2 days, and the Dashboard shows "X of 12 testers / X of 14 days". Mac: the site doesn't count downloads; option: count appcast.xml requests as a proxy for active installs (privacy-friendly).

## 6. Craft details

### Motion / gestures
- [2026-11-08] Designer: "/gestures… rework on gesture and interaction and make them look smooth and premium". Changes:
  - snap-back spring with slight overshoot (damping 0.8, stiffness 520; 1.0 under Reduce Motion), dismiss spring(1, 400) with no bounce;
  - sheets, toasts, the received popup and the share sheet can be caught mid-motion (`startDragImmediately` while settling);
  - swipe-to-delete reveal drawn in the draw phase (no full recomposition per frame), label rides in with the red;
  - firmer haptic on delete, light tick at the halfway line;
  - **swipe-to-delete re-enabled under Reduce Motion** ("swiping is your own motion"), just without bounce.
- [2026-11-08] Mac two-finger fling on notch cards: trackpad haptic `.alignment` tick when crossing the −40 dismiss line ("the same kind of tick macOS gives when snapping windows"), snap-back 0.8, a second swipe ignored while dismissing.
- [2026-11-08] Mac toasts: length = 3.5 s with an action, 2 s plain, 6 s with detail. Hover pauses, unhover resumes over 1.5 s; ⌘Z for Undo; countdown ring; undo window 4 s. Designer: "no need to be there that long undo one".
- [2026-11-08] Pager swipes (Activity, onboarding) left on the standard pager: already correct, not reworked.

### Liftoff / sending animation
- [2026-11-08] Speed lines: 5 lanes, reach 1.1, spawn rate 9/s (18 on done), uniform width 0.032, opacity `0.7*min(1,(1-life)*8)*life`.
- [2026-11-09] Designer: "when user sending files or images through widget… the animation should appear in the widget… same as the one we had… adapt to all size of widget". Widget plays the **same Liftoff**, drawn by the same code in wallpaper colours as a seamless **1.667 s loop** (15 spawns at 9/s): ViewFlipper with 30 frames at 240 px, flipInterval 56 ms.
- [2026-11-09] Widget states: sending (Liftoff + "3 photos · 64%"), Waiting / "Waits for your Mac", "On your Mac" (4 s), "Didn't send" (broken link, tap to retry).
- [2026-11-09] Widget sizes: small 2×2 (animation fills the card), wide 4×2 (text left, animation right). Only text and percent update (partial updates in 5% steps) to save battery.

### Glyph Matrix (Nothing Phone 4a Pro)
- [2026-11-08] Designer: "animation for connecting and animation for sending should be different". Connecting = "the link snaps shut"; sending = "the link flies with a trail behind it". Settings rows got these subtitles, plus "Finding your phone" for ring.
- [2026-11-08] Designer: "can we do sending animation just like the phone and mac one… replicate exact one" plus "the rocket fire… a bit more smoother… the link icon will be small so all the behind things… will be visible". Result: a small traced 9×9 link with exhaust glow in lanes, never 8-adjacent to the link, cosine wave over 520 ms, a 40 ms ticker, a 180 ms crouch before liftoff, then blast-off/return/fade with a 2 s release delay.
- [2026-11-11] Reddit copy: "on Nothing phones the glyphs join in too: they light up when your Mac rings the phone, pulse when it connects, and fill up as files send. you can switch each one on or off".

### Spacing system (premium feel)
- [2026-11-09] Designer: close spacing "making it feel clutter". Spacing was changed at the token level so every screen updates at once:

  | Token | Before → after |
  |---|---|
  | Phone screen gutter | 16 → **20** |
  | List row vertical padding | 12 → **16** (rows 72 one-line / 76 two-line) |
  | Icon→text | 12 → **16** |
  | Section gap | 24 → **32** |
  | Title→content | 8 → **12** |
  | Mac panel gutter | 16 → **20** |
  | Mac blocks | 16/24 → **24/32** |
  | Mac settings groups | 24 → **32** apart |

- [2026-11-09] Trade-off accepted: the Mac panel keeps its 380 width, so some Recent lines truncate sooner.
- [2026-11-09] Icon tiles 36 → **40** with 20 glyphs; dividers inset to 72 to align with the row text; chip/pill icons 18 → 20.

### Toasts / errors / copy
- [2026-11-09] Problem copy unified: "Join your Mac's Wi-Fi." for text, files and not-on-Wi-Fi.
- [2026-11-09] Transfer-waiting copy: "<size> · sends when your Mac is back".
- [2026-11-11] Battery: "One more step", then "Tap the words 'Allow background usage' and pick Unrestricted."
- [2026-11-09] Codes row: "Only the code, never the message". Unlinked state: "Some codes arrive 3 hours late until you link your Mac".
- [2026-11-09] Onboarding codes copy: "Lync reads incoming texts to find login codes. Only the code goes to your Mac, encrypted, never the message."
- [2026-11-08] Clear-all toasts: "Cleared Activity" / "Cleared codes|files|calls".
- [2026-11-09] Mac first-run hint differs per mode: "Lync lives in the notch — click it" vs "Lync lives in the menu bar — click its icon".

### Brand / palette
- [2026-11-10] Mac brand palette:

  | Token | Value |
  |---|---|
  | top | #2B825E |
  | mid | #1E4837 |
  | card | #162820 |
  | pale (mint) | #DAFBEE |
  | onPale | #165A3E |
  | danger | #FF6B61 |
  | success | #5CD680 |

  Surfaces are white 0.07 and chips white 0.13. Fonts: **Figtree** (UI) and **Galindo** (titles).
- [2026-11-10] Notch card: 400 wide, padding 16, bottom corners 24, gradient black 0/0.45 → #162820. Mac panel: 380 wide, gutter 20.

### Figma parity
- [2026-11-09] Designer: "update the design in our figma file… font sizes spacing and all should be perfect". Figma components were updated from the app's code values (list rows, icon tiles, section headers, toast with Detail/Button props), so all ~40 phone screens inherited the changes. Activity was merged into one list with Clear all, plus Home/Settings gaps. New frames get random names (designer's rule).
- [2026-11-09] Onboarding in Figma: new "Choose what reaches your Mac." checklist frame (8 switch rows), Liftoff re-centred, text gap 10 → 8.
- [2026-11-09] Designer: "design the mac design also in figma". New Mac section: Home in the notch **and** Home in the menu bar ("both places get equal treatment"), Settings, first run (QR + shortcut step), 6 notch cards (code, call, photos, text, notification with Reply, "2 of 3 sent" problem), 3 toasts, 21 Mac icons, `mac/…` colour variables, and components (pill/round button, switch, tab, rows). All editable layers, no flattened screenshots.

### Marketing assets
- [2026-11-11] Launch film OTP scene (~6 s, first feature after the notch appears):
  - Mac checkout for a coffee set → "Pay";
  - 6 empty boxes, the bank code slides out of the notch marked **Copied** ("No reaching for your phone.");
  - ⌘V, digits drop in one by one → Verify → "Order placed" ("The code is already copied. Just ⌘V.").
  - The film went 53 → 57 s; one 8-beat music bar repeated so later scenes stay on beat.
- [2026-11-12] The final wide film is 62 s, with a new QR-pairing scene and the lyncapp.vercel.app end card.
- [2026-11-11] Reddit image: a film frame of the Mac notch card next to the phone's Activity, headline "Just your two devices." in Lync green, 1920×1080.
- [2026-11-12] Designer: "make a better mockup… minimal and white background like the 4 phones mockup". White 1920×1080 post image: icon + wordmark, "Codes, calls and texts from your Android, **right on your Mac.**" (green ending), 4 phones (Sending at 63%, Home with latest code, Activity, Settings), footer "Free · No account · No cloud · lyncapp.vercel.app". Generated by a script so it can be redone.

## 7. Shipping

- [2026-11-08] Release AAB 1.0.0 (versionCode 4, targetSdk 36, minSdk 29), 5.9 MB, signed with the upload key.
- [2026-11-11] Pre-upload checks: **87/87 unit tests pass**, 0 lint errors (58 non-blocking warnings), not debuggable, backup off (so no codes/texts end up in Google backups), R8 shrink/obfuscate with mapping inside the bundle, permissions match the declared use.
- [2026-11-11] Commit 0247ee4 (190 files) pushed. Signing keys, keystores and the Glyph AAR stayed out.
- [2026-11-11] Version cadence in one day: **v5** (9 audit fixes) → **v6** (header jump, onboarding green, Link Mac, battery popup) → **v7** (single-line Activity titles + BLE advertiser fix) → **v8** (Send feedback + new site links).
- [2026-11-11] Play Console setup walked through in order:
  - developer account (trader status: not a trader; developer name);
  - Create app (package `com.santhoshsunkara.lync`, Free);
  - internal testing with Play App Signing (Google-generated key);
  - Sign in details: "All or some functionality is restricted", because pairing uses a QR code and actions happen on another device; reviewer note explains the Mac app is needed;
  - Ads: No;
  - content rating Everyone/3+ with Users Interact;
  - target audience 18+, "restrict minors" left unticked;
  - Data safety: **No data collected or shared**;
  - government/financial/health: No;
  - Productivity; store listing;
  - SMS/Call Log under **Cross-device synchronization** (RECEIVE_SMS, READ_SMS, SEND_SMS, READ_CALL_LOG justified one by one);
  - foreground service = Connected device / "Continuous data transfer to an external device";
  - full-screen intent = Other;
  - Advertising ID: No.
- [2026-11-11] Review video v1: 3 clips (phone background + notification, SMS code to Mac, call on Mac), masked to Lync-only, 1:14, no audio. [2026-11-12] v2: full-screen Mac, caller number blurred, 1:25.
- [2026-11-12] Submitted 16 changes. **Closed test approved in ~40 min**, track Closed testing (Alpha), version 7, all countries, "Lync Testers" email list, feedback email set to match the in-app button.
- [2026-11-12] Tester onboarding message: opt-in link → Become a tester → install from Play; Mac app from lyncapp.vercel.app; Open Anyway once; Pair my Mac by QR; "please keep Lync installed for the next 14 days"; feedback via Settings › Send feedback or reply. Send in BCC for groups.
- [2026-11-12] Feedback channels for testers: Play "private feedback to developer", in-app Send feedback (v8), direct DM, GitHub Issues.
- [2026-11-12] v8 as a closed-test update: lighter review, same declarations carry over, the 14 days don't reset, and it counts in favour for production access.
- [2026-11-11] Mac release **mac-v1.0.0** on GitHub. The DMG (5.8 MB, self-signed) was re-downloaded and verified byte-for-byte; appcast.xml (build 3) pushed only after the DMG was live; Sparkle checks daily.
- [2026-11-11] Website moved from GitHub Pages to **Vercel**: lync-theta → **lyncapp.vercel.app**. Pages: home + /privacy; DMG served from the site; internal docs excluded; all 10 hard-coded links switched (site, Mac feed + download, Android privacy + download, both film end cards, release script); the old address still works.
- [2026-11-12] The designer installed the Mac app from the website as a tester would, to feel the Gatekeeper step firsthand. That led to the "how to open" guidance.
- [2026-11-12] Recruiting plan: tester-swap subs on day 1 for the count, r/macapps and r/NothingTech for real users, posts a day apart, reply to every comment. Avoid r/Android (bans self-promo) and r/apple.
- [2026-11-09] Privacy policy public (GitHub Pages first, later /privacy on Vercel), with a public contact email by design (Play requires one).

---

## Best story moments

1. **Android 17 nearly killed the core feature (2026-11-09).** The designer's own bank-style OTP never arrived. Debugging turned up a brand-new OS rule that withholds OTP texts from apps for 3 hours. The fix was to make Lync the Mac's "companion device", the same exemption smartwatches get. The designer then refused a second, oddly named setting ("people will wonder why there are 2 settings"), so the OS workaround became one step inside the Codes toggle.
2. **"We are not focusing only on notch" (2026-11-09).** The designer caught the landing hero "Your phone, in your notch." It became "Your phone, on your Mac." and parity turned into a rule. A side-by-side render of all 10 card types proved one shared view, with "the menu bar version is the notch card set free of the notch."
3. **A 1-minute rule for OTPs (2026-11-09).** "It should only stay for 1 minute max": the code card dropped from 5 min to 60 s on both Mac and phone, synced to when the clipboard is cleared and the previous clipboard restored. A privacy decision shown through UI timing.
4. **Saying no to heatmaps, twice (11-09, 11-11).** The designer wanted to watch testers interact. Instead of breaking "no data collected", Lync got an opt-in Send feedback button whose counts-only report never leaves the phone unless the tester sends it.
5. **14 ghost Bluetooth signals (2026-11-11).** "Why is it repeatedly happening?" The privacy ID rotation every 15 minutes leaked advertisers until the phone's ~16 slots were full. One persistent advertiser fixed it: 14 → 1.
6. **Pixel-perfect on a 137-LED round matrix (2026-11-08).** "Two pixels are going off" → "now it is way way off" → "work until it looks pixel perfect". The Glyph link was hand-traced on a 9×9 grid inside a circular mask, with a separate "snaps shut" vs "flies with a trail" language for connect vs send.
7. **Spacing as a system, not a patch (2026-11-09).** "Close spacing making it feel clutter": gutters 16→20, sections 24→32, rows 12→16 padding, changed at token level in both apps and mirrored into Figma components, so ~40 screens updated together.
8. **Drawn, not screenshotted (2026-11-11).** "Don't take screenshot of my app, you know the design": store screenshots and social mockups were generated from design tokens with fictional brands, avoiding real names and personal data.
9. **Shipping in a day (11-11 → 11-12).** v5→v8 in one day, a 39-issue audit (privacy leak first), every Play form, a masked review video, a Mac DMG with Sparkle on the designer's own site, and closed-test approval in 40 minutes.
10. **Designing the Gatekeeper moment (2026-11-12).** The designer installed the designer's own DMG like a stranger would, hit "Move to Trash?", and decided to warn testers before they see it. Copy: "Click Done (NOT Move to Trash)… Open Anyway… only once."
