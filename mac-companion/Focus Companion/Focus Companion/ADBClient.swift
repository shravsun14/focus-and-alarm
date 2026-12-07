//
//  ADBClient.swift
//  Focus Companion
//
//

import Foundation

struct ADBResult {
    let output: String
    let exitCode: Int32
}

struct ADBClient {
    @discardableResult
    func run(_ arguments: [String]) -> ADBResult {
        let process = Process()
        process.launchPath = "/usr/bin/env"
        process.arguments = ["adb"] + arguments
        let pipe = Pipe()
        process.standardOutput = pipe
        process.standardError = pipe
        process.launch()
        process.waitUntilExit()
        let data = pipe.fileHandleForReading.readDataToEndOfFile()
        let output = String(data: data, encoding: .utf8) ?? ""
        return ADBResult(output: output, exitCode: process.terminationStatus)
    }

    func isDeviceConnected() -> Bool {
        let result = run(["devices"])
        return result.output
            .split(separator: "\n")
            .dropFirst()
            .contains { $0.contains("\tdevice") }
    }

    func listPackages() -> [String] {
        let result = run(["shell", "pm", "list", "packages"])
        return result.output
            .split(separator: "\n")
            .map { $0.replacingOccurrences(of: "package:", with: "") }
            .filter { !$0.isEmpty }
            .sorted()
    }

    func startQrTraining() -> Bool {
        run(["shell", "am", "start", "-n", "com.focusandalarm/.ui.QrTrainingActivity"]).exitCode == 0
    }

    func broadcastImport() -> Bool {
        run(["shell", "am", "broadcast", "-a", "com.focusandalarm.action.IMPORT_CONFIG"]).exitCode == 0
    }

    func broadcastExport() -> Bool {
        run(["shell", "am", "broadcast", "-a", "com.focusandalarm.action.EXPORT_STATE"]).exitCode == 0
    }

    func broadcastHandshake() -> Bool {
        run(["shell", "am", "broadcast", "-a", "com.focusandalarm.action.ADB_HANDSHAKE"]).exitCode == 0
    }

    func push(local: String, remote: String) -> Bool {
        run(["push", local, remote]).exitCode == 0
    }

    func pull(remote: String, local: String) -> Bool {
        run(["pull", remote, local]).exitCode == 0
    }
}
