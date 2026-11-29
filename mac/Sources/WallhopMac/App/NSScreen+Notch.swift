import AppKit

extension NSScreen {
    /// The display with a notch (the built-in one on notched MacBooks), if any.
    static var withNotch: NSScreen? { screens.first { $0.safeAreaInsets.top > 0 } }

    /// The notch's black area in screen coordinates, or nil on a screen without one.
    var notchRect: NSRect? {
        guard safeAreaInsets.top > 0, let left = auxiliaryTopLeftArea, let right = auxiliaryTopRightArea else { return nil }
        return NSRect(x: frame.minX + left.width, y: frame.maxY - safeAreaInsets.top,
                      width: frame.width - left.width - right.width, height: safeAreaInsets.top)
    }
}
