//
//  EmergencyUnlockService.swift
//  Focus Companion
//
//

import Foundation

struct EmergencyUnlockService {
    private let adb = ADBClient()

    func requestUnlock() -> Bool {
        return adb.broadcastHandshake()
    }
}
