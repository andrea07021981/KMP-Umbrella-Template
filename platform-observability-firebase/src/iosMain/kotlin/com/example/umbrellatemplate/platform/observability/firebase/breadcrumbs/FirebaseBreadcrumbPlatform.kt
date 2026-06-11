package com.example.umbrellatemplate.platform.observability.firebase.breadcrumbs

import com.example.umbrellatemplate.observability.breadcrumbs.Breadcrumb
import com.example.umbrellatemplate.observability.breadcrumbs.BreadcrumbPlatform
import kotlinx.cinterop.ExperimentalForeignApi
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding
import swiftPMImport.UmbrellaTemplate.platform.observability.firebase.FIRCrashlytics

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<BreadcrumbPlatform>(),
)
class FirebaseBreadcrumbPlatform : BreadcrumbPlatform {

    @OptIn(ExperimentalForeignApi::class)
    private val crashlytics = FIRCrashlytics.crashlytics()

    @OptIn(ExperimentalForeignApi::class)
    override fun leaveBreadcrumb(breadcrumb: Breadcrumb) {
        crashlytics.log(
            "[${breadcrumb.category}] ${breadcrumb.message}",
        )
    }
}
