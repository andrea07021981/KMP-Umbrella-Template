package com.example.umbrellatemplate.platform.observability.noop

import com.example.umbrellatemplate.observability.remoteconfig.RemoteConfig
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<RemoteConfig>(),
)
class NoOpRemoteConfig : RemoteConfig {

    override suspend fun fetchAndActivate() {}

    override fun getString(key: String): String = ""

    override fun getBoolean(key: String): Boolean = false

    override fun getLong(key: String): Long = 0L
}
