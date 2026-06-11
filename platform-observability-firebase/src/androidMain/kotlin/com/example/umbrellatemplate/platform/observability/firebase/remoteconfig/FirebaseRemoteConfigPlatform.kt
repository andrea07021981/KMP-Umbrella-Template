package com.example.umbrellatemplate.platform.observability.firebase.remoteconfig

import com.example.umbrellatemplate.observability.remoteconfig.RemoteConfigPlatform
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding
import kotlinx.coroutines.tasks.await

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<RemoteConfigPlatform>(),
)
class FirebaseRemoteConfigPlatform(
    private val remoteConfig: FirebaseRemoteConfig,
) : RemoteConfigPlatform {

    override suspend fun fetchAndActivate() {
        remoteConfig.fetchAndActivate().await()
    }

    override fun getString(key: String): String = remoteConfig.getString(key)

    override fun getBoolean(key: String): Boolean = remoteConfig.getBoolean(key)

    override fun getLong(key: String): Long = remoteConfig.getLong(key)
}
