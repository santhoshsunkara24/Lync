import AppKit
import SwiftUI

// MARK: - Settings

struct SettingsPage: View {
    @ObservedObject var model: AppModel
    @EnvironmentObject var theme: ThemeStore

    var body: some View {
        MaybeScroll {
            VStack(alignment: .leading, spacing: 0) {
                PageHeader(title: "Settings") { model.panelPage = .home }

                Text("Show Lync in").font(.wh(14, .semibold)).padding(.top, WSpace.l)
                HStack(spacing: WSpace.xs) {
                    ForEach(DisplayMode.allCases) { mode in
                        let on = model.displayMode == mode
                        let available = mode != .notch || model.hasNotch
                        Button {
                            model.displayMode = mode
                        } label: {
                            Label { Text(mode.label) } icon: { NudgeImage(mode == .notch ? "laptopcomputer" : "menubar.rectangle") }
                                .labelStyle(.titleAndIcon)
                                .font(.wh(13, .semibold))
                                .foregroundStyle(on ? theme.theme.onPale : .white)
                                .frame(maxWidth: .infinity).frame(height: 40)
                                .background(Capsule().fill(on ? theme.theme.pale : WTheme.chip))
                                .animation(WMotion.animation(WMotion.snappy), value: on)
                        }
                        .buttonStyle(WShapePress(shape: Capsule()))
                        .disabled(!available)
                        .opacity(available ? 1 : 0.4)
                        .accessibilityAddTraits(on ? .isSelected : [])
                    }
                }
                .padding(.top, WSpace.xs)
                Text(model.hasNotch
                     ? (model.displayMode == .notch ? "Click the notch to open Lync. Drop files on it to send them; right-click it for more." : "Click the Lync icon in the menu bar to open Lync. Right-click it for more.")
                     : model.notchUnavailable
                        ? "The notch isn't available right now, so Lync is in the menu bar."
                        : "This Mac has no notch, so Lync lives in the menu bar.")
                    .font(.wh(12, .medium)).foregroundStyle(WTheme.secondary).padding(.top, WSpace.xs)
                    .fixedSize(horizontal: false, vertical: true)

                group("General") {
                    if model.canLaunchAtLogin {
                        toggle("Open at login", Binding(get: { model.launchAtLogin }, set: { model.setLaunchAtLogin($0) }))
                        if let problem = model.loginItemProblem {
                            HStack(alignment: .titleRow, spacing: WSpace.xs) {
                                note(problem)
                                Spacer(minLength: WSpace.xs)
                                Button("Open") { model.openLoginItemsSettings() }
                                    .buttonStyle(WPill(prominent: false, compact: true))
                                    .help("Open System Settings › General › Login Items")
                            }
                            .padding(.horizontal, WSpace.m).padding(.bottom, WSpace.s)
                        }
                        divider
                    }
                    row("Open Lync") {
                        Text(HotKey.display).font(.wh(13, .semibold)).foregroundStyle(WTheme.secondary)
                            .strikethrough(!model.hotkeyAvailable)
                            .padding(.horizontal, WSpace.xs).frame(height: 24)
                            .background(Capsule().fill(WTheme.chip))
                    }
                    .accessibilityElement(children: .combine)
                    .accessibilityLabel(model.hotkeyAvailable ? "Open Lync: Option Command L" : "Open Lync: Option Command L is taken by another app")
                    if !model.hotkeyAvailable {
                        HStack { note(Problem.hotkeyTaken); Spacer() }
                            .padding(.horizontal, WSpace.m).padding(.bottom, WSpace.s)
                    }
                    divider
                    row("Lync \(model.appVersion)") {
                        HStack(spacing: WSpace.xs) {
                            Button("Check for updates") { Updates.check() }.buttonStyle(WPill(prominent: false, compact: true))
                            Button("About") { model.showAbout() }.buttonStyle(WPill(prominent: false, compact: true))
                        }
                    }
                }

                group("Clipboard and alerts") {
                    toggle("Copy received text automatically", $model.copyTextAutomatically)
                    divider
                    toggle("Show code digits on the card", $model.showCodeOnArrival)
                    divider
                    toggle("Show phone notifications", $model.showNotifications)
                    divider
                    toggle("Hide notification and text previews", $model.hideNotificationText)
                }

                if !model.mutedApps.isEmpty {
                    group("Muted apps") {
                        ForEach(model.mutedApps.sorted(by: { $0.value < $1.value }), id: \.key) { pkg, name in
                            row(name) { Button("Unmute") { model.unmute(pkg) }.buttonStyle(WPill(prominent: false, compact: true)) }
                        }
                    }
                }

                group("Phones") {
                    let reachable = model.pairedPhones.count > 1 ? model.reachablePhoneIds() : []
                    // One phone: it's on the Home card, with its own Forget. The list only earns its
                    // place with two or more, to see them all, pick the active one or forget another.
                    ForEach(model.pairedPhones.count > 1 ? model.pairedPhones : []) { phone in
                        Group {
                            if model.confirmingForget == phone.id {
                                forgetConfirmation(phone)
                            } else {
                                phoneRow(phone, reachable: reachable)
                            }
                        }
                        .transition(.opacity)
                        divider
                    }
                    row("Add a phone") {
                        Button("Show code") { model.panelPage = .addPhone }.buttonStyle(WPill(compact: true))
                    }
                }

                HStack(spacing: WSpace.xs) {
                    Button("Received files") { model.openReceivedFolder() }.buttonStyle(WPill(prominent: false))
                    Spacer()
                    Button("Quit") { NSApp.terminate(nil) }.buttonStyle(WPill(prominent: false)).keyboardShortcut("q")
                }
                .padding(.top, WSpace.l)
                // Closes the panel and shows a sample card where codes appear.
                Button(model.displayMode == .notch && model.hasNotch ? "See how codes look in the notch" : "See how codes look") {
                    model.previewCard()
                }
                .buttonStyle(WPlainPress())
                .font(.wh(12, .semibold)).foregroundStyle(WTheme.secondary)
                .padding(.top, WSpace.m)
            }
            .padding(.horizontal, WSpace.gutter).padding(.top, WSpace.m).padding(.bottom, WSpace.l)
            // Forget's confirmation opens in place; muted apps come and go.
            .animation(WMotion.animation(WMotion.smooth), value: model.confirmingForget)
            .animation(WMotion.animation(WMotion.smooth), value: model.mutedApps.count)
            .animation(WMotion.animation(WMotion.smooth), value: ListChange(model.pairedPhones, \.id))
        }
        .frame(maxHeight: PanelSnapshots.active ? 2000 : 600)
        .fixedSize(horizontal: false, vertical: true)
    }

    private func group<Content: View>(_ title: String, @ViewBuilder _ content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: WSpace.s) {
            Text(title).font(.whTitle(16)).accessibilityAddTraits(.isHeader)
                .padding(.leading, WSpace.xxs)
            VStack(spacing: 0) { content() }
                .background(RoundedRectangle(cornerRadius: WRadius.group, style: .continuous).fill(WTheme.surface))
                .clipShape(RoundedRectangle(cornerRadius: WRadius.group, style: .continuous))
        }
        .padding(.top, WSpace.xl)
    }

    private var divider: some View {
        Divider().overlay(Color.white.opacity(0.08)).padding(.leading, WSpace.m)
    }

    /// Why a setting didn't work, and what to do instead.
    private func note(_ problem: ProblemText) -> some View {
        VStack(alignment: .leading, spacing: WSpace.xxs) {
            Text(problem.title).font(.wh(12, .semibold))
                .alignmentGuide(.titleRow) { $0[VerticalAlignment.center] }
            if let detail = problem.detail {
                Text(detail).font(.wh(12, .medium)).foregroundStyle(WTheme.secondary)
            }
        }
        .fixedSize(horizontal: false, vertical: true)
    }

    /// A paired phone: "Connected" for the one Lync shows; with several, another one that's
    /// connected in the background can be made the active one.
    private func phoneRow(_ phone: PairedPhone, reachable: Set<String>) -> some View {
        let active = model.connectedPhone?.id == phone.id
        // The buttons line up with the name.
        return HStack(alignment: .titleRow, spacing: WSpace.xs) {
            VStack(alignment: .leading, spacing: WSpace.xxs) {
                Text(phone.name).font(.wh(13, .medium)).lineLimit(1)
                    .alignmentGuide(.titleRow) { $0[VerticalAlignment.center] }
                if active {
                    Text("Connected").font(.wh(11, .semibold)).foregroundStyle(theme.theme.codeAccent)
                } else if model.pairedPhones.count > 1 {
                    Text(reachable.contains(phone.id) ? "Connected in the background" : "Not connected")
                        .font(.wh(11, .medium)).foregroundStyle(WTheme.secondary)
                }
            }
            Spacer(minLength: WSpace.xs)
            if !active, reachable.contains(phone.id) {
                Button("Use this phone") { model.makeActive(phone) }
                    .buttonStyle(WPill(compact: true))
                    .accessibilityLabel("Use \(phone.name)")
            }
            Button("Forget") { model.confirmingForget = phone.id }
                .buttonStyle(WPill(prominent: false, compact: true))
                .accessibilityLabel("Forget \(phone.name)")
        }
        .padding(.horizontal, WSpace.m)
        .padding(.vertical, WSpace.s)
        .frame(minHeight: 48)
        .rowHover()
    }

    /// Forget needs a second click: the phone has to pair again afterwards.
    private func forgetConfirmation(_ phone: PairedPhone) -> some View {
        VStack(alignment: .leading, spacing: WSpace.xxs) {
            Text("Forget \(phone.name)?").font(.wh(13, .semibold)).lineLimit(1)
            Text("You'll need to pair again.").font(.wh(12, .medium)).foregroundStyle(WTheme.secondary)
            HStack(spacing: WSpace.xs) {
                Spacer()
                Button("Cancel") { model.confirmingForget = nil }.buttonStyle(WPill(prominent: false, compact: true))
                Button("Forget") { model.forget(phone) }.buttonStyle(WPill(compact: true, destructive: true))
                    .accessibilityLabel("Forget \(phone.name)")
            }
            .padding(.top, WSpace.xs)
        }
        .padding(WSpace.m)
        .accessibilityElement(children: .contain)
    }

    private func toggle(_ title: String, _ value: Binding<Bool>) -> some View {
        // The whole row is the target, as in System Settings: a click on the words toggles too.
        row(title) { WSwitch(isOn: value, label: title) }
            .contentShape(Rectangle())
            .onTapGesture { value.wrappedValue.toggle() }
    }

    private func row<Trailing: View>(_ title: String, @ViewBuilder trailing: () -> Trailing) -> some View {
        HStack(spacing: WSpace.xs) {
            Text(title).font(.wh(13, .medium)).lineLimit(1)
            Spacer(minLength: WSpace.xs)
            trailing()
        }
        .padding(.horizontal, WSpace.m)
        .frame(minHeight: 48)
        .rowHover()
    }
}
