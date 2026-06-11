// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "KotlinMultiplatformLinkedPackage",
  platforms: [
    .iOS("16.0")
  ],
  products: [
    .library(
      name: "KotlinMultiplatformLinkedPackage",
      type: .none,
      targets: ["KotlinMultiplatformLinkedPackage"]
    )
  ],
  dependencies: [
    .package(path: "subpackages/_platform-observability-firebase"),
    .package(path: "subpackages/_platform_observability_firebase"),
    .package(path: "subpackages/_shared_di"),
    .package(path: "subpackages/_shared_umbrella")
  ],
  targets: [
    .target(
      name: "KotlinMultiplatformLinkedPackage",
      dependencies: [
        .product(name: "_platform-observability-firebase", package: "_platform-observability-firebase"),
        .product(name: "_platform_observability_firebase", package: "_platform_observability_firebase"),
        .product(name: "_shared_di", package: "_shared_di"),
        .product(name: "_shared_umbrella", package: "_shared_umbrella")
      ]
    )
  ]
)
