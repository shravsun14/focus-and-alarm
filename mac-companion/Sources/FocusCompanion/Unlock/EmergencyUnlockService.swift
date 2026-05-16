import Foundation

struct EmergencyUnlockService {
    func requestUnlock(adbConnected: Bool, dualScanValidatedByAndroid: Bool) -> Bool {
        return adbConnected && dualScanValidatedByAndroid
    }
}
