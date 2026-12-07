//
//  AppState.swift
//  Focus Companion
//
//

import Foundation

final class FocusConfigStore {
    private let fileURL: URL

    init() {
        let base = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask).first!
        let dir = base.appendingPathComponent("FocusCompanion", isDirectory: true)
        try? FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
        fileURL = dir.appendingPathComponent("focus_config_v1.json")
    }

    func load() -> FocusConfig {
        guard let data = try? Data(contentsOf: fileURL) else { return FocusConfig.defaultConfig() }
        return (try? JSONDecoder().decode(FocusConfig.self, from: data)) ?? FocusConfig.defaultConfig()
    }

    func save(_ config: FocusConfig) {
        let encoder = JSONEncoder()
        encoder.outputFormatting = [.prettyPrinted, .sortedKeys]
        let data = (try? encoder.encode(config)) ?? Data()
        try? data.write(to: fileURL, options: .atomic)
    }

    func configPath() -> String {
        fileURL.path
    }
}

#if canImport(Combine)
import Combine

@MainActor
final class FocusCompanionViewModel: ObservableObject {
    @Published var config: FocusConfig
    @Published var availablePackages: [String] = []
    @Published var deviceConnected = false
    @Published var statusMessage: String = ""

    private let store = FocusConfigStore()
    private let sync = ConfigSyncService()
    private let adb = ADBClient()
    private let unlockService = EmergencyUnlockService()

    init() {
        config = store.load()
    }

    func refreshDevice() {
        deviceConnected = adb.isDeviceConnected()
        availablePackages = deviceConnected ? adb.listPackages() : []
        statusMessage = deviceConnected ? "Device connected" : "No device detected"
    }

    func saveConfig() {
        config.lastUpdatedAt = ISO8601DateFormatter().string(from: Date())
        store.save(config)
        statusMessage = "Config saved"
    }

    func pushConfig() {
        saveConfig()
        let success = sync.pushConfig(store.configPath())
        statusMessage = success ? "Config pushed to device" : "Failed to push config"
    }

    func pullConfig() {
        let tempPath = FileManager.default.temporaryDirectory.appendingPathComponent("focus_state_v1.json").path
        let success = sync.readBackState(to: tempPath)
        guard success, let data = try? Data(contentsOf: URL(fileURLWithPath: tempPath)),
              let pulled = try? JSONDecoder().decode(FocusConfig.self, from: data) else {
            statusMessage = "Failed to pull device state"
            return
        }
        config = pulled
        saveConfig()
        statusMessage = "Device state loaded"
    }

    func trainQrCodes() {
        let success = adb.startQrTraining()
        statusMessage = success ? "Training started on device" : "Failed to start training"
    }

    func sendHandshake() {
        let success = unlockService.requestUnlock()
        statusMessage = success ? "ADB handshake sent" : "Failed to send handshake"
    }
}
#endif

extension FocusConfig {
    static func defaultConfig() -> FocusConfig {
        FocusConfig(
            blockedPackages: [],
            schedules: [],
            alarm: AlarmConfig(
                wakeTime: "07:00",
                ringtoneUri: nil,
                startVolumePercent: 10,
                maxVolumePercent: 100,
                rampDurationSeconds: 30,
                vibrationPatternMillis: [0, 500, 250, 500]
            ),
            unlockWindow: nil,
            qrTokens: [],
            smartLight: SmartLightConfig(
                enabled: false,
                provider: "google_home",
                preAlarmMinutes: 15,
                colorTemperatureKelvin: 6500,
                brightnessPercent: 100
            ),
            lastUpdatedAt: ISO8601DateFormatter().string(from: Date()),
            version: 1
        )
    }
}
