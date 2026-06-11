package com.example.umbrellatemplate.observability.breadcrumbs

public interface BreadcrumbLogger {

    public fun leaveBreadcrumb(
        breadcrumb: Breadcrumb
    )
}