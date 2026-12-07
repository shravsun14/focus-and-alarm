//
//  Models.swift
//  Focus Companion
//
//

import Foundation

struct FocusConfig: Codable {
    var blockedPackages: [String]
    var schedules: [ScheduleWindow]
    var alarm: AlarmConfig
    var unlockWindow: UnlockWindow?
    var qrTokens: [String]
    var smartLight: SmartLightConfig?
    var lastUpdatedAt: String
    var version: Int
}

struct ScheduleWindow: Codable {
    var timezone: String
    var days: [Int]
    var startLocalTime: String
    var endLocalTime: String
}

struct AlarmConfig: Codable {
    var wakeTime: String
    var ringtoneUri: String?
    var startVolumePercent: Int
    var maxVolumePercent: Int
    var rampDurationSeconds: Int
    var vibrationPatternMillis: [Int]

    enum CodingKeys: String, CodingKey {
        case wakeTime
        case ringtoneUri
        case startVolumePercent
        case maxVolumePercent
        case rampDurationSeconds
        case vibrationPatternMillis
    }
}

struct UnlockWindow: Codable {
    var durationMinutes: Int
}

struct SmartLightConfig: Codable {
    var enabled: Bool
    var provider: String
    var preAlarmMinutes: Int
    var colorTemperatureKelvin: Int
    var brightnessPercent: Int
}
