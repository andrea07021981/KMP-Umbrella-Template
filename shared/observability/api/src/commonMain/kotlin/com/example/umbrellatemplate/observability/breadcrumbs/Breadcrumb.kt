package com.example.umbrellatemplate.observability.breadcrumbs

public interface Breadcrumb {
    public val category: String

    public val message: String

    public val metadata: Map<String, String>
        get() = emptyMap()
}