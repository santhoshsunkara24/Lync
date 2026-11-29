package app.wallhop.ui

import androidx.core.content.edit
import androidx.core.net.toUri
import app.wallhop.core.Features
import app.wallhop.ui.design.Space
import app.wallhop.ui.design.WIcons
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.focus.FocusRequester
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.wallhop.Shortcuts
import app.wallhop.calls.CallControl
import app.wallhop.link.LinkManager
import app.wallhop.link.LinkService
import app.wallhop.link.LinkState
import app.wallhop.link.TransferPhase
import app.wallhop.notify.MirroredApps
import app.wallhop.sms.SmsStore
import app.wallhop.ui.components.ActionSheetSpec
import app.wallhop.ui.components.AlertAction
import app.wallhop.ui.components.AlertSpec
import app.wallhop.ui.components.ButtonStyle
import app.wallhop.ui.components.LocalOverlays
import app.wallhop.ui.components.ToastAction
import app.wallhop.ui.components.WButton
import app.wallhop.ui.screens.LicencesScreen
import app.wallhop.ui.screens.MacDetails
import app.wallhop.ui.screens.showEntryActions
import app.wallhop.ui.screens.tapEntry
import app.wallhop.ui.components.GlassStage
import app.wallhop.ui.components.MenuItem
import app.wallhop.ui.components.IncomingBanner
import app.wallhop.ui.components.OverlayHost
import app.wallhop.ui.components.ReceivedPopup
import app.wallhop.ui.components.Overlays
import app.wallhop.ui.components.TabItem
import app.wallhop.ui.components.PillNavBar
import app.wallhop.ui.components.TextAction
import app.wallhop.ui.components.WTextField
import app.wallhop.ui.design.Durations
import app.wallhop.ui.design.Haptic
import app.wallhop.ui.design.Easings
import app.wallhop.ui.design.Fades
import app.wallhop.ui.design.Springs
import app.wallhop.ui.design.Wallhop
import app.wallhop.ui.design.rememberHaptics
import app.wallhop.ui.screens.ActivityTab
import app.wallhop.ui.screens.AskSheet
import app.wallhop.ui.screens.BlockedSheet
import app.wallhop.ui.screens.AppsScreen
import app.wallhop.ui.screens.ConnectScreen
import app.wallhop.ui.screens.MacActions
import app.wallhop.ui.screens.MacTab
import app.wallhop.ui.screens.PairingScreen
import app.wallhop.ui.screens.SettingsActions
import app.wallhop.ui.screens.SettingsTab
import app.wallhop.ui.screens.Setup
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** App root: connect flow, or the three tabs, with sheets and alerts floating on top. */
@Composable
fun WallhopRoot(link: LinkManager, demo: Boolean = false) {
    val colors = Wallhop.colors
    val context = LocalContext.current
    val overlays = remember { Overlays() }
    val scope = rememberCoroutineScope()
    val realState by link.state.collectAsStateWithLifecycle()
    val state = if (demo) LinkState.Connected("MacBook Air", "192.168.0.4") else realState
    val macs by link.discovered.collectAsStateWithLifecycle()

    var resumes by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        resumes++
        // Opening Lync ends a pause from the notification.
        app.wallhop.link.LinkPause.clear(context)
        link.start()
        onPauseOrDispose { }
    }
    val setup = remember(resumes) { readSetup(context) }
    // Bluetooth backup switched or allowed: the link starts or stops advertising.
    LaunchedEffect(setup.bluetooth) { link.bluetoothChanged() }

    LaunchedEffect(state) {
        when (val s = state) {
            is LinkState.Connected -> Shortcuts.publish(context, s.macName)
            is LinkState.NotPaired -> Shortcuts.remove(context)
            else -> Unit
        }
    }

    var tab by rememberSaveable { mutableIntStateOf(0) }
    // A notification asked for a tab (e.g. Activity for files from the Mac).
    val requestedTab by AppNav.tab.collectAsStateWithLifecycle()
    LaunchedEffect(requestedTab) {
        requestedTab?.let { tab = it; AppNav.tab.value = null }
    }
    // Counted on the phone only, for a tester's feedback report (core/Usage).
    LaunchedEffect(tab) { app.wallhop.core.Usage.count("screen_" + listOf("Home", "Activity", "Settings").getOrElse(tab) { "other" }) }
    // Files that just arrived from the Mac while Lync is open: the popup above everything.
    var received by remember { mutableStateOf<app.wallhop.link.ReceivedBatch?>(null) }
    LaunchedEffect(link) { link.received.collect { received = it } }
    // Problems with no screen of their own (files from the Mac that didn't save).
    LaunchedEffect(link) { link.notices.collect { overlays.problem(it) { fix -> app.wallhop.core.Open.run(context, fix) } } }
    var showApps by rememberSaveable { mutableStateOf(false) }
    var showLicences by rememberSaveable { mutableStateOf(false) }
    var scanning by rememberSaveable { mutableStateOf(false) }
    val introPrefs = remember { context.getSharedPreferences("setup", Context.MODE_PRIVATE) }
    // A phone that has paired before never sees the tour again (forgetting the Mac, reinstalling over it).
    var introDone by remember { mutableStateOf(demo || introPrefs.getBoolean("intro_done", false) || link.pairedMac != null) }
    // Without a Mac the app opens on Home, which offers pairing; the scanner shows only once the
    // user asks for it (Home's button, or the tour's last page), and closing it goes back Home.
    var pairing by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        AppNav.pair.collect { wanted ->
            if (wanted) { AppNav.pair.value = false; pairing = true; scanning = true }
        }
    }
    // Paired (connected or not): the pairing flow is over, so forgetting later lands on Home.
    val inPairing = state is LinkState.NotPaired || state is LinkState.Pairing || state is LinkState.PairingFailed
    LaunchedEffect(inPairing) { if (!inPairing) pairing = false }
    // The last pairing attempt, for "Try again" when it fails.
    var retryPair by remember { mutableStateOf<(() -> Unit)?>(null) }
    // Pairing just succeeded (the Mac said yes): the pairing screen stays a moment to show it.
    // Cancelling also leaves Pairing (for Searching, if a Mac was already paired): not a success.
    var lastPairing by remember { mutableStateOf<LinkState.Pairing?>(null) }
    var pairingCancelled by remember { mutableStateOf(false) }
    // The QR code behind this pairing, for the link to form out of; and whether that moment has played.
    var scannedQr by remember { mutableStateOf<String?>(null) }
    // Where that code was on screen when it was scanned (window pixels).
    var scannedAt by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    var linkedShown by remember { mutableStateOf(false) }
    val pairedNow = lastPairing != null && !pairingCancelled && (state is LinkState.Searching || state is LinkState.Connected)
    LaunchedEffect(state) {
        when {
            state is LinkState.Pairing -> lastPairing = state
            pairedNow -> {
                // Long enough for the link to snap and its ring of light to run round once; after a
                // scan, until the link has formed out of the code and clasped (6.6 s at most).
                delay(2_200)
                if (scannedQr != null) kotlinx.coroutines.withTimeoutOrNull(4_400) {
                    androidx.compose.runtime.snapshotFlow { linkedShown }.first { shown -> shown }
                }
                lastPairing = null
                scannedQr = null
            }
            else -> {
                lastPairing = null
                pairingCancelled = false
                scannedQr = null
            }
        }
    }
    val screen = when {
        state is LinkState.NotPaired && (!introDone || pairing) -> 0
        state is LinkState.NotPaired -> 2
        state is LinkState.PairingFailed -> 0
        state is LinkState.Pairing || pairedNow -> 1
        else -> 2
    }
    // The Mac says it no longer knows this phone. The pairing is kept (and retried) until the
    // user chooses to pair again.
    LaunchedEffect(state is LinkState.Forgotten) {
        if (state is LinkState.Forgotten) {
            overlays.showAlert(AlertSpec(
                title = "Your Mac forgot this phone",
                message = "${state.macName} no longer recognises this phone. Pair again to keep codes and files going across.",
                actions = listOf(
                    AlertAction("Pair again", default = true) { link.dismissPairingProblem() },
                    AlertAction("Not now"),
                ),
            ))
        }
    }
    // Photos or files going to the Mac get their own screen over Home (Liftoff in the middle) until
    // they land, the user hides it, or they cancel. Texts and links are quick: no screen for those.
    val transferNow by link.transfer.collectAsStateWithLifecycle()
    var hiddenSend by rememberSaveable { mutableStateOf<String?>(null) }
    // A failure keeps the screen up, saying why, with Try again.
    val sendingShown = transferNow?.takeIf {
        screen == 2 && !demo && it.items.isNotEmpty() && it.text == null && it.id != hiddenSend
    }
    LaunchedEffect(sendingShown?.id, sendingShown?.phase) {
        val t = sendingShown ?: return@LaunchedEffect
        // Landed: a moment to see "On your Mac" and the link come home, then it closes itself.
        if (t.phase == app.wallhop.link.TransferPhase.Done) { delay(1_700); hiddenSend = t.id }
    }
    var lastSending by remember { mutableStateOf<app.wallhop.link.TransferState?>(null) }
    if (sendingShown != null) lastSending = sendingShown
    // One spring drives the screen sliding up, Home sinking back and the dimming, so they stay
    // together and a quick hide mid-open turns round smoothly instead of restarting.
    val reduceMotionApp = Wallhop.a11y.reduceMotion
    val sendOpenState = androidx.compose.animation.core.animateFloatAsState(
        if (sendingShown != null) 1f else 0f,
        when {
            reduceMotionApp -> tween(Durations.Quick)
            sendingShown != null -> Springs.sheetIn()
            else -> Springs.sheetOut()
        },
        visibilityThreshold = 0.001f,
        label = "sendOpen",
    )
    // One counter per tab, bumped when its button is tapped again (LocalScrollToTop).
    val scrollToTop = remember { mutableStateListOf(0, 0, 0) }
    // The setup list after pairing fills the screen: no tab bar under it.
    val setupShowing by AppNav.setupShowing.collectAsStateWithLifecycle()
    // Home under the sending screen is out of sight: it stops updating until it's uncovered.
    val homeCovered by remember { androidx.compose.runtime.derivedStateOf { sendOpenState.value > 0.999f } }
    // Files arriving from the Mac: a small banner at the top, not a takeover.
    val incomingNow by link.incomingTransfer.collectAsStateWithLifecycle()

    // One content layer for the whole app; the tab bar and overlays float above it.
    CompositionLocalProvider(LocalOverlays provides overlays) {
    GlassStage(
        modifier = Modifier.fillMaxSize(),
        background = colors.background,
        content = {
            AnimatedContent(
                targetState = screen,
                // While a sheet, alert or menu is up, TalkBack only sees that.
                modifier = Modifier
                    // Home sinks back a little while the sending screen is over it.
                    .graphicsLayer {
                        if (reduceMotionApp) return@graphicsLayer
                        val p = sendOpenState.value
                        scaleX = 1f - 0.06f * p; scaleY = 1f - 0.06f * p
                        translationY = 10.dp.toPx() * p
                    }
                    .then(if (overlays.modal || sendingShown != null) Modifier.clearAndSetSemantics { } else Modifier),
                transitionSpec = { fadeIn(tween(Durations.Fade + 20, easing = Easings.Out)) togetherWith fadeOut(tween(Durations.Fade - 20, easing = Easings.Out)) },
                label = "root",
            ) { screen ->
                when (screen) {
                    0 -> if (!introDone) {
                        // First launch only: the short tour, which can be skipped straight to pairing.
                        // Counted as seen the moment it shows, so leaving it any other way (Back,
                        // closing the app) doesn't bring it back on the next open.
                        LaunchedEffect(Unit) { introPrefs.edit { putBoolean("intro_done", true) } }
                        app.wallhop.ui.screens.IntroTour(
                            onDone = {
                                introDone = true
                                introPrefs.edit { putBoolean("intro_done", true) }
                            },
                            // "Pair my Mac" on the last page: straight to the scanner.
                            onPair = {
                                introDone = true
                                introPrefs.edit { putBoolean("intro_done", true) }
                                pairing = true; scanning = true
                            },
                        )
                    } else if (scanning) {
                        app.wallhop.ui.screens.QrScanScreen(
                            onScanned = { invite, at ->
                                scannedAt = at
                                scanning = false
                                retryPair = { scanning = true } // A QR code is used once: scan the new one.
                                scannedQr = invite.text.takeIf { it.isNotEmpty() }
                                linkedShown = false
                                link.pair(invite)
                            },
                            onClose = { scanning = false; pairing = false },
                        )
                    } else {
                        ConnectScreen(
                            macs = macs,
                            problem = state.takeIf { it is LinkState.PairingFailed },
                            overlays = overlays,
                            onPair = { host, port, name, typed ->
                                retryPair = { link.pair(host, port, name, typed = typed) }
                                link.pair(host, port, name, typed = typed)
                            },
                            onDismissProblem = { link.dismissPairingProblem(); pairing = false },
                            onScan = { scanning = true },
                            onRetry = retryPair,
                        )
                    }
                    1 -> {
                        // Held while this screen fades out, so it doesn't blank mid-transition.
                        val held = remember { arrayOfNulls<LinkState.Pairing>(1) }
                        ((state as? LinkState.Pairing) ?: lastPairing)?.let { held[0] = it }
                        held[0]?.let {
                            PairingScreen(
                                it, onCancel = { pairingCancelled = true; scannedQr = null; link.cancelPairing() }, success = state !is LinkState.Pairing,
                                qrText = scannedQr, qrFrom = scannedAt, onLinked = { linkedShown = true },
                            )
                        }
                    }
                    else -> CompositionLocalProvider(app.wallhop.ui.components.LocalScreenActive provides !homeCovered) { Tabs(
                        scrollToTop = scrollToTop,
                        link, state, setup, overlays, demo,
                        tab = tab, showApps = showApps, showLicences = showLicences,
                        onTab = { tab = it; showApps = false; showLicences = false; overlays.dismissToast() },
                        onShowApps = { showApps = it },
                        onShowLicences = { showLicences = it },
                        onPermissionChange = { resumes++ },
                    ) }
                }
            }
        },
        chrome = {
            androidx.compose.animation.AnimatedVisibility(
                visible = screen == 2 && !setupShowing,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = if (reduceMotionApp) fadeIn(tween(Durations.Quick)) else slideInVertically(Springs.snappy()) { it } + fadeIn(Fades.fadeIn()),
                exit = fadeOut(Fades.fadeOut()),
            ) {
                PillNavBar(
                    tabs = listOf(
                        TabItem("Home", WIcons.Laptop),
                        TabItem("Activity", WIcons.Activity),
                        TabItem("Settings", WIcons.Settings),
                    ),
                    selected = tab,
                    onSelect = { if (tab != it) overlays.dismissToast(); tab = it; showApps = false; showLicences = false },
                    // Tapped again: out of the page opened over it, or back to the top.
                    onReselect = { index ->
                        if (showApps || showLicences) { showApps = false; showLicences = false }
                        else scrollToTop[index]++
                    },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        .padding(bottom = Space.s)
                        .then(if (overlays.modal) Modifier.clearAndSetSemantics { } else Modifier),
                )
            }
            // Dims Home as the screen comes up. Drawn only, so it costs no layout while it fades.
            Box(Modifier.fillMaxSize().drawBehind {
                val p = sendOpenState.value
                if (p > 0.001f) drawRect(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f * p))
            })
            androidx.compose.animation.AnimatedVisibility(
                visible = sendingShown != null,
                enter = if (reduceMotionApp) fadeIn(tween(Durations.Quick)) else slideInVertically(Springs.sheetIn()) { it },
                // Stays put while it sends: it doesn't move under the finger or show Home behind it.
                // ⌄ (or Back) hides it.
                exit = if (reduceMotionApp) fadeOut(tween(Durations.Quick)) else slideOutVertically(Springs.sheetOut()) { it },
            ) {
                lastSending?.let { t ->
                    app.wallhop.ui.screens.SendingScreen(
                        t,
                        (state as? LinkState.Connected)?.macName ?: (state as? LinkState.Searching)?.macName ?: link.pairedMac?.name ?: "your Mac",
                        onHide = { hiddenSend = t.id },
                        onCancel = { link.cancelTransfer(t.id); hiddenSend = t.id },
                        // While it waits: why the Mac isn't there (Wi‑Fi off, not on this Wi‑Fi…).
                        waitingFor = (state as? LinkState.Searching)?.let { link.reachProblem(files = true) },
                        onFix = { fix ->
                            when (fix) {
                                app.wallhop.core.Fix.TryAgain -> if (t.phase == app.wallhop.link.TransferPhase.Failed) {
                                    if (!link.retryTransfer(t.id)) { hiddenSend = t.id; AppNav.pick.value = true }
                                } else scope.launch { link.retryNow() }
                                app.wallhop.core.Fix.ChooseAgain -> { hiddenSend = t.id; link.clearFinishedTransfer(); AppNav.pick.value = true }
                                app.wallhop.core.Fix.PairAgain -> { hiddenSend = t.id; link.pairAgain() }
                                app.wallhop.core.Fix.PairMac -> { hiddenSend = t.id; AppNav.pair.value = true }
                                else -> app.wallhop.core.Open.run(context, fix)
                            }
                        },
                    )
                }
            }
            IncomingBanner(if (screen == 2) incomingNow else null)
            ReceivedPopup(received, onDismiss = { received = null }, bottom = if (screen == 2) 88.dp else Space.m)
            // Above the tab bar; on the setup list, above "Turn on the rest" and "Done for now" instead.
            OverlayHost(overlays, toastBottom = if (screen == 2 && setupShowing) 144.dp else if (screen == 2) 88.dp else Space.m)
        },
    )
    }
}

@Composable
private fun Tabs(
    scrollToTop: List<Int>,
    link: LinkManager,
    state: LinkState,
    setup: Setup,
    overlays: Overlays,
    demo: Boolean,
    tab: Int,
    showApps: Boolean,
    showLicences: Boolean,
    onTab: (Int) -> Unit,
    onShowApps: (Boolean) -> Unit,
    onShowLicences: (Boolean) -> Unit,
    onPermissionChange: () -> Unit,
) {
    val context = LocalContext.current
    val activityHost = LocalActivity.current
    val colors = Wallhop.colors
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val realActivity by link.activity.collectAsStateWithLifecycle()
    // Deleted entries wait here while the Undo toast is up; then they're removed for good.
    val deleting = remember { mutableStateListOf<String>() }
    val activity = (if (demo) remember { demoActivity() } else realActivity).filterNot { it.id in deleting }
    val mirrored by remember { MirroredApps.get(context) }.enabled.collectAsStateWithLifecycle()
    val bluetoothOnly by link.bluetooth.collectAsStateWithLifecycle()
    val bleProblem by link.bluetoothProblem.collectAsStateWithLifecycle()

    // Kept across rotation, and the sheet reopens with it.
    val draft = rememberSaveable { mutableStateOf("") }
    val textSheetOpen = rememberSaveable { mutableStateOf(false) }
    val sendingText = remember { mutableStateOf(false) }

    val macName = when (state) {
        is LinkState.Connected -> state.macName
        is LinkState.Searching -> state.macName
        else -> link.pairedMac?.name ?: "Your Mac"
    }
    // The actions below are made once, so a tab doesn't recompose for nothing; they read
    // whatever changes through these.
    val currentMacName by rememberUpdatedState(macName)
    val currentColors by rememberUpdatedState(colors)
    val currentOnTab by rememberUpdatedState(onTab)
    val currentOnShowApps by rememberUpdatedState(onShowApps)
    val currentOnShowLicences by rememberUpdatedState(onShowLicences)
    val currentOnPermissionChange by rememberUpdatedState(onPermissionChange)
    val currentSetup by rememberUpdatedState(setup)

    // Permission requests. [asking] is the feature waiting for Android's answer; [askingFor] the
    // permissions asked, required ones first, then "|" and the optional ones.
    val asking = rememberSaveable { mutableStateOf<String?>(null) }
    val askingFor = rememberSaveable { mutableStateOf("") }
    // The guided setup moves on once Android has answered.
    val afterAnswer = remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    fun granted(permission: String) = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    val asked = remember { context.getSharedPreferences("permissions", Context.MODE_PRIVATE) }
    /** A permission Android won't ask for again (denied twice, or "Don't ask again"): the first such, or null. */
    fun blocked(permissions: List<String>): String? = permissions.firstOrNull { permission ->
        activityHost != null && asked.getBoolean(permission, false) && !granted(permission) &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activityHost, permission)
    }
    // Set once request() exists below: the denied toast's Allow asks again.
    var askAgain: (Features.Key, Array<String>, Array<String>) -> Unit = { _, _, _ -> }
    fun answered() {
        val key = asking.value?.let { runCatching { Features.Key.valueOf(it) }.getOrNull() }
        val (requiredText, optionalText) = askingFor.value.split('|').let { it.getOrElse(0) { "" } to it.getOrElse(1) { "" } }
        val required = requiredText.split(',').filter { it.isNotEmpty() }
        val optional = optionalText.split(',').filter { it.isNotEmpty() }
        asking.value = null
        // Only the required ones decide: Contacts, say, is a nice extra for Calls and Texts.
        val ok = required.all(::granted)
        if (!ok && key != null) {
            // Denied: the switch goes off, so the setup badge doesn't nag about it.
            Features.set(context, key, false)
            val missing = required.firstOrNull { !granted(it) }.orEmpty()
            val stuck = blocked(required.filter { asked.getBoolean(it, false) })
            if (stuck != null) showBlockedAlert(overlays, context, key, stuck)
            else overlays.toast(app.wallhop.core.Wording.deniedToast(key, missing), WIcons.Warning,
                action = ToastAction("Allow") { askAgain(key, required.toTypedArray(), optional.toTypedArray()) })
        }
        asked.edit { (required + optional).forEach { putBoolean(it, true) } }
        currentOnPermissionChange()
        afterAnswer.value.also { afterAnswer.value = null }?.invoke(ok)
    }
    val multiple = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { answered() }
    fun request(key: Features.Key, required: Array<String>, optional: Array<String> = emptyArray()) {
        Features.set(context, key, true)
        val missingRequired = required.filterNot(::granted)
        val missingOptional = optional.filterNot(::granted)
        if (missingRequired.isEmpty() && missingOptional.isEmpty()) {
            currentOnPermissionChange()
            afterAnswer.value.also { afterAnswer.value = null }?.invoke(true)
            return
        }
        asking.value = key.name
        askingFor.value = required.joinToString(",") + "|" + optional.joinToString(",")
        // Optional ones Android won't ask about again are left out, so they can't block the rest.
        val ask = missingRequired + missingOptional.filter { blocked(listOf(it)) == null }
        runCatching { multiple.launch(ask.toTypedArray()) }.onFailure { answered() }
    }
    askAgain = { key, required, optional -> request(key, required, optional) }
    // Lync's App info page, where Battery › Unrestricted lets it run in the background. Not
    // Android's "ignore battery optimisations?" dialog: Play allows that only for apps that give
    // a device internet access. Back from it, the switch shows whether it was allowed.
    val battery = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        currentOnPermissionChange()
        // Not allowed: say what that means, with the way to change it.
        // Android 15+: turning on "Allow background usage" only gives Optimized, which isn't enough.
        // Say exactly that, rather than looking like the choice was ignored.
        val optimisedOnly = !isBackgroundAllowed(context) &&
            context.getSystemService(android.app.ActivityManager::class.java)?.isBackgroundRestricted == false
        if (optimisedOnly) overlays.toast("One more step", WIcons.Warning,
            detail = "Tap the words “Allow background usage” and pick Unrestricted.",
            action = ToastAction(app.wallhop.core.Fix.BatterySettings.label) { openAppBatterySettings(context) })
        else if (!isBackgroundAllowed(context)) overlays.toast(app.wallhop.core.Problems.BACKGROUND_DECLINED, WIcons.Warning,
            action = ToastAction(app.wallhop.core.Fix.BatterySettings.label) { openAppBatterySettings(context) })
        afterAnswer.value.also { afterAnswer.value = null }?.invoke(isBackgroundAllowed(context))
    }
    fun askBackground() {
        Features.set(context, Features.Key.Background, true)
        LinkService.start(context)
        if (isBackgroundAllowed(context)) {
            currentOnPermissionChange()
            afterAnswer.value.also { afterAnswer.value = null }?.invoke(true)
            return
        }
        overlays.showAlert(AlertSpec(
            title = "Let Lync run in the background",
            message = backgroundSteps() + " Lync then stays connected to your Mac with the app closed.",
            actions = listOf(
                AlertAction("Open settings", default = true) {
                    runCatching {
                        battery.launch(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()))
                    }.onFailure { openAppBatterySettings(context) }
                },
                AlertAction("Not now") {
                    afterAnswer.value.also { afterAnswer.value = null }?.invoke(false)
                },
            ),
            onBack = {
                afterAnswer.value.also { afterAnswer.value = null }?.invoke(false)
            },
        ))
    }
    // The last picker used, so a failed transfer with nothing to resend can reopen it.
    var lastPicker by remember { mutableIntStateOf(0) }
    val pickPhotos = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(50)) { uris ->
        Pickers.open = false
        if (uris.isNotEmpty()) LinkService.sendFiles(context, uris)
    }
    val pickFiles = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        Pickers.open = false
        if (uris.isNotEmpty()) LinkService.sendFiles(context, uris)
    }
    fun launchPicker(which: Int) {
        lastPicker = which
        Pickers.open = true
        runCatching {
            if (which == 0) pickPhotos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
            else pickFiles.launch(arrayOf("*/*"))
        }.onFailure { Pickers.open = false }
    }
    // A notification or the sending screen asked for the picker (files to choose again).
    val pickRequested by AppNav.pick.collectAsStateWithLifecycle()
    LaunchedEffect(pickRequested) {
        if (pickRequested) {
            AppNav.pick.value = false
            launchPicker(lastPicker)
        }
    }

    /** Does what a problem's button says; [tryAgain] is what Try again means where it came from. */
    fun runFix(fix: app.wallhop.core.Fix, tryAgain: () -> Unit = {}) {
        when (fix) {
            app.wallhop.core.Fix.TryAgain -> tryAgain()
            app.wallhop.core.Fix.PairAgain -> link.pairAgain()
            app.wallhop.core.Fix.PairMac -> AppNav.pair.value = true
            app.wallhop.core.Fix.ChooseAgain -> { link.clearFinishedTransfer(); launchPicker(lastPicker) }
            else -> app.wallhop.core.Open.run(context, fix)
        }
    }

    /** A text, link or clipboard send ended: [problem] null when it arrived. */
    fun report(problem: app.wallhop.core.Problem?, what: String, again: () -> Unit) {
        if (problem == null) {
            haptics.perform(Haptic.Success)
            overlays.toast(if (what == "Link") "Opened on your Mac" else app.wallhop.core.Wording.READY, WIcons.CheckCircle, currentColors.green)
        } else {
            overlays.problem(problem) { runFix(it, again) }
        }
    }

    /** "Try again" on a connection problem: tries now, then says connected or exactly why not. */
    // One try at a time: tapping Try again again while it's trying does nothing more.
    var retrying by remember { mutableStateOf(false) }
    fun retryConnect() {
        if (retrying) return
        retrying = true
        overlays.toast("Trying to reach ${currentMacName}…")
        scope.launch {
            val outcome = try { link.retryNow() } finally { retrying = false }
            if (outcome !is LinkState.Connected && link.bluetooth.value) {
                // Wi‑Fi didn't come back, but the Bluetooth backup is up: text still goes.
                overlays.toast("Connected over Bluetooth", WIcons.CheckCircle, currentColors.green)
            } else if (outcome is LinkState.Connected) {
                // No buzz here: the link's own click plays as it catches.
                overlays.toast("Connected to ${outcome.macName}", WIcons.CheckCircle, currentColors.green)
            } else {
                val problem = link.reachProblem() ?: app.wallhop.core.Problems.away(app.wallhop.core.Away.MacNotAnswering)
                overlays.problem(problem) { runFix(it) { retryConnect() } }
            }
        }
    }

    fun confirmForget() {
        val name = currentMacName
        overlays.showActionSheet(ActionSheetSpec(
            message = "Codes and files stop going to $name until you pair again.",
            actions = listOf(AlertAction("Forget $name", destructive = true) { link.forgetMac() }),
        ))
    }

    fun showMacDetails() {
        overlays.showSheet(title = currentMacName) {
            val liveState by link.state.collectAsStateWithLifecycle()
            val info by link.macInfo.collectAsStateWithLifecycle()
            val latency by link.latencyMs.collectAsStateWithLifecycle()
            val since by link.connectedSince.collectAsStateWithLifecycle()
            val bluetooth by link.bluetooth.collectAsStateWithLifecycle()
            MacDetails(if (demo) state else liveState, info, latency, since, bluetooth = bluetooth && !demo, onForget = {
                overlays.dismissSheet(cancelled = false)
                confirmForget()
            })
        }
    }

    /** Hides entries at once, with Undo; they're removed for good when the toast has gone. */
    // Deletes in quick succession share one message ("3 deleted") and one Undo that brings them
    // all back, instead of a new toast replacing the last each time.
    val undoBatch = remember { arrayOfNulls<Pair<ToastAction, List<String>>>(1) }
    val commitJob = remember { arrayOfNulls<kotlinx.coroutines.Job>(1) }
    fun deleteEntries(ids: List<String>, message: String) {
        if (ids.isEmpty()) return
        val joining = undoBatch[0]?.takeIf { overlays.toast?.action === it.first }
        val all = (joining?.second ?: emptyList()) + ids
        deleting += ids
        val undo = ToastAction("Undo") { deleting -= all.toSet(); undoBatch[0] = null }
        undoBatch[0] = undo to all
        overlays.toast(if (joining != null) "${all.size} deleted" else message, action = undo)
        commitJob[0]?.cancel()
        commitJob[0] = scope.launch {
            // A little longer than the toast (which lasts as long as accessibility settings ask), so Undo is always in time.
            delay(app.wallhop.ui.components.toastDuration(context, hasAction = true) + 500)
            // Still up because a finger is holding it: Undo stays possible until it goes.
            while (overlays.toast?.action === undo) delay(250)
            val gone = all.filter { it in deleting }
            link.removeActivity(gone)
            deleting -= gone.toSet()
            if (undoBatch[0]?.first === undo) undoBatch[0] = null
        }
    }
    fun deleteEntry(id: String) = deleteEntries(listOf(id), "Deleted")

    fun clearOlderThanAWeek() {
        val old = app.wallhop.core.Wording.olderThan(activity, System.currentTimeMillis(), 7) { it.time }
        if (old.isEmpty()) {
            overlays.toast("Nothing older than a week")
            return
        }
        overlays.showAlert(AlertSpec(
            title = "Clear older than a week?",
            message = "${old.size} ${if (old.size == 1) "entry" else "entries"} from before last week will be removed from Activity.",
            actions = listOf(
                AlertAction("Clear", destructive = true, default = true) { deleteEntries(old.map { it.id }, "Cleared ${old.size}") },
                AlertAction("Cancel"),
            ),
        ))
    }

    fun entryActions(entry: app.wallhop.link.ActivityEntry, anchor: androidx.compose.ui.geometry.Rect? = null) =
        showEntryActions(overlays, context, entry, haptics, { deleteEntry(it) }, anchor) { sent ->
        LinkService.sendFiles(context, sent.uris.map(android.net.Uri::parse))
    }
    fun entryTap(entry: app.wallhop.link.ActivityEntry) = tapEntry(overlays, context, entry, haptics) { entryActions(it) }

    fun showTextSheet() {
        textSheetOpen.value = true
        overlays.showSheet(
            title = "Send text",
            leading = { TextAction("Cancel", onClick = { overlays.dismissSheet() }) },
            trailing = {
                TextAction(
                    if (sendingText.value) "Sending…" else "Send",
                    bold = true,
                    enabled = draft.value.isNotBlank() && !sendingText.value,
                    onClick = {
                        val text = draft.value
                        sendingText.value = true
                        scope.launch {
                            val problem = link.sendText(text)
                            sendingText.value = false
                            // Only a sent text is cleared; after a failure it's still there to try again.
                            if (problem == null) {
                                draft.value = ""
                                if (textSheetOpen.value) {
                                    textSheetOpen.value = false
                                    overlays.dismissSheet(cancelled = false)
                                }
                            }
                            report(problem, "Text") { if (!textSheetOpen.value) showTextSheet() }
                        }
                    },
                )
            },
            onDismiss = { textSheetOpen.value = false },
        ) {
            val focus = remember { FocusRequester() }
            LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
            WTextField(
                draft.value, { draft.value = it }, "It's ready to paste on your Mac",
                singleLine = false, minLines = 5, label = "Text for your Mac", focusRequester = focus,
            )
        }
    }
    // Rotated with the sheet open: open it again, draft and all.
    LaunchedEffect(Unit) { if (textSheetOpen.value) showTextSheet() }

    // Before Android's own prompt: what it looks like, what Lync sees and never sees (Play's prominent disclosure).
    fun disclose(key: Features.Key, extra: (@Composable () -> Unit)? = null, keepIfOn: Boolean = false, onContinue: () -> Unit) {
        val ask = app.wallhop.ui.screens.askFor(key) ?: return onContinue()
        overlays.showSheet(
            onDismiss = {
                // Closing the explanation of something that's already on and allowed changes nothing.
                if (!keepIfOn) Features.set(context, key, false)
                currentOnPermissionChange()
                // The guided setup moves on to its next step.
                afterAnswer.value?.let { next -> afterAnswer.value = null; next(false) }
            },
        ) {
            AskSheet(
                ask,
                onContinue = {
                    overlays.dismissSheet(cancelled = false)
                    onContinue()
                },
                onLater = { overlays.dismissSheet() },
                extra = extra,
            )
        }
    }

    /**
     * A feature that needs permissions: Android won't ask again → straight to "Allow X in
     * Settings" (no disclosure first, it would lead nowhere); otherwise the disclosure, then Android.
     */
    fun ask(key: Features.Key, required: Array<String>, optional: Array<String> = emptyArray()) {
        val stuck = blocked(required.toList())
        if (stuck != null) {
            Features.set(context, key, false)
            currentOnPermissionChange()
            showBlockedAlert(overlays, context, key, stuck)
            return
        }
        disclose(key, keepIfOn = Features.on(context, key) && required.all(::granted)) { request(key, required, optional) }
    }

    // Notification access is a trip to Android's settings. When the user comes back without it on a
    // sideloaded Android 13+ install, Android's "restricted setting" block is the likely reason.
    val accessPending = rememberSaveable { mutableStateOf(false) }
    // The guided setup sent the user to one of Android's settings pages: it goes on when they're back.
    val guideResume = rememberSaveable { mutableStateOf(false) }
    fun openAccessList() {
        Features.set(context, Features.Key.AppNotifications, true)
        accessPending.value = true
        openNotificationAccess(context, overlays, currentColors.red)
    }
    LifecycleResumeEffect(Unit) {
        val granted = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
        val wasPending = accessPending.value
        fun moveOn() { afterAnswer.value?.let { next -> afterAnswer.value = null; next(granted) } }
        if (accessPending.value && !granted && app.wallhop.core.KeepAlive.restrictedSettingsLikely(context)) {
            overlays.showAlert(AlertSpec(
                title = "Allow restricted settings",
                message = "Android blocks this for apps installed from a file. Open App info, tap ⋮ (top right) › Allow restricted settings, then come back and allow Lync in Notification access.",
                actions = listOf(
                    AlertAction("Open App info", default = true) { app.wallhop.core.KeepAlive.openAppInfo(context) },
                    AlertAction("Not now") { moveOn() },
                ),
            ))
        } else if (wasPending) {
            moveOn()
        }
        accessPending.value = false
        // Back from a settings page the guided setup sent the user to (full-screen ringing).
        if (guideResume.value) { guideResume.value = false; moveOn() }
        onPauseOrDispose { }
    }

    fun requestNotificationAccess() =
        disclose(Features.Key.AppNotifications, extra = { NotificationAccessSteps(context) }) { openAccessList() }

    // The features that need Android's OK, each behind its ask sheet.
    // Android 17 holds code texts in the WebOTP format back for three hours unless Lync is the
    // Mac's companion app (core/Companion.kt). Turning on Codes links it right after the SMS
    // permission: one step, no setting of its own. [done] runs however it ends.
    val companionDone = remember { arrayOfNulls<() -> Unit>(1) }
    val companionDialog = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        currentOnPermissionChange()
        companionDone[0].also { companionDone[0] = null }?.invoke()
    }
    fun linkCompanion(done: () -> Unit = {}) {
        val activity = activityHost ?: return done()
        companionDone[0] = done
        // The Mac shows itself over Bluetooth for a minute; Android then finds it in its dialog.
        link.askMacToShowItself()
        scope.launch {
            kotlinx.coroutines.delay(1_200)
            app.wallhop.core.Companion.request(activity, onPending = { sender ->
                runCatching { companionDialog.launch(androidx.activity.result.IntentSenderRequest.Builder(sender).build()) }
                    .onFailure { companionDone[0].also { companionDone[0] = null }?.invoke() }
            }) { ok, error ->
                if (!ok) {
                    if (error != null) overlays.toast("Couldn't find your Mac", WIcons.Warning,
                        detail = "Keep Lync open on your Mac with Bluetooth on, then try again.")
                    companionDone[0].also { companionDone[0] = null }?.invoke()
                }
            }
        }
    }
    val companionWanted = { app.wallhop.core.Companion.needed && !app.wallhop.core.Companion.linked(context) }

    fun allowCodes() {
        // Allowed: link the Mac as well (Android 17), then whatever was waiting carries on.
        if (companionWanted()) {
            val then = afterAnswer.value
            afterAnswer.value = { ok -> if (ok && companionWanted()) linkCompanion { then?.invoke(true) } else then?.invoke(ok) }
        }
        ask(Features.Key.Codes, arrayOf(Manifest.permission.RECEIVE_SMS))
    }
    fun allowCalls() = ask(Features.Key.Calls, CallControl.required, CallControl.optional)
    fun allowTexts() = ask(Features.Key.Texts, SmsStore.required, SmsStore.optional)

    // Home's one suggestion: the first feature not yet allowed that hasn't been suggested before,
    // and never a new one the same day as the last.
    val suggestPrefs = remember { context.getSharedPreferences("suggest", Context.MODE_PRIVATE) }
    var suggestTick by remember { mutableIntStateOf(0) }
    fun suggested(key: Features.Key) {
        suggestPrefs.edit { putBoolean(key.pref, true); putLong("last", System.currentTimeMillis()) }
        suggestTick++
    }

    // The setup after pairing a new Mac: a list of everything Lync can do (SetupListScreen), each
    // with its own Turn on, or "Turn on the rest" to go through them one at a time, each behind its
    // own explanation. "Not now" on any step moves on; anything Android won't ask about again is
    // skipped (its Turn on explains where the switch is).
    val guideOrder = remember {
        listOf("Codes", "Notifications", "Calls", "Texts", "AppNotifications", "Bluetooth", "Background", "FullScreen")
    }
    val guideStep = rememberSaveable { mutableIntStateOf(-1) }
    val hasLe = remember { context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE) }
    fun setupOn(step: String): Boolean = when (step) {
        "Codes" -> granted(Manifest.permission.RECEIVE_SMS)
        "Notifications" -> Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || granted(Manifest.permission.POST_NOTIFICATIONS)
        "Calls" -> CallControl.required.all(::granted)
        "Texts" -> SmsStore.required.all(::granted)
        "AppNotifications" -> NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
        "Bluetooth" -> !hasLe || app.wallhop.link.BleLink.permitted(context)
        "Background" -> isBackgroundAllowed(context)
        "FullScreen" -> Build.VERSION.SDK_INT < 34 ||
            context.getSystemService(android.app.NotificationManager::class.java).canUseFullScreenIntent()
        else -> true
    }
    fun setupKey(step: String): Features.Key? = when (step) {
        "Codes" -> Features.Key.Codes
        "Notifications" -> Features.Key.Notifications
        "Calls" -> Features.Key.Calls
        "Texts" -> Features.Key.Texts
        "AppNotifications" -> Features.Key.AppNotifications
        "Bluetooth" -> Features.Key.Bluetooth
        "Background" -> Features.Key.Background
        else -> null
    }
    /** On in the list: Android allows it and Lync's own switch for it is on. */
    fun setupChecked(step: String): Boolean = setupOn(step) && (setupKey(step)?.let { Features.on(context, it) } ?: true)
    fun guideNeeds(step: String): Boolean = !setupOn(step) && when (step) {
        "Codes" -> blocked(listOf(Manifest.permission.RECEIVE_SMS)) == null
        "Notifications" -> blocked(listOf(Manifest.permission.POST_NOTIFICATIONS)) == null
        "Calls" -> blocked(CallControl.required.toList()) == null
        "Texts" -> blocked(SmsStore.required.toList()) == null
        "Bluetooth" -> blocked(app.wallhop.link.BleLink.required.toList()) == null
        else -> true
    }
    /** One step: its explanation, then Android. [then] runs once it's answered, either way. */
    fun runStep(step: String, then: () -> Unit) {
        afterAnswer.value = { _ -> currentOnPermissionChange(); then() }
        fun skip() { afterAnswer.value.also { afterAnswer.value = null }?.invoke(false) }
        when (step) {
            "Codes" -> { suggested(Features.Key.Codes); allowCodes() }
            "Notifications" -> request(Features.Key.Notifications, arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            "Calls" -> { suggested(Features.Key.Calls); allowCalls() }
            "Texts" -> { suggested(Features.Key.Texts); allowTexts() }
            "AppNotifications" -> { suggested(Features.Key.AppNotifications); requestNotificationAccess() }
            "Bluetooth" -> ask(Features.Key.Bluetooth, app.wallhop.link.BleLink.required)
            "Background" -> askBackground()
            "FullScreen" -> overlays.showAlert(AlertSpec(
                title = "Find my phone",
                message = "When you ring this phone from your Mac to find it, Lync rings like an alarm and fills the screen, even when it's locked. On the next screen, turn on Lync.",
                actions = listOf(
                    AlertAction("Open settings", default = true) {
                        guideResume.value = true
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, "package:${context.packageName}".toUri()))
                        }.onFailure { guideResume.value = false; skip() }
                    },
                    AlertAction("Not now") { skip() },
                ),
                onBack = { skip() },
            ))
            else -> skip()
        }
        // Android won't ask again (or nothing to ask): an alert explains, or it's already on.
        // Nothing will answer, so don't wait for it.
        if (step in listOf("Codes", "Calls", "Texts", "Bluetooth") && !guideNeeds(step) && afterAnswer.value != null && !setupOn(step)) {
            afterAnswer.value = null
            then()
        }
    }
    /** "Turn on the rest": every step not yet on, one after another. */
    fun guideNext() {
        var step = guideStep.intValue + 1
        while (step < guideOrder.size && !guideNeeds(guideOrder[step])) step++
        if (step >= guideOrder.size) {
            guideStep.intValue = -1
            currentOnPermissionChange()
            return
        }
        guideStep.intValue = step
        runStep(guideOrder[step]) { guideNext() }
    }
    fun startGuide() {
        guideStep.intValue = -1
        guideNext()
    }

    val setupPrefs = remember { context.getSharedPreferences("setup", Context.MODE_PRIVATE) }
    // Pairing a Mac for the first time (on this install, or a different Mac): codes first, full
    // screen, then the list of everything else. Reconnecting, or pairing the same Mac again,
    // never shows it again. Counted as shown the moment it starts, so leaving halfway doesn't
    // bring it back on the next open.
    val showAllow = rememberSaveable { mutableStateOf(false) }
    val showSetupList = rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(link.pairedMac?.id) {
        val macId = link.pairedMac?.id ?: return@LaunchedEffect
        if (demo) return@LaunchedEffect
        val last = setupPrefs.getString("setup_mac", null)
        // Set up before this version: remember the Mac, show nothing.
        if (last == null && setupPrefs.getBoolean("guided_done", false)) {
            setupPrefs.edit { putString("setup_mac", macId) }
            return@LaunchedEffect
        }
        if (last == macId) return@LaunchedEffect
        setupPrefs.edit { putString("setup_mac", macId); putBoolean("guided_done", true) }
        showSetupList.value = true
    }
    LaunchedEffect(showSetupList.value) { AppNav.setupShowing.value = showSetupList.value }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { AppNav.setupShowing.value = false } }
    fun closeAllow() {
        showAllow.value = false
        setupPrefs.edit { putBoolean("guided_done", true) }
        // Codes were just asked about: Home doesn't suggest them, or anything else today.
        suggested(Features.Key.Codes)
        currentOnTab(0)
        // Then the list of everything else Lync can do.
        showSetupList.value = true
    }

    val macActions = remember {
        MacActions(
            sendPhotos = { launchPicker(0) },
            sendFiles = { launchPicker(1) },
            sendText = { showTextSheet() },
            sendClipboard = {
                fun send() {
                    val (text, problem) = app.wallhop.extras.readClipboard(context)
                    if (text == null) {
                        overlays.problem(problem ?: app.wallhop.core.Problems.CLIPBOARD_EMPTY)
                    } else {
                        scope.launch {
                            val isLink = app.wallhop.extras.isSingleUrl(text)
                            report(if (isLink) link.openOnMac(text.trim()) else link.sendText(text), if (isLink) "Link" else "Clipboard") { send() }
                        }
                    }
                }
                send()
            },
            cancelTransfer = {
                link.cancelTransfer()
                overlays.toast("Cancelled")
            },
            dismissTransfer = { link.clearFinishedTransfer() },
            retryTransfer = { transfer ->
                LinkService.start(context)
                // Files that couldn't be opened, or nothing left to resend: pick them again.
                if (transfer.problem?.fix == app.wallhop.core.Fix.ChooseAgain || !link.retryTransfer(transfer.id)) {
                    link.clearFinishedTransfer()
                    launchPicker(lastPicker)
                }
            },
            openActivity = { currentOnTab(1) },
            macDetails = { showMacDetails() },
            entryActions = { entry, anchor -> entryActions(entry, anchor) },
            deleteEntry = { entry -> deleteEntry(entry.id) },
            entryTap = { entry -> entryTap(entry) },
            more = { anchor ->
                overlays.showMenu(anchor, listOf(
                    MenuItem("Mac details", WIcons.Laptop) { showMacDetails() },
                    MenuItem("Forget this Mac", WIcons.LinkBreak, destructive = true) { confirmForget() },
                ))
            },
            setUpSuggestion = { key ->
                suggested(key)
                when (key) {
                    Features.Key.Codes -> allowCodes()
                    Features.Key.Calls -> allowCalls()
                    Features.Key.Texts -> allowTexts()
                    Features.Key.AppNotifications -> requestNotificationAccess()
                    Features.Key.Bluetooth ->
                        if (app.wallhop.link.BleLink.required.all(::granted)) {
                            // Already allowed: just the switch, no explanation to read again.
                            Features.set(context, key, true)
                            link.bluetoothChanged()
                            currentOnPermissionChange()
                            overlays.toast("Bluetooth backup is on.", WIcons.Bluetooth, colors.green)
                        } else ask(key, app.wallhop.link.BleLink.required)
                    else -> Unit
                }
            },
            dismissSuggestion = { key -> suggested(key) },
            stopRinging = { app.wallhop.extras.PhoneFinder.stop(context) },
            pairAgain = { link.pairAgain() },
            pairMac = { AppNav.pair.value = true },
            pairWith = { mac -> link.pair(mac.host, mac.port, mac.name, typed = false) },
            retryConnect = { retryConnect() },
            runFix = { fix -> runFix(fix) { retryConnect() } },
            showProblem = { problem -> overlays.problem(problem) { runFix(it) { retryConnect() } } },
        )
    }

    // The Mac asked for a feature that's off: Home, then that feature's ask sheet.
    val askRequested by AppNav.ask.collectAsStateWithLifecycle()
    LaunchedEffect(askRequested) {
        val key = Features.Key.entries.firstOrNull { it.pref == askRequested } ?: return@LaunchedEffect
        AppNav.ask.value = null
        currentOnTab(0)
        if (key in currentSetup.granted) {
            Features.set(context, key, true)
            currentOnPermissionChange()
            overlays.toast("${app.wallhop.ui.screens.askFor(key)?.title ?: "That"} is on.", WIcons.CheckCircle, colors.green)
        } else when (key) {
            Features.Key.Codes -> allowCodes()
            Features.Key.Calls -> allowCalls()
            Features.Key.Texts -> allowTexts()
            Features.Key.AppNotifications -> requestNotificationAccess()
            else -> Unit
        }
    }

    val settingsActions = remember {
        SettingsActions(
            linkCompanion = { done -> linkCompanion(done) },
            allowSms = { allowCodes() },
            allowCalls = { allowCalls() },
            allowTexts = { allowTexts() },
            allowNotifications = {
                val permitted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || granted(Manifest.permission.POST_NOTIFICATIONS)
                if (permitted && app.wallhop.link.Notifications.blocked(context, app.wallhop.link.Notifications.CHANNEL_FROM_MAC)) {
                    // Allowed, but switched off in Android's settings (for Lync or its channels): go there.
                    Features.set(context, Features.Key.Notifications, true)
                    currentOnPermissionChange()
                    app.wallhop.core.Open.run(context, app.wallhop.core.Fix.NotificationSettings)
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val stuck = blocked(listOf(Manifest.permission.POST_NOTIFICATIONS))
                    if (stuck != null) {
                        Features.set(context, Features.Key.Notifications, false)
                        currentOnPermissionChange()
                        showBlockedAlert(overlays, context, Features.Key.Notifications, stuck)
                    } else {
                        request(Features.Key.Notifications, arrayOf(Manifest.permission.POST_NOTIFICATIONS))
                    }
                }
            },
            allowBackground = { askBackground() },
            runFix = { fix -> runFix(fix) },
            allowBluetooth = {
                ask(Features.Key.Bluetooth, app.wallhop.link.BleLink.required)
            },
            setFeature = { key, on ->
                Features.set(context, key, on)
                if (key == Features.Key.Background && on) LinkService.start(context)
                currentOnPermissionChange()
            },
            forgetMac = { confirmForget() },
            sendTestCode = { link.sendOtp((100000..999999).random().toString(), "Lync test", "debug") },
            macDetails = { showMacDetails() },
            openLicences = { currentOnShowLicences(true) },
            openPrivacy = { app.wallhop.core.Open.link(context, PRIVACY_URL) },
            addTile = { addClipboardTile(context, overlays) },
        )
    }

    TransferEffects(link)

    val suggestion = remember(setup.granted, suggestTick, demo) {
        val today = System.currentTimeMillis() - suggestPrefs.getLong("last", 0L) < 20 * 60 * 60 * 1000L
        if (demo || today) null
        else app.wallhop.ui.screens.SuggestionOrder
            .firstOrNull { it !in setup.granted && !suggestPrefs.getBoolean(it.pref, false) }
            ?.let { app.wallhop.ui.screens.suggestionFor(it) }
    }

    // Back on Activity or Settings goes to Home first, then leaves the app.
    BackHandler(enabled = tab != 0 && !showApps && !showLicences) { onTab(0) }

    // All three tabs stay alive: switching is instant and each keeps its scroll position, like iOS.
    // Hidden tabs aren't drawn and their animations pause.
    val visited = remember { mutableStateListOf(tab) }
    // Pages opened from a tab (Phone notifications on Mac, licences) come and go like a tab switch:
    // a crossfade with a 24 dp drift, not a full-screen slide.
    val reduceMotion = Wallhop.a11y.reduceMotion
    val drift = with(androidx.compose.ui.platform.LocalDensity.current) { 24.dp.roundToPx() }
    LaunchedEffect(tab) { if (tab !in visited) visited.add(tab) }
    Box(Modifier.fillMaxSize()) {
        for (index in 0..2) {
            if (index !in visited) continue
            key(index) {
                TabSlot(index, tab, visible = index == tab, covered = showApps || showLicences) {
                    CompositionLocalProvider(app.wallhop.ui.design.LocalScrollToTop provides scrollToTop[index]) {
                    when (index) {
                        0 -> HomeSlot(link, state, macName, suggestion, macActions, activity, demo)
                        1 -> ActivityTab(
                            activity, overlays,
                            onTap = { entryTap(it) },
                            onActions = { entry, anchor -> entryActions(entry, anchor) },
                            onDelete = { deleteEntry(it.id) },
                            onClearOld = { clearOlderThanAWeek() },
                            onClearAll = { entries, message -> deleteEntries(entries.map { it.id }, message) },
                        )
                        else -> SettingsTab(
                            // Advertising that failed to start shows under the switch too.
                            setup.copy(bluetoothProblem = setup.bluetoothProblem ?: bleProblem.takeIf { setup.bluetooth }),
                            link.pairedMac?.name,
                            macStatus = when (state) {
                                is LinkState.Connected -> "Connected"
                                // Why not, once known: "Wi‑Fi is off", "Lync isn't open on your Mac"…
                                is LinkState.Searching -> if (bluetoothOnly) "Connected over Bluetooth"
                                    else state.reason?.let { app.wallhop.core.Problems.away(it).title } ?: "Not connected"
                                is LinkState.Forgotten -> "Your Mac no longer recognises this phone"
                                else -> null
                            },
                            mirroredCount = mirrored.size,
                            actions = settingsActions,
                            openApps = { currentOnShowApps(true) },
                        )
                    }
                    }
                }
            }
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = showApps,
            modifier = Modifier.zIndex(2f),
            enter = subPageEnter(reduceMotion, drift),
            exit = subPageExit(reduceMotion, drift),
        ) {
            AppsScreen(
                // Android's access, whatever Lync's own switch says: no trip to Settings when it's already on.
                hasNotificationAccess = Features.Key.AppNotifications in currentSetup.granted,
                switchedOn = currentSetup.notificationAccess,
                onOpenAccess = { requestNotificationAccess() },
                onSwitchOn = { settingsActions.setFeature(Features.Key.AppNotifications, true) },
                onBack = { onShowApps(false) },
            )
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = showLicences,
            modifier = Modifier.zIndex(2f),
            enter = subPageEnter(reduceMotion, drift),
            exit = subPageExit(reduceMotion, drift),
        ) {
            LicencesScreen(overlays, onBack = { onShowLicences(false) })
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = showSetupList.value,
            // Under the app picker (2f), which "Choose apps" opens over it.
            modifier = Modifier.zIndex(1.5f),
            enter = fadeIn(tween(Durations.Fade)),
            exit = fadeOut(tween(Durations.Quick)),
        ) {
            BackHandler { showSetupList.value = false }
            // Re-read whenever a permission changes (setup is re-read on every answer and resume).
            val items = remember(setup) {
                buildList {
                    add(app.wallhop.ui.screens.SetupItem("Codes", "Codes", "Login codes from texts, ready to paste on your Mac", WIcons.Code, setupChecked("Codes")))
                    add(app.wallhop.ui.screens.SetupItem("Calls", "Calls", "See who's calling, answer or decline", WIcons.Call, setupChecked("Calls")))
                    add(app.wallhop.ui.screens.SetupItem("Texts", "Texts", "Read and reply from your Mac", WIcons.Chats, setupChecked("Texts")))
                    add(app.wallhop.ui.screens.SetupItem("AppNotifications", "App notifications", "Only from the apps you pick", WIcons.BellRinging, setupChecked("AppNotifications"),
                        extra = "Choose apps".takeIf { setupChecked("AppNotifications") }))
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                        add(app.wallhop.ui.screens.SetupItem("Notifications", "Alerts on this phone", "When files arrive, or your Mac rings you", WIcons.Bell, setupChecked("Notifications")))
                    if (hasLe) add(app.wallhop.ui.screens.SetupItem("Bluetooth", "Bluetooth backup", "Codes and calls still arrive off Wi‑Fi", WIcons.Bluetooth, setupChecked("Bluetooth")))
                    add(app.wallhop.ui.screens.SetupItem("Background", "Stay connected", "Lync keeps working with the app closed", WIcons.BatteryCharging, setupChecked("Background")))
                    if (Build.VERSION.SDK_INT >= 34)
                        add(app.wallhop.ui.screens.SetupItem("FullScreen", "Find my phone", "Ring it from your Mac. It rings like an alarm, even when locked", WIcons.BellRinging, setupChecked("FullScreen")))
                }
            }
            app.wallhop.ui.screens.SetupListScreen(
                items,
                onToggle = { id, on ->
                    guideStep.intValue = -1
                    val key = setupKey(id)
                    if (on) {
                        key?.let { Features.set(context, it, true) }
                        if (key == Features.Key.Background) LinkService.start(context)
                        if (setupOn(id)) currentOnPermissionChange() else runStep(id) {}
                    } else if (key != null) {
                        // Off is Lync's own switch: nothing goes to the Mac. Android's permission stays.
                        Features.set(context, key, false)
                        currentOnPermissionChange()
                    } else if (id == "FullScreen") {
                        guideResume.value = true
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, "package:${context.packageName}".toUri()))
                        }.onFailure { guideResume.value = false }
                    }
                },
                onExtra = { id -> if (id == "AppNotifications") currentOnShowApps(true) },
                onTurnOnRest = { app.wallhop.core.Usage.count("setup_turn_on_the_rest"); startGuide() },
                onDone = { app.wallhop.core.Usage.count("setup_done_for_now"); showSetupList.value = false },
            )
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = showAllow.value,
            modifier = Modifier.zIndex(3f),
            enter = fadeIn(tween(Durations.Fade)),
            exit = fadeOut(tween(Durations.Quick)),
        ) {
            BackHandler { closeAllow() }
            app.wallhop.ui.screens.AllowCodesScreen(
                onAllow = {
                    afterAnswer.value = { _ -> closeAllow() }
                    request(Features.Key.Codes, arrayOf(Manifest.permission.RECEIVE_SMS))
                },
                onLater = {
                    Features.set(context, Features.Key.Codes, false)
                    currentOnPermissionChange()
                    closeAllow()
                },
            )
        }
    }
}

/** The order that works, including Android 13's restricted-setting detour for sideloaded installs. */
@Composable
private fun NotificationAccessSteps(context: Context) {
    val restricted = remember { app.wallhop.core.KeepAlive.restrictedSettingsLikely(context) }
    app.wallhop.ui.screens.SetupHelp(buildList {
        add("Open the Notification access list.")
        add("Tap Lync and allow it.")
        if (restricted) {
            add("If Android says it's a restricted setting: open App info › ⋮ › Allow restricted settings.")
            add("Come back to the list and allow Lync.")
        }
    })
    if (restricted) {
        Spacer(Modifier.height(Space.s))
        WButton("Open App info", { app.wallhop.core.KeepAlive.openAppInfo(context) },
            style = ButtonStyle.Glass, modifier = Modifier.fillMaxWidth())
    }
}

/** Adds the "Clipboard to Mac" Quick Settings tile: Android 13 asks in one tap; before that, how to. */
private fun addClipboardTile(context: Context, overlays: Overlays) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val manager = context.getSystemService(android.app.StatusBarManager::class.java)
        val added = runCatching {
            manager.requestAddTileService(
                android.content.ComponentName(context, app.wallhop.extras.ClipboardTileService::class.java),
                "Clipboard to Mac",
                android.graphics.drawable.Icon.createWithResource(context, app.wallhop.R.drawable.ic_stat_wallhop),
                ContextCompat.getMainExecutor(context),
            ) { result ->
                when (result) {
                    android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED ->
                        overlays.toast("The tile is already in Quick Settings")
                    android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ->
                        overlays.toast("Added to Quick Settings", WIcons.CheckCircle)
                    else -> Unit
                }
            }
        }.isSuccess
        if (added) return
    }
    overlays.showAlert(AlertSpec(
        title = "Add the clipboard tile",
        message = "Swipe down twice from the top of the screen, tap the pencil (Edit), then drag “Clipboard to Mac” into your tiles.",
        actions = listOf(AlertAction("Got it", default = true)),
    ))
}

/** Home, with the things that change often (transfer progress, the Mac's battery) read here only. */
@Composable
private fun HomeSlot(
    link: LinkManager,
    state: LinkState,
    macName: String,
    suggestion: app.wallhop.ui.screens.Suggestion?,
    actions: MacActions,
    activity: List<app.wallhop.link.ActivityEntry>,
    demo: Boolean,
) {
    val liveTransfer by link.transfer.collectAsStateWithLifecycle()
    // While Home is out of sight (under the sending screen) it keeps the last progress it showed,
    // so it isn't re-laid out ten times a second for nobody.
    val active = app.wallhop.ui.components.LocalScreenActive.current
    val heldTransfer = remember { arrayOfNulls<app.wallhop.link.TransferState>(1) }
    if (active) heldTransfer[0] = liveTransfer
    val transfer = heldTransfer[0]
    val macInfo by link.macInfo.collectAsStateWithLifecycle()
    val connectedSince by link.connectedSince.collectAsStateWithLifecycle()
    val card = if (demo) {
        app.wallhop.ui.screens.MacCardData(
            // A plain screen rather than the real Mac's wallpaper: sample data shows nothing personal.
            macInfo.copy(battery = 82, charging = true, laptop = true, locked = false, wallpaper = null),
            connectedSince = remember { System.currentTimeMillis() - 134 * 60_000L }, latest = activity.firstOrNull(), transfer = transfer,
            recent = activity.drop(1).take(4),
        )
    } else {
        // A code has the "Latest" card for one minute (as long as it's on the Mac's clipboard),
        // then gives it to the newest thing that isn't a code; it stays in Recent.
        var now by remember { androidx.compose.runtime.mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(activity) {
            while (true) {
                now = System.currentTimeMillis()
                val next = activity.filter { it.kind == app.wallhop.link.ActivityEntry.Kind.Otp && now - it.time < CODE_CARD_MS }
                    .minOfOrNull { it.time + CODE_CARD_MS } ?: break
                kotlinx.coroutines.delay((next - now).coerceAtLeast(0L) + 100)
            }
        }
        val latest = activity.firstOrNull { it.kind != app.wallhop.link.ActivityEntry.Kind.Otp || now - it.time < CODE_CARD_MS }
        // The newest entry has its own card beside the Mac, so Recent is everything else.
        app.wallhop.ui.screens.MacCardData(macInfo, connectedSince, latest, transfer, activity.filter { it !== latest }.take(4))
    }
    val ringing by app.wallhop.extras.PhoneFinder.ringing.collectAsStateWithLifecycle()
    val bluetooth by link.bluetooth.collectAsStateWithLifecycle()
    val bluetoothOff by link.bluetoothOff.collectAsStateWithLifecycle()
    val backupOff by link.bluetoothBackupOff.collectAsStateWithLifecycle()
    // No Mac yet: the ones Lync can see on this Wi-Fi, to pair with in one tap.
    val found by link.discovered.collectAsStateWithLifecycle()
    MacTab(state, macName, transfer, suggestion, actions = actions, card = card, ringing = ringing, bluetooth = bluetooth && !demo,
        bluetoothOff = bluetoothOff && !demo, backupOff = backupOff && !demo, found = found)
}

/** Haptics when a transfer ends; a finished one clears itself after a moment. */
@Composable
private fun TransferEffects(link: LinkManager) {
    val haptics = rememberHaptics()
    // Only the phase: this doesn't recompose for every progress update.
    val phase by remember(link) { link.transfer.map { it?.phase }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(null)
    LaunchedEffect(phase) {
        when (phase) {
            TransferPhase.Done -> {
                haptics.perform(Haptic.Success)
                delay(4_000)
                link.clearFinishedTransfer()
            }
            TransferPhase.Failed -> haptics.perform(Haptic.Failure)
            else -> Unit
        }
    }
}

private const val PRIVACY_URL = "https://lyncapp.vercel.app/privacy"

/** Android said no and won't ask again: the steps to its switch in Settings, naming the permission that's blocked. */
private fun showBlockedAlert(overlays: Overlays, context: Context, key: Features.Key, blockedPermission: String) {
    val permission = app.wallhop.core.Wording.permissionName(blockedPermission)
    val feature = when (key) {
        Features.Key.Codes -> "Codes"
        Features.Key.Calls -> "Calls"
        Features.Key.Texts -> "Texts"
        Features.Key.Notifications -> "Alerts on this phone"
        Features.Key.Bluetooth -> "Bluetooth backup"
        else -> return
    }
    overlays.showSheet {
        BlockedSheet(
            feature, permission,
            onOpen = {
                overlays.dismissSheet(cancelled = false)
                app.wallhop.core.Open.appSettings(context)
            },
            onKeepOff = { overlays.dismissSheet() },
        )
    }
}

/** Android's notification access page; Lync's app page if a phone doesn't have it. */
private fun openNotificationAccess(context: Context, overlays: Overlays, red: androidx.compose.ui.graphics.Color) {
    runCatching { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        .recoverCatching {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()))
        }
        .onFailure { overlays.toast("Couldn't open Settings. Allow Lync under Notification access.", WIcons.Warning, red) }
}

/**
 * A kept-alive tab: cross-fades in when selected, drifting a little in the direction of travel
 * (from the right when moving to a tab on the right). When hidden it isn't drawn or announced.
 */
@Composable
private fun TabSlot(index: Int, selected: Int, visible: Boolean, covered: Boolean = false, content: @Composable () -> Unit) {
    val reduceMotion = Wallhop.a11y.reduceMotion
    // A page opened on top (Phone notifications on Mac, licences) sits to this tab's right: the tab
    // fades out drifting left as the page drifts in, exactly like switching to the next tab.
    val showing = visible && !covered
    // Opening or closing a page on top gets the slower, softer timing; plain tab switches keep theirs.
    val wasCovered = remember { booleanArrayOf(false) }
    if (covered) wasCovered[0] = true
    val soft = wasCovered[0]
    val shown by androidx.compose.animation.core.animateFloatAsState(
        if (showing) 1f else 0f,
        when {
            reduceMotion -> tween(Durations.Quick)
            soft -> tween(if (showing) Durations.SubPageIn else Durations.SubPageOut, easing = Easings.Out)
            else -> tween(if (showing) Durations.Fade else Durations.Quick - 30, easing = Easings.Out)
        },
        label = "tab",
        finishedListener = { if (it == 1f && !covered) wasCovered[0] = false },
    )
    // Which side this tab sits on, fixed while it's shown: a hidden tab right of the selected
    // one waits on the right; once shown, it keeps the side it came in from.
    val side = remember { intArrayOf(0) }
    if (!showing) side[0] = if (covered && visible) -1 else (index - selected).coerceIn(-1, 1)
    val drift = with(androidx.compose.ui.platform.LocalDensity.current) { 16.dp.toPx() }
    Box(
        Modifier
            .fillMaxSize()
            .zIndex(if (showing) 1f else 0f)
            .graphicsLayer {
                alpha = shown
                translationX = (1f - shown) * drift * side[0]
            }
            .drawWithContent { if (shown > 0.001f) drawContent() }
            .then(if (visible && !covered) Modifier else Modifier.clearAndSetSemantics { }),
    ) {
        val parentActive = app.wallhop.ui.components.LocalScreenActive.current
        CompositionLocalProvider(app.wallhop.ui.components.LocalScreenActive provides (parentActive && visible && !covered)) { content() }
    }
}

private fun demoActivity(): List<app.wallhop.link.ActivityEntry> {
    val now = System.currentTimeMillis()
    val hour = 3_600_000L
    return listOf(
        app.wallhop.link.ActivityEntry("1", app.wallhop.link.ActivityEntry.Kind.Otp, "482913", "From Halo Bank · ready to paste", now - 120_000),
        app.wallhop.link.ActivityEntry("2", app.wallhop.link.ActivityEntry.Kind.FilesSent, "3 photos", "Ready to paste on your Mac", now - hour),
        app.wallhop.link.ActivityEntry("3", app.wallhop.link.ActivityEntry.Kind.Call, "Missed call", "Mi amor ❤️", now - 2 * hour),
        app.wallhop.link.ActivityEntry("4", app.wallhop.link.ActivityEntry.Kind.TextSent, "Link opened on your Mac", "https://northwind.app", now - 3 * hour),
        app.wallhop.link.ActivityEntry("5", app.wallhop.link.ActivityEntry.Kind.Otp, "771204", "From Pine Market · ready to paste", now - 26 * hour),
        app.wallhop.link.ActivityEntry("6", app.wallhop.link.ActivityEntry.Kind.FromMac, "2 files from your Mac", "Saved to Downloads › Lync", now - 27 * hour),
        app.wallhop.link.ActivityEntry("7", app.wallhop.link.ActivityEntry.Kind.FilesSent, "Invoice.pdf", "Ready to paste on your Mac", now - 28 * hour),
        app.wallhop.link.ActivityEntry("8", app.wallhop.link.ActivityEntry.Kind.Otp, "903311", "From Orbit Mail · ready to paste", now - 30 * hour),
        app.wallhop.link.ActivityEntry("9", app.wallhop.link.ActivityEntry.Kind.Call, "Missed call", "+91 98765 43210", now - 50 * hour),
    )
}

fun readSetup(context: Context): Setup {
    fun granted(permission: String) = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    val power = context.getSystemService(PowerManager::class.java)
    val permitted = mapOf(
        Features.Key.Codes to granted(Manifest.permission.RECEIVE_SMS),
        Features.Key.Calls to CallControl.required.all(::granted),
        Features.Key.Texts to SmsStore.required.all(::granted),
        Features.Key.Notifications to
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || granted(Manifest.permission.POST_NOTIFICATIONS)),
        Features.Key.AppNotifications to NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName),
        Features.Key.Background to power.isIgnoringBatteryOptimizations(context.packageName),
        Features.Key.Bluetooth to app.wallhop.link.BleLink.permitted(context),
    )
    // A switch shows on when Wallhop's own switch is on and Android allows it.
    fun on(key: Features.Key) = permitted.getValue(key) && Features.on(context, key)
    // What stops a feature that's switched on and allowed from working, for its row in Settings.
    val hasLe = context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
    val bluetoothProblem = when {
        !hasLe -> app.wallhop.core.Problems.BLUETOOTH_UNSUPPORTED
        !on(Features.Key.Bluetooth) -> null
        runCatching { context.getSystemService(android.bluetooth.BluetoothManager::class.java)?.adapter?.isEnabled }.getOrNull() != true ->
            app.wallhop.core.Problems.BLUETOOTH_OFF
        else -> null
    }
    return Setup(
        sms = on(Features.Key.Codes),
        calls = on(Features.Key.Calls),
        texts = on(Features.Key.Texts),
        notifications = on(Features.Key.Notifications),
        notificationAccess = on(Features.Key.AppNotifications),
        background = on(Features.Key.Background),
        bluetooth = on(Features.Key.Bluetooth),
        granted = permitted.filterValues { it }.keys,
        // Done when nothing the user wants (switch on) is still waiting for Android. Skipping a
        // step in the guided setup turns its switch off, so it stops asking. A phone without
        // Bluetooth LE can't have the backup at all, so it doesn't count.
        bluetoothProblem = bluetoothProblem,
        notificationsBlocked = on(Features.Key.Notifications) &&
            app.wallhop.link.Notifications.blocked(context, app.wallhop.link.Notifications.CHANNEL_FROM_MAC),
        // Android refused to keep Lync running, and battery use is still restricted.
        cantStayRunning = Features.on(context, Features.Key.Background) && LinkService.wasRefused(context) &&
            !power.isIgnoringBatteryOptimizations(context.packageName),
    )
}

private fun isBackgroundAllowed(context: Context): Boolean =
    context.getSystemService(android.os.PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)

/** Wallhop's page in Android's settings, where App battery usage › Unrestricted lives. */
private fun openAppBatterySettings(context: Context) {
    runCatching {
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()))
    }.recoverCatching { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
}

/** A page opened from a tab arrives like a tab: fades in while drifting 24 dp from the right. */
private fun subPageEnter(reduceMotion: Boolean, drift: Int): androidx.compose.animation.EnterTransition =
    if (reduceMotion) fadeIn(tween(Durations.Quick))
    // A spring, so a quick back while it's still arriving turns round from where it is.
    else fadeIn(tween(Durations.SubPageIn, easing = Easings.Out)) +
        slideInHorizontally(androidx.compose.animation.core.spring<androidx.compose.ui.unit.IntOffset>(1f, 300f)) { drift }

/** And leaves the same way, back towards the right, quicker than it came. */
private fun subPageExit(reduceMotion: Boolean, drift: Int): androidx.compose.animation.ExitTransition =
    if (reduceMotion) fadeOut(tween(Durations.Quick))
    else fadeOut(tween(Durations.SubPageOut, easing = Easings.Out)) +
        slideOutHorizontally(androidx.compose.animation.core.spring<androidx.compose.ui.unit.IntOffset>(1f, 450f)) { drift }


/** Where Unrestricted lives on this phone's version of Android. */
private fun backgroundSteps(): String =
    if (Build.VERSION.SDK_INT >= 35)
        "On the next screen, tap App battery usage, then tap the words “Allow background usage” (not the switch) and choose Unrestricted."
    else "On the next screen, tap Battery (or App battery usage) and choose Unrestricted."

/** How long a code keeps Home's "Latest" card: the minute it's on the Mac's clipboard. */
private const val CODE_CARD_MS = 60_000L
