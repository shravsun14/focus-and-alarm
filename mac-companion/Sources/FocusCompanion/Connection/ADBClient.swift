import Foundation

struct ADBClient {
    func isDeviceConnected() -> Bool {
        // TODO: call `adb devices` and parse authorized USB-connected devices.
        return false
    }

    func listPackages() -> [String] {
        // TODO: call `adb shell pm list packages` and map to labels.
        return []
    }
}
