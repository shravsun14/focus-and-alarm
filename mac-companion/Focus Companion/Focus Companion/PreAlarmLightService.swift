//
//  PreAlarmLightService.swift
//  Focus Companion
//
//

import Foundation

struct PreAlarmLightService {
    func preAlarmPayload() -> [String: Any] {
        [
            "preAlarmMinutes": 15,
            "colorTemperatureKelvin": 6500,
            "brightnessPercent": 100
        ]
    }
}
