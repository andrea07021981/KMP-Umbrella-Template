package com.example.umbrellatemplate.observability.breadcrumbs

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<BreadcrumbLogger>()
)
class DefaultBreadcrumbLogger(
    private val platform: BreadcrumbPlatform
) : BreadcrumbLogger {

    override fun leaveBreadcrumb(
        breadcrumb: Breadcrumb
    ) {
        platform.leaveBreadcrumb(
            breadcrumb,
        )
    }
}