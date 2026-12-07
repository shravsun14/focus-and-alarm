//
//  Focus_CompanionApp.swift
//  Focus Companion
//
//

import SwiftUI

@main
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
