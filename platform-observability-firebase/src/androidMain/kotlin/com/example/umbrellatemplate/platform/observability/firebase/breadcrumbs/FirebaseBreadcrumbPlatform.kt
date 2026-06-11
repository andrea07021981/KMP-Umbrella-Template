package com.example.umbrellatemplate.platform.observability.firebase.breadcrumbs

import com.example.umbrellatemplate.observability.breadcrumbs.Breadcrumb
import com.example.umbrellatemplate.observability.breadcrumbs.BreadcrumbPlatform
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<BreadcrumbPlatform>(),
)
class FirebaseBreadcrumbPlatform(
    private val crashlytics: FirebaseCrashlytics,
) : BreadcrumbPlatform {

    override fun leaveBreadcrumb(breadcrumb: Breadcrumb) {
        val metadata =
            breadcrumb.metadata.entries.joinToString { "${it.key}=${it.value}" }
        crashlytics.log(
            "[${breadcrumb.category}] ${breadcrumb.message} $metadata",
        )
    }
}
