package com.example.umbrellatemplate.observability.remoteconfig

import com.example.umbrellatemplate.observability.performance.PerformanceTrace
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<RemoteConfig>()
)
class DefaultRemoteConfig(
    private val platform: RemoteConfigPlatform
) : RemoteConfig {

    override suspend fun fetchAndActivate() {
        platform.fetchAndActivate()
    }

    override fun getString(
        key: String
    ): String =
        platform.getString(key)

    override fun getBoolean(
        key: String
    ): Boolean =
        platform.getBoolean(key)

    override fun getLong(
        key: String
    ): Long =
        platform.getLong(key)
}