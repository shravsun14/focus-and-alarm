import Foundation

struct ConfigSyncService {
    func pushConfig(_ configPath: String) {
        // TODO: adb push configPath to Android app storage/import location.
    }

    func triggerImport() {
        // TODO: adb shell am broadcast/startservice for explicit Android import command.
    }

    func readBackState() -> String? {
        // TODO: pull current Android state for conflict resolution.
        return nil
    }
}
