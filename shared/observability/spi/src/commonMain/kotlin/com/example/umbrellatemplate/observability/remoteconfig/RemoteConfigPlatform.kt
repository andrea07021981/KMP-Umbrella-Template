package com.example.umbrellatemplate.observability.remoteconfig

public interface RemoteConfigPlatform {

    public suspend fun fetchAndActivate()

    public fun getString(key: String): String

    public fun getBoolean(key: String): Boolean

    public fun getLong(key: String): Long
}