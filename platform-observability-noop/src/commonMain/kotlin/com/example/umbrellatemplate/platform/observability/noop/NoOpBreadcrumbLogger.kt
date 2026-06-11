package com.example.umbrellatemplate.platform.observability.noop

import com.example.umbrellatemplate.observability.breadcrumbs.Breadcrumb
import com.example.umbrellatemplate.observability.breadcrumbs.BreadcrumbLogger
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<BreadcrumbLogger>(),
)
class NoOpBreadcrumbLogger : BreadcrumbLogger {

    override fun leaveBreadcrumb(breadcrumb: Breadcrumb) {}
}
