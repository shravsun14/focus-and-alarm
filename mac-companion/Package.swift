// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "FocusCompanion",
    platforms: [.macOS(.v12)],
    products: [
        .executable(name: "FocusCompanion", targets: ["FocusCompanion"])
    ],
    targets: [
        .executableTarget(
            name: "FocusCompanion",
            path: "Sources/FocusCompanion"
        )
    ]
)
