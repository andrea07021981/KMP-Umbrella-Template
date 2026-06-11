package com.example.umbrellatemplate.platform.observability.firebase.analytics

import android.os.Bundle
import com.example.umbrellatemplate.observability.analytics.AnalyticsPlatform
import com.google.firebase.analytics.FirebaseAnalytics
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<AnalyticsPlatform>(),
)
class FirebaseAnalyticsPlatform(
    private val firebase: FirebaseAnalytics,
) : AnalyticsPlatform {

    override fun logEvent(
        name: String,
        params: Map<String, Any>,
    ) {
        val bundle = Bundle()
        params.forEach { (key, value) ->
            when (value) {
                is String -> bundle.putString(key, value)
                is Int -> bundle.putInt(key, value)
                is Long -> bundle.putLong(key, value)
                is Double -> bundle.putDouble(key, value)
                is Float -> bundle.putFloat(key, value)
                is Boolean -> bundle.putBoolean(key, value)
                else -> bundle.putString(key, value.toString())
            }
        }
        firebase.logEvent(name, bundle)
    }
}
