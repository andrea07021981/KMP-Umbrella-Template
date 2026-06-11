// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_shared_di",
  platforms: [
    .iOS("16.0")
  ],
  products: [
    .library(
      name: "_shared_di",
      type: .none,
      targets: ["_shared_di"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_shared_di",
      dependencies: [
      ]
    )
  ]
)
