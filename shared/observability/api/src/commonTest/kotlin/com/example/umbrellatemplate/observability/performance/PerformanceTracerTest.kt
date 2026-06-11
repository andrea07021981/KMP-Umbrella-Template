package com.example.umbrellatemplate.observability.performance

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PerformanceTracerTest {

    @Test
    fun testPerformanceTracerImplementation() {
        var traceStopped = false
        val attributes = mutableMapOf<String, String>()

        val tracer = object : PerformanceTracer {
            override fun startTrace(name: String): PerformanceTrace {
                return object : PerformanceTrace {
                    override fun putAttribute(key: String, value: String) {
                        attributes[key] = value
                    }
                    override fun stop() {
                        traceStopped = true
                    }
                }
            }
        }

        val trace = tracer.startTrace("test_trace")
        trace.putAttribute("attr1", "val1")
        trace.stop()

        assertEquals("val1", attributes["attr1"])
        assertTrue(traceStopped)
    }
}
