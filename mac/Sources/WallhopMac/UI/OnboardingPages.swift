import AppKit
import SwiftUI

// MARK: - Pairing and onboarding

struct PairingCard: View {
    @ObservedObject var model: AppModel
    @EnvironmentObject var theme: ThemeStore

    var body: some View {
        VStack(alignment: .leading, spacing: WSpace.s) {
            Text("Pair with \(model.pairingRequest?.phoneName ?? "your phone")?")
                .font(.wh(12, .semibold)).tracking(0.1).foregroundStyle(WTheme.secondary).lineLimit(1)
            RollingCode(code: model.pairingRequest?.code ?? "", font: .wh(30, .semibold).monospacedDigit(), tracking: 3, from: .top)
                .id(model.pairingRequest?.code ?? "")
            Text("Check your phone shows the same code.").font(.wh(12, .medium)).foregroundStyle(WTheme.secondary)
            HStack(spacing: WSpace.xs) {
                Button("Pair") { model.decidePairing(true) }.buttonStyle(WPill()).keyboardShortcut(.defaultAction)
                Button("Decline") { model.decidePairing(false) }.buttonStyle(WPill(prominent: false))
                    .keyboardShortcut(.cancelAction)
            }
        }
        .padding(WSpace.m)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: WRadius.card, style: .continuous).fill(theme.theme.card))
    }
}

/// Asked once, after the first phone is paired.
struct LoginOfferCard: View {
    @ObservedObject var model: AppModel
    @EnvironmentObject var theme: ThemeStore

    var body: some View {
        VStack(alignment: .leading, spacing: WSpace.xxs) {
            Text("Open Lync when you log in?").font(.wh(14, .semibold))
            Text("Codes and files keep arriving without opening it each time.")
                .font(.wh(12, .medium)).foregroundStyle(WTheme.secondary).fixedSize(horizontal: false, vertical: true)
            HStack(spacing: WSpace.xs) {
                Button("Turn on") { model.answerLoginOffer(true) }.buttonStyle(WPill(compact: true))
                Button("Not now") { model.answerLoginOffer(false) }.buttonStyle(WPill(prominent: false, compact: true))
            }
            .padding(.top, WSpace.xs)
        }
        .padding(WSpace.m)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: WRadius.card, style: .continuous).fill(theme.theme.card))
        .accessibilityElement(children: .contain)
    }
}

/// Not paired yet: one object per step on black. First launch, "Lync lives here" teaches ⌥⌘L
/// (pressing it, or Continue, moves on); then the QR, waiting for the phone. Pairing ends it with
/// the "Linked with …" note.
struct OnboardingPage: View {
    @EnvironmentObject var theme: ThemeStore
    @ObservedObject var model: AppModel

    var body: some View {
        ZStack(alignment: .topTrailing) {
            Group {
                switch model.onboardingStep {
                case .hotkey:
                    // Shown once: counted as seen as soon as it appears, so the next launch starts
                    // at the QR even if this one was closed without pressing the keys.
                    hotkeyStep.onAppear { UserDefaults.standard.set(true, forKey: "onboardingHotkeySeen") }
                case .scan: scanStep
                }
            }
            .id(model.onboardingStep)
            .transition(WMotion.transition(.asymmetric(
                insertion: .offset(x: 24).combined(with: .opacity),
                removal: AnyTransition.offset(x: -24).combined(with: .opacity).combined(with: .collapsingHeight))))
            .frame(maxWidth: .infinity)

            Button { model.panelPage = .settings } label: { NudgeImage("gearshape") }
                .buttonStyle(WRound(size: 32))
                .opacity(0.7)
                .help("Settings").accessibilityLabel("Settings")
                .revealSection(0)
        }
        .animation(WMotion.animation(WMotion.smooth), value: model.onboardingStep)
        .padding(WSpace.m)
    }

    private var hotkeyStep: some View {
        VStack(spacing: 0) {
            LinkCatchView(connected: true, animate: false, haptic: false)
                .frame(width: 64, height: 64)
                .revealSection(0)
            Text("Lync lives here.").font(.whTitle(28))
                .padding(.top, WSpace.l)
                .accessibilityAddTraits(.isHeader)
                .revealSection(1)
            Text("Press these keys to open it from anywhere.")
                .font(.wh(15)).foregroundStyle(.white.opacity(0.56))
                .multilineTextAlignment(.center)
                .padding(.top, WSpace.xs)
                .revealSection(1)
            HStack(spacing: WSpace.xs) {
                Keycap(label: "⌥")
                Keycap(label: "⌘")
                Keycap(label: "L", accent: true, pulsing: model.panelOpen)
            }
            .accessibilityElement(children: .ignore)
            .accessibilityLabel("Option Command L")
            .padding(.top, WSpace.xl)
            .revealSection(2)
            Button("Continue") { model.finishHotkeyStep() }
                .buttonStyle(WPlainPress())
                .font(.wh(14, .medium)).foregroundStyle(.white.opacity(0.56))
                .keyboardShortcut(.defaultAction)
                .padding(.top, WSpace.xl)
                .revealSection(3)
        }
        .padding(.top, WSpace.xxl).padding(.bottom, WSpace.xs)
    }

    private var scanStep: some View {
        VStack(spacing: 0) {
            Text("Scan with your phone.").font(.whTitle(28))
                .accessibilityAddTraits(.isHeader)
                .revealSection(0)
            PairingQR(model: model, bare: true)
                .padding(.top, WSpace.l)
                .revealSection(1)
            // Where to scan from, and the one thing that has to be true: first-timers need it most.
            Text("Open Lync on your phone and tap Pair with QR code. Use the same Wi‑Fi as this Mac.")
                .font(.wh(13, .medium)).foregroundStyle(WTheme.secondary)
                .multilineTextAlignment(.center).fixedSize(horizontal: false, vertical: true)
                .padding(.top, WSpace.m).padding(.horizontal, WSpace.l)
                .revealSection(1)
            HStack(spacing: WSpace.xs) {
                WaitingArc(spinning: model.panelOpen)
                Text("Waiting for your phone")
            }
            .font(.wh(14)).foregroundStyle(.white.opacity(0.56))
            .accessibilityElement(children: .combine)
            .padding(.top, WSpace.l)
            .revealSection(2)
            Button("Get Lync for Android") { NSWorkspace.shared.open(lyncReleasesURL) }
                .buttonStyle(WPlainPress())
                .font(.wh(13, .medium)).foregroundStyle(theme.theme.codeAccent)
                .help(lyncReleasesURL.absoluteString)
                .padding(.top, WSpace.l)
                .revealSection(3)
        }
        // Clears the settings button above the title.
        .padding(.top, WSpace.xxxl).padding(.bottom, WSpace.xxs)
    }
}

/// A small turning arc in the label's colour: "still waiting". Still with Reduce Motion.
private struct WaitingArc: View {
    var spinning: Bool
    @State private var turned = false

    var body: some View {
        Circle().trim(from: 0, to: 0.7)
            .stroke(style: StrokeStyle(lineWidth: 1.6, lineCap: .round))
            .frame(width: 12, height: 12)
            .rotationEffect(.degrees(turned ? 360 : 0))
            .animation(turned ? .linear(duration: 0.9).repeatForever(autoreverses: false) : nil, value: turned)
            .onAppear { turned = spinning && !WMotion.reduceMotion }
            .onChange(of: spinning) { _, now in turned = now && !WMotion.reduceMotion }
            .accessibilityHidden(true)
    }
}

/// A keyboard key for "Lync lives here": a dark cap on a thicker bottom edge. The accent key has a
/// mint edge and, while `pulsing`, presses itself down three times, a couple of seconds apart
/// (never with Reduce Motion).
private struct Keycap: View {
    @EnvironmentObject var theme: ThemeStore
    let label: String
    var accent = false
    var pulsing = false
    @State private var down = false

    private static let face = Color(red: 0x0B / 255.0, green: 0x0F / 255.0, blue: 0x0D / 255.0)

    var body: some View {
        let edge = accent ? theme.theme.codeAccent : Color.white.opacity(0.16)
        // The edge shows 1 pt around the face and 4 pt under it; pressed, the face sinks onto it.
        ZStack(alignment: .top) {
            RoundedRectangle(cornerRadius: 14, style: .continuous).fill(edge)
            RoundedRectangle(cornerRadius: 13, style: .continuous).fill(Self.face)
                .padding(.horizontal, 1).padding(.top, 1).padding(.bottom, down ? 1.5 : 4)
            Text(label).font(.wh(22, .semibold)).foregroundStyle(.white)
                .frame(maxWidth: .infinity).frame(height: 54 - (down ? 1.5 : 4))
        }
        .frame(width: 54, height: down ? 51.5 : 54)
        .frame(height: 54, alignment: .bottom)
        .task(id: pulsing) {
            guard pulsing else { down = false; return }
            // Three presses show what to do; then it rests, rather than tapping away forever.
            for _ in 0..<3 where !Task.isCancelled {
                try? await Task.sleep(for: .seconds(1.6))
                guard !Task.isCancelled, !WMotion.reduceMotion else { continue }
                withAnimation(WMotion.press) { down = true }
                try? await Task.sleep(for: .seconds(0.18))
                withAnimation(WMotion.release) { down = false }
            }
        }
    }
}

struct AddPhonePage: View {
    @ObservedObject var model: AppModel

    var body: some View {
        VStack(alignment: .leading, spacing: WSpace.m) {
            PageHeader(title: "Add a phone") { model.panelPage = .home }
            PairingQR(model: model)
        }
        .padding(WSpace.m)
    }
}

struct PageHeader: View {
    let title: String
    let back: () -> Void

    var body: some View {
        HStack(spacing: WSpace.s) {
            Button(action: back) { NudgeImage("chevron.left") }.buttonStyle(WRound(size: 32))
                .help("Back").accessibilityLabel("Back")
            Text(title).font(.whTitle(22))
            Spacer()
        }
    }
}
