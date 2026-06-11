package com.example.umbrellatemplate.observability.breadcrumbs

public interface BreadcrumbPlatform {

    public fun leaveBreadcrumb(
        breadcrumb: Breadcrumb
    )
}