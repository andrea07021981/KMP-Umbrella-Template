package com.example.umbrellatemplate.observability.breadcrumbs

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BreadcrumbTest {

    @Test
    fun testBreadcrumbDefaultMetadata() {
        val breadcrumb = object : Breadcrumb {
            override val category: String = "ui"
            override val message: String = "button_click"
        }

        assertEquals("ui", breadcrumb.category)
        assertEquals("button_click", breadcrumb.message)
        assertTrue(breadcrumb.metadata.isEmpty(), "Default metadata should be empty")
    }

    @Test
    fun testBreadcrumbWithCustomMetadata() {
        val breadcrumb = object : Breadcrumb {
            override val category: String = "network"
            override val message: String = "api_request"
            override val metadata: Map<String, String> = mapOf("url" to "https://example.com")
        }

        assertEquals("https://example.com", breadcrumb.metadata["url"])
    }
}
