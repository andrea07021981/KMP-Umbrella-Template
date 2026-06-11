package com.example.umbrellatemplate.observability.remoteconfig

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RemoteConfigTest {

    @Test
    fun testRemoteConfigImplementation() = runTest {
        val remoteConfig = object : RemoteConfig {
            override suspend fun fetchAndActivate() {
                // No-op for test
            }

            override fun getString(key: String): String = "value"
            override fun getBoolean(key: String): Boolean = true
            override fun getLong(key: String): Long = 42L
        }

        remoteConfig.fetchAndActivate()
        assertEquals("value", remoteConfig.getString("key"))
        assertTrue(remoteConfig.getBoolean("bool_key"))
        assertEquals(42L, remoteConfig.getLong("long_key"))
    }
}
