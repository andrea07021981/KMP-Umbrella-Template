// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_platform-observability-firebase",
  platforms: [
    .iOS("16.0")
  ],
  products: [
    .library(
      name: "_platform-observability-firebase",
      type: .none,
      targets: ["_platform-observability-firebase"]
    )
  ],
  dependencies: [
    .package(
      url: "https://github.com/firebase/firebase-ios-sdk.git",
      from: "12.13.0"
    )
  ],
  targets: [
    .target(
      name: "_platform-observability-firebase",
      dependencies: [
        .product(
          name: "FirebaseAnalytics",
          package: "firebase-ios-sdk"
        ),
        .product(
          name: "FirebaseCrashlytics",
          package: "firebase-ios-sdk"
        ),
        .product(
          name: "FirebaseRemoteConfig",
          package: "firebase-ios-sdk"
        ),
        .product(
          name: "FirebasePerformance",
          package: "firebase-ios-sdk"
        ),
        .product(
          name: "FirebaseCore",
          package: "firebase-ios-sdk"
        ),
        .product(
          name: "FirebaseInstallations",
          package: "firebase-ios-sdk"
        )
      ]
    )
  ]
)
