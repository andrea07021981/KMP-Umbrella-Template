package com.example.umbrellatemplate.platform.observability.firebase.remoteconfig

import com.example.umbrellatemplate.observability.remoteconfig.RemoteConfigPlatform
import kotlin.coroutines.resume
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding
import swiftPMImport.UmbrellaTemplate.platform.observability.firebase.FIRRemoteConfig

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<RemoteConfigPlatform>(),
)
class FirebaseRemoteConfigPlatform : RemoteConfigPlatform {

    @OptIn(ExperimentalForeignApi::class)
    private val remoteConfig = FIRRemoteConfig.remoteConfig()

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun fetchAndActivate() {
        suspendCancellableCoroutine { continuation ->
            remoteConfig.fetchAndActivateWithCompletionHandler { _, _ ->
                continuation.resume(Unit)
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun getString(key: String): String =
        remoteConfig.configValueForKey(key).stringValue ?: ""

    @OptIn(ExperimentalForeignApi::class)
    override fun getBoolean(key: String): Boolean =
        remoteConfig.configValueForKey(key).boolValue

    @OptIn(ExperimentalForeignApi::class)
    override fun getLong(key: String): Long =
        remoteConfig.configValueForKey(key).numberValue.longLongValue
}
