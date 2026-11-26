import AppKit
import SwiftUI

/// Material 3 style switch, like the phone's: pale track and dark thumb when on.
struct WSwitch: View {
    @Binding var isOn: Bool
    /// The row's title, for VoiceOver.
    var label: String
    @EnvironmentObject var theme: ThemeStore

    var body: some View {
        Button { isOn.toggle() } label: {
            ZStack(alignment: isOn ? .trailing : .leading) {
                Capsule().fill(isOn ? theme.theme.pale : Color.clear)
                    .overlay(Capsule().strokeBorder(isOn ? theme.theme.pale : Color.white.opacity(0.45), lineWidth: 2))
                Circle().fill(isOn ? theme.theme.onPale : Color.white.opacity(0.6))
                    .frame(width: isOn ? 16 : 12, height: isOn ? 16 : 12)
                    // Centred in the track: 4 pt round the thumb when on, 6 when off.
                    .padding(.horizontal, isOn ? 4 : 6)
            }
            .frame(width: 44, height: 24)
            .animation(WMotion.animation(WMotion.snappy), value: isOn)
        }
        // Focus ring and hover like the app's other buttons.
        .buttonStyle(WShapePress(shape: Capsule()))
        .accessibilityLabel(label)
        .accessibilityAddTraits(.isToggle)
        .accessibilityValue(isOn ? "On" : "Off")
    }
}

/// A scroll view, except when rendering snapshots (ImageRenderer draws scroll views blank).
struct MaybeScroll<Content: View>: View {
    static var scrolls: Bool { !PanelSnapshots.active }
    @ViewBuilder let content: () -> Content

    /// How far it's scrolled, how tall the content is, and how tall the window onto it.
    @State private var offset: CGFloat = 0
    @State private var contentHeight: CGFloat = 0
    @State private var viewport: CGFloat = 0

    private var moreAbove: Bool { offset > 2 }
    private var moreBelow: Bool { contentHeight - offset - viewport > 2 }

    var body: some View {
        // No scroller, not even while scrolling. Instead the edge with more beyond it fades, so
        // it's plain there's more to see without a bar.
        if Self.scrolls {
            ScrollView {
                content().background(GeometryReader { g in
                    Color.clear.preference(key: ScrollMetrics.self,
                                           value: [-g.frame(in: .named("maybeScroll")).minY, g.size.height])
                })
            }
            .scrollIndicators(.never)
            .coordinateSpace(name: "maybeScroll")
            .onPreferenceChange(ScrollMetrics.self) { v in
                guard v.count == 2 else { return }
                offset = v[0]; contentHeight = v[1]
            }
            .background(GeometryReader { g in
                Color.clear.onAppear { viewport = g.size.height }
                    .onChange(of: g.size.height) { _, h in viewport = h }
            })
            .mask {
                VStack(spacing: 0) {
                    LinearGradient(colors: [moreAbove ? .clear : .black, .black], startPoint: .top, endPoint: .bottom)
                        .frame(height: 24)
                    Rectangle()
                    LinearGradient(colors: [.black, moreBelow ? .clear : .black], startPoint: .top, endPoint: .bottom)
                        .frame(height: 36)
                }
            }
            .animation(WMotion.animation(WMotion.quick), value: moreAbove)
            .animation(WMotion.animation(WMotion.quick), value: moreBelow)
        } else {
            content()
        }
    }
}

private struct ScrollMetrics: PreferenceKey {
    static let defaultValue: [CGFloat] = []
    static func reduce(value: inout [CGFloat], nextValue: () -> [CGFloat]) { let n = nextValue(); if !n.isEmpty { value = n } }
}

enum PanelSnapshots {
    /// Set by the snapshot renderer (scripts/Snapshots).
    nonisolated(unsafe) static var active = false
    /// A fixed time for the phone's lock-screen clock, so snapshots don't change with the hour.
    nonisolated(unsafe) static var clock: Date?
}

func spaced(_ code: String) -> String {
    guard code.count == 6, code.allSatisfy(\.isNumber) else { return code }
    return code.prefix(3) + " " + code.suffix(3)
}

/// A code as dots, grouped like `spaced`, for places anyone looking at the screen can see.
func masked(_ code: String) -> String {
    String(spaced(code).map { $0 == " " ? " " : "•" })
}

/// A Copy button that confirms itself: "Copied" with a checkmark for a moment after a click.
/// Icon-only buttons grow into a small "Copied" pill so the confirmation is readable.
struct CopyButton<S: ButtonStyle>: View {
    @EnvironmentObject var theme: ThemeStore
    var iconOnly = false
    let style: S
    /// What it copies, for VoiceOver and the tooltip ("Copy code 731 942", "Copy 1 photo").
    var label = "Copy"
    /// Changing it copies as if the button was clicked (e.g. a click on the whole row).
    var trigger = 0
    let action: () -> Void
    @State private var copied: Bool
    @State private var resetToken = 0

    init(iconOnly: Bool = false, style: S, label: String = "Copy", startCopied: Bool = false, trigger: Int = 0,
         action: @escaping () -> Void) {
        self.iconOnly = iconOnly
        self.style = style
        self.label = label
        self.trigger = trigger
        self.action = action
        _copied = State(initialValue: startCopied)
    }

    var body: some View {
        // Copied: the label says so ("Copy" → "Copied", in a width that fits both, so the button
        // never resizes) and the icon turns into a tick. Round icon buttons fill with the accent
        // and show the tick on it. A light tap on the trackpad confirms it too.
        Button(action: copy) {
            if iconOnly {
                ZStack {
                    Circle().fill(theme.theme.codeAccent)
                        .frame(width: 24, height: 24)
                        .scaleEffect(copied ? 1 : 0.4)
                        .opacity(copied ? 1 : 0)
                    icon(tick: theme.theme.codeCard)
                }
            } else {
                Label {
                    ZStack(alignment: .leading) {
                        Text("Copied").hidden()
                        Text("Copy").swapState(shown: !copied)
                        Text("Copied").swapState(shown: copied)
                    }
                } icon: { icon(tick: nil) }
            }
        }
        .buttonStyle(style)
        .animation(WMotion.animation(WMotion.quick), value: copied)
        .help(copied ? "Copied" : label)
        .accessibilityLabel(copied ? "Copied" : label)
        .onChange(of: trigger) { _, _ in copy() }
    }

    /// The copy icon, or a tick that pops in a little past full size and settles. `tick`: its
    /// colour on a filled round button; otherwise it keeps the button's own text colour.
    private func icon(tick: Color?) -> some View {
        ZStack {
            NudgeImage("doc.on.doc").swapState(shown: !copied)
            Group {
                // No colour of its own on a pill: the tick is the pill's text colour.
                if let tick { NudgeImage("checkmark").foregroundStyle(tick) } else { NudgeImage("checkmark") }
            }
                .fontWeight(.bold)
                .scaleEffect(copied ? 1 : 0.5)
                .swapState(shown: copied)
                .animation(WMotion.reduceMotion ? nil : .spring(response: 0.3, dampingFraction: 0.55), value: copied)
        }
    }

    private func copy() {
        action()
        if !copied { NSHapticFeedbackManager.defaultPerformer.perform(.alignment, performanceTime: .now) }
        copied = true
        resetToken += 1
        let token = resetToken
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.4) {
            if token == resetToken { copied = false }
        }
    }
}

/// Double-click opens the row's files in their apps (several: each one).
struct OpenOnDoubleClick: ViewModifier {
    let files: [URL]
    func body(content: Content) -> some View {
        if files.isEmpty {
            content
        } else {
            content.onTapGesture(count: 2) { files.forEach { NSWorkspace.shared.open($0) } }
        }
    }
}
