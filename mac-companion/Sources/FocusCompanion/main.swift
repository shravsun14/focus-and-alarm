#if canImport(SwiftUI)
import SwiftUI

struct FocusCompanionApp: App {
    @StateObject private var viewModel = FocusCompanionViewModel()

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(viewModel)
                .frame(minWidth: 900, minHeight: 720)
        }
    }
}

struct ContentView: View {
    @EnvironmentObject private var viewModel: FocusCompanionViewModel

    var body: some View {
        ScrollView {
            VStack(spacing: 20) {
                HeaderView()
                ConnectionSection()
                BlockingSection()
                ScheduleSection()
                AlarmSection()
                UnlockSection()
                SmartLightSection()
                QrTrainingSection()
                SyncSection()
            }
            .padding(24)
        }
        .background(Color.gray.opacity(0.05))
        .onAppear {
            viewModel.refreshDevice()
        }
    }
}

struct HeaderView: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("Focus & Alarm")
                .font(.largeTitle.bold())
            Text("macOS controller for the Android enforcement app")
                .foregroundColor(.secondary)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

struct Card<Content: View>: View {
    let title: String
    let content: Content

    init(_ title: String, @ViewBuilder content: () -> Content) {
        self.title = title
        self.content = content()
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(title)
                .font(.headline)
            content
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(RoundedRectangle(cornerRadius: 16).fill(Color(NSColor.windowBackgroundColor)))
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(Color.gray.opacity(0.1)))
    }
}

struct ConnectionSection: View {
    @EnvironmentObject private var viewModel: FocusCompanionViewModel

    var body: some View {
        Card("Connection") {
            HStack {
                Text(viewModel.deviceConnected ? "Device connected" : "No device connected")
                    .foregroundColor(viewModel.deviceConnected ? .green : .secondary)
                Spacer()
                Button("Refresh") { viewModel.refreshDevice() }
                Button("ADB Handshake") { viewModel.sendHandshake() }
            }
            if !viewModel.statusMessage.isEmpty {
                Text(viewModel.statusMessage)
                    .font(.caption)
                    .foregroundColor(.secondary)
            }
        }
    }
}

struct BlockingSection: View {
    @EnvironmentObject private var viewModel: FocusCompanionViewModel

    var body: some View {
        Card("Blocked apps") {
            if viewModel.availablePackages.isEmpty {
                Text("Connect a device to load packages.")
                    .foregroundColor(.secondary)
            } else {
                LazyVStack(alignment: .leading, spacing: 8) {
                    ForEach(viewModel.availablePackages, id: \.self) { package in
                        Toggle(isOn: Binding(
                            get: { viewModel.config.blockedPackages.contains(package) },
                            set: { selected in
                                if selected {
                                    viewModel.config.blockedPackages.append(package)
                                } else {
                                    viewModel.config.blockedPackages.removeAll { $0 == package }
                                }
                            })
                        ) {
                            Text(package)
                        }
                        .toggleStyle(.switch)
                    }
                }
            }
        }
    }
}

struct ScheduleSection: View {
    @EnvironmentObject private var viewModel: FocusCompanionViewModel
    @State private var newSchedule = ScheduleWindow(timezone: TimeZone.current.identifier, days: [1,2,3,4,5], startLocalTime: "09:00", endLocalTime: "17:00")

    var body: some View {
        Card("Blocking schedules") {
            ForEach(viewModel.config.schedules.indices, id: \.self) { index in
                ScheduleRow(schedule: $viewModel.config.schedules[index])
                Divider()
            }
            Button("Add schedule") {
                viewModel.config.schedules.append(newSchedule)
            }
        }
    }
}

struct ScheduleRow: View {
    @Binding var schedule: ScheduleWindow
    private let formatter: DateFormatter = {
        let df = DateFormatter()
        df.dateFormat = "HH:mm"
        return df
    }()

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            TextField("Timezone", text: $schedule.timezone)
            HStack {
                DatePicker("Start", selection: Binding(
                    get: { formatter.date(from: schedule.startLocalTime) ?? Date() },
                    set: { schedule.startLocalTime = formatter.string(from: $0) }
                ), displayedComponents: .hourAndMinute)
                DatePicker("End", selection: Binding(
                    get: { formatter.date(from: schedule.endLocalTime) ?? Date() },
                    set: { schedule.endLocalTime = formatter.string(from: $0) }
                ), displayedComponents: .hourAndMinute)
            }
            HStack {
                ForEach(1..<8, id: \.self) { day in
                    let selected = schedule.days.contains(day)
                    Button(action: {
                        if selected {
                            schedule.days.removeAll { $0 == day }
                        } else {
                            schedule.days.append(day)
                        }
                    }) {
                        Text(shortDayLabel(day))
                            .padding(.horizontal, 6)
                            .padding(.vertical, 4)
                            .background(RoundedRectangle(cornerRadius: 8).fill(selected ? Color.accentColor : Color.gray.opacity(0.2)))
                            .foregroundColor(selected ? .white : .primary)
                    }
                    .buttonStyle(.plain)
                }
            }
        }
    }

    private func shortDayLabel(_ day: Int) -> String {
        let labels = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"]
        return labels[day - 1]
    }
}

struct AlarmSection: View {
    @EnvironmentObject private var viewModel: FocusCompanionViewModel
    private let formatter: DateFormatter = {
        let df = DateFormatter()
        df.dateFormat = "HH:mm"
        return df
    }()

    var body: some View {
        Card("Alarm") {
            DatePicker("Wake time", selection: Binding(
                get: { formatter.date(from: viewModel.config.alarm.wakeTime) ?? Date() },
                set: { viewModel.config.alarm.wakeTime = formatter.string(from: $0) }
            ), displayedComponents: .hourAndMinute)
            HStack {
                Stepper("Start volume \(viewModel.config.alarm.startVolumePercent)%", value: $viewModel.config.alarm.startVolumePercent, in: 0...100)
                Stepper("Max volume \(viewModel.config.alarm.maxVolumePercent)%", value: $viewModel.config.alarm.maxVolumePercent, in: 1...100)
            }
            Text("Ramp duration: \(viewModel.config.alarm.rampDurationSeconds) seconds")
                .foregroundColor(.secondary)
        }
    }
}

struct UnlockSection: View {
    @EnvironmentObject private var viewModel: FocusCompanionViewModel

    var body: some View {
        Card("Unlock window") {
            Toggle("Enable temporary unlock", isOn: Binding(
                get: { viewModel.config.unlockWindow != nil },
                set: { enabled in
                    viewModel.config.unlockWindow = enabled ? UnlockWindow(durationMinutes: 15) : nil
                })
            )
            if let window = viewModel.config.unlockWindow {
                Stepper("Duration \(window.durationMinutes) min", value: Binding(
                    get: { window.durationMinutes },
                    set: { viewModel.config.unlockWindow?.durationMinutes = $0 }
                ), in: 1...60)
            }
        }
    }
}

struct SmartLightSection: View {
    @EnvironmentObject private var viewModel: FocusCompanionViewModel

    var body: some View {
        Card("Pre-alarm smart light") {
            Toggle("Enable smart light", isOn: Binding(
                get: { viewModel.config.smartLight?.enabled ?? false },
                set: { enabled in
                    if viewModel.config.smartLight == nil {
                        viewModel.config.smartLight = SmartLightConfig(
                            enabled: enabled,
                            provider: "google_home",
                            preAlarmMinutes: 15,
                            colorTemperatureKelvin: 6500,
                            brightnessPercent: 100
                        )
                    } else {
                        viewModel.config.smartLight?.enabled = enabled
                    }
                }
            ))
            Text("Defaults: 6500K, 100% brightness, T-15m")
                .foregroundColor(.secondary)
        }
    }
}

struct QrTrainingSection: View {
    @EnvironmentObject private var viewModel: FocusCompanionViewModel

    var body: some View {
        Card("QR training") {
            Text("Train the two codes on the Android device.")
                .foregroundColor(.secondary)
            HStack {
                Button("Train on device") { viewModel.trainQrCodes() }
                Button("Pull device state") { viewModel.pullConfig() }
            }
            if !viewModel.config.qrTokens.isEmpty {
                Text("Stored tokens: \(viewModel.config.qrTokens.map { String($0.prefix(6)) + "…" }.joined(separator: ", "))")
                    .font(.caption)
            }
        }
    }
}

struct SyncSection: View {
    @EnvironmentObject private var viewModel: FocusCompanionViewModel

    var body: some View {
        Card("Sync") {
            HStack {
                Button("Save config") { viewModel.saveConfig() }
                Button("Push to device") { viewModel.pushConfig() }
            }
            Text("Last updated: \(viewModel.config.lastUpdatedAt)")
                .font(.caption)
                .foregroundColor(.secondary)
        }
    }
}
#else
import Foundation

struct FocusCompanionCLI {
    static func run() {
        print("FocusCompanion requires macOS with SwiftUI for the full UI.")
    }
}
#endif

#if canImport(SwiftUI)
FocusCompanionApp.main()
#else
FocusCompanionCLI.run()
#endif
