//
//  ConfigSyncService.swift
//  Focus Companion
//
//

import Foundation

struct ConfigSyncService {
    private let adb = ADBClient()
    private let incomingPath = "/sdcard/Android/data/com.focusandalarm/files/incoming/focus_config_v1.json"
    private let statePath = "/sdcard/Android/data/com.focusandalarm/files/state/focus_state_v1.json"

    func pushConfig(_ configPath: String) -> Bool {
        guard adb.push(local: configPath, remote: incomingPath) else { return false }
        return adb.broadcastImport()
    }

    func readBackState(to localPath: String) -> Bool {
        guard adb.broadcastExport() else { return false }
        return adb.pull(remote: statePath, local: localPath)
    }
}
