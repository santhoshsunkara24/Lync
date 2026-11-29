import AppKit
import SwiftUI

/// Which page the panel shows.
enum PanelPage: Equatable {
    case home
    case settings
    case addPhone
}

/// Lync's panel, in the phone app's style (DESIGN.md "Current direction"): the phone's colour
/// fading to ink, calm medium titles, pale pills for main actions, see-through chips, cards.
/// The same view opens from the notch (notch mode) or the menu bar icon (menu bar mode).
struct PanelView: View {
    @ObservedObject var model: AppModel
    @ObservedObject var theme: ThemeStore
    /// Notch mode draws a black band at the top so the panel grows out of the notch.
    var fromNotch: Bool
    /// The page on screen. Follows `model.panelPage` a frame later, once `forward` is set, so
    /// the page leaving slides the right way too.
    @State private var page: PanelPage
    /// Going deeper (Home › Settings › Add a phone) pushes from the trailing edge; back pops.
    @State private var forward = true
    @Environment(\.panelRevealed) private var revealed

    init(model: AppModel, theme: ThemeStore, fromNotch: Bool) {
        self.model = model
        self.theme = theme
        self.fromNotch = fromNotch
        _page = State(initialValue: model.panelPage)
    }

    var body: some View {
        VStack(spacing: 0) {
            if fromNotch { Color.clear.frame(height: max(model.notchHeight, 0)) }
            // Pages overlap while one slides out and the next slides in; the panel springs to the
            // new page's height.
            ZStack(alignment: .top) {
                content
                    .id(page)
                    .transition(pageTransition)
            }
        }
        .frame(width: 380)
        .background(background)
        .overlay {
            // Files held over the open panel.
            if model.panelDropHover, let phone = model.connectedPhone {
                ZStack {
                    RoundedRectangle(cornerRadius: WRadius.panel, style: .continuous).fill(Color.black.opacity(0.55))
                    RoundedRectangle(cornerRadius: WRadius.panel, style: .continuous).strokeBorder(theme.theme.codeAccent, lineWidth: 2).padding(WSpace.xs)
                    Label { Text("Drop to send to \(phone.name)") } icon: { NudgeImage("arrow.up.doc.fill") }
                        .labelStyle(.titleAndIcon)
                        .font(.wh(15, .semibold)).foregroundStyle(theme.theme.codeAccent)
                }
                .allowsHitTesting(false)
                .transition(.opacity)
            } else if let problem = model.panelDropProblem {
                // Files held over the panel that can't go: why, and what to do.
                ZStack {
                    RoundedRectangle(cornerRadius: WRadius.panel, style: .continuous).fill(Color.black.opacity(0.6))
                    RoundedRectangle(cornerRadius: WRadius.panel, style: .continuous).strokeBorder(WTheme.danger, lineWidth: 2).padding(WSpace.xs)
                    VStack(spacing: WSpace.xxs) {
                        Label { Text(problem.title) } icon: { NudgeImage(problem.symbol) }
                            .labelStyle(.titleAndIcon)
                            .font(.wh(15, .semibold)).foregroundStyle(WTheme.danger)
                        if let detail = problem.detail {
                            Text(detail).font(.wh(13, .medium)).foregroundStyle(WTheme.secondary)
                        }
                    }
                    .multilineTextAlignment(.center).padding(.horizontal, WSpace.xl)
                }
                .allowsHitTesting(false)
                .transition(.opacity)
            }
        }
        .animation(WMotion.animation(WMotion.snappy), value: model.panelDropHover)
        .animation(WMotion.animation(WMotion.snappy), value: model.panelDropProblem)
        .overlay(alignment: .bottom) {
            if let toast = model.toast {
                ToastView(model: model, toast: toast)
                    // Inside the panel's gutter, like everything else on it.
                    .padding(.horizontal, WSpace.m)
                    .padding(.bottom, WSpace.m)
                    .transition(WMotion.transition(.asymmetric(
                        insertion: .move(edge: .bottom).combined(with: .opacity).animation(WMotion.bouncy),
                        removal: .offset(y: 10).combined(with: .opacity).animation(.easeOut(duration: 0.18)))))
                    .id(toast.id)
            }
        }
        .animation(WMotion.animation(WMotion.bouncy), value: model.toast)
        .onChange(of: model.panelPage) { _, next in turn(to: next) }
        .environmentObject(theme)
        .foregroundStyle(.white)
        .font(.wh(13))
        .environment(\.colorScheme, .dark)
    }

    /// Not paired yet: the onboarding steps on plain black, no colour wash.
    private var onboarding: Bool { (page == .home && !model.isPaired && model.pairingRequest == nil) || model.qrLinking != nil }

    @ViewBuilder private var background: some View {
        let t = theme.theme
        if onboarding {
            Color.black
        } else {
            LinearGradient(
            stops: fromNotch
                ? [.init(color: .black, location: 0), .init(color: t.top, location: 0.22), .init(color: t.mid, location: 0.5), .init(color: WTheme.ink, location: 0.85)]
                : [.init(color: t.top, location: 0), .init(color: t.mid, location: 0.36), .init(color: WTheme.ink, location: 0.8)],
            startPoint: .top, endPoint: .bottom
            )
        }
    }

    private var pageTransition: AnyTransition {
        let insertion: AnyTransition = .move(edge: forward ? .trailing : .leading).combined(with: .opacity)
        let removal: AnyTransition = AnyTransition.move(edge: forward ? .leading : .trailing)
            .combined(with: .opacity).combined(with: .collapsingHeight)
        if WMotion.reduceMotion { return .asymmetric(insertion: .opacity, removal: AnyTransition.opacity.combined(with: .collapsingHeight)) }
        return .asymmetric(insertion: insertion, removal: removal)
    }

    private func turn(to next: PanelPage) {
        guard next != page else { return }
        // Closed or still opening (or closing): no slide, just show it.
        guard model.panelOpen, revealed else {
            page = next
            return
        }
        forward = Self.depth(next) > Self.depth(page)
        DispatchQueue.main.async { withMotion(WMotion.smooth) { page = next } }
    }

    private static func depth(_ page: PanelPage) -> Int {
        switch page {
        case .home: return 0
        case .settings: return 1
        case .addPhone: return 2
        }
    }

    @ViewBuilder private var content: some View {
        if let moment = model.qrLinking {
            QrLinkingView(qrText: moment.text, phoneName: moment.name, showing: { [weak model] in model?.qrLinking == moment }) {
                withMotion(WMotion.smooth) { model.finishQrLinking(moment) }
            }
                .id(moment.id)
                // Closed before it finished: nothing left to watch; the note says it instead.
                .onChange(of: model.panelOpen) { _, open in if !open { model.finishQrLinking(moment, early: true) } }
                .transition(.opacity)
        } else {
            pageContent
        }
    }

    @ViewBuilder private var pageContent: some View {
        switch page {
        case .settings: SettingsPage(model: model).revealSection(0)
        case .addPhone: AddPhonePage(model: model).revealSection(0)
        case .home:
            if !model.isPaired && model.pairingRequest == nil {
                OnboardingPage(model: model)
            } else {
                HomePage(model: model)
            }
        }
    }
}

/// A pale pill at the bottom of the panel (the same as the phone's): how an action went, sometimes
/// with a button such as Undo, whose ring shows the time left. A problem has two lines (why, then
/// what to do) and often a button that does it.
struct ToastView: View {
    @ObservedObject var model: AppModel
    @EnvironmentObject var theme: ThemeStore
    let toast: Toast

    var body: some View {
        let colors = theme.theme
        let twoLines = toast.detail != nil
        // One line: a capsule. Two: rounded corners from the same scale.
        let shape = RoundedRectangle(cornerRadius: twoLines ? WRadius.field : 20, style: .continuous)
        HStack(alignment: twoLines ? .firstTextBaseline : .center, spacing: WSpace.s) {
            NudgeImage(toast.symbol).font(.wh(13, .semibold))
                .foregroundStyle(toast.isProblem ? Self.problemRed : colors.onPale)
            VStack(alignment: .leading, spacing: WSpace.xxs) {
                Text(toast.message).font(.wh(13, .semibold)).lineLimit(2)
                if let detail = toast.detail {
                    Text(detail).font(.wh(12, .medium)).foregroundStyle(colors.onPale.opacity(0.78)).lineLimit(2)
                }
            }
            .fixedSize(horizontal: false, vertical: true)
            if let title = toast.actionTitle {
                Spacer(minLength: WSpace.xs)
                actionButton(title)
            }
        }
        .foregroundStyle(colors.onPale)
        .padding(.leading, WSpace.m)
        .padding(.trailing, toast.actionTitle == nil ? WSpace.m : WSpace.xs)
        .padding(.vertical, twoLines ? WSpace.s : WSpace.xs)
        .frame(minHeight: 40)
        .frame(maxWidth: twoLines ? 340 : nil)
        .background(shape.fill(colors.pale))
        .shadow(color: .black.opacity(0.3), radius: 12, y: 4)
        // Reading it, or reaching for Undo: it waits.
        .onHover { model.toastHovered = $0 }
        .accessibilityElement(children: .combine)
    }

    /// Red dark enough to read on the pale pill.
    static let problemRed = Color(red: 0.72, green: 0.11, blue: 0.1)

    /// A solid pill in the toast's ink, with a ring that runs down as the time to press it does.
    /// Undo also answers ⌘Z; other buttons are only clicked.
    @ViewBuilder private func actionButton(_ title: String) -> some View {
        let colors = theme.theme
        let button = Button { model.runToastAction() } label: {
            HStack(spacing: WSpace.xs) {
                if let clock = model.toastClock {
                    TimelineView(.animation(minimumInterval: nil, paused: clock.paused != nil)) { context in
                        CountdownRing(left: clock.left(at: context.date), color: colors.pale)
                    }
                    .frame(width: 14, height: 14)
                    .accessibilityHidden(true)
                }
                Text(title).font(.wh(13, .semibold))
            }
            .foregroundStyle(colors.pale)
            .padding(.horizontal, WSpace.s)
            .frame(height: 32)
            .background(Capsule().fill(colors.onPale))
            .contentShape(Capsule())
        }
        .buttonStyle(WPlainPress())
        .fixedSize()
        if title == "Undo" { button.keyboardShortcut("z", modifiers: .command) } else { button }
    }
}
