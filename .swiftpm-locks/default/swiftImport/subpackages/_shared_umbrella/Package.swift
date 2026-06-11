// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_shared_umbrella",
  platforms: [
    .iOS("16.0")
  ],
  products: [
    .library(
      name: "_shared_umbrella",
      type: .none,
      targets: ["_shared_umbrella"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_shared_umbrella",
      dependencies: [
      ]
    )
  ]
)
