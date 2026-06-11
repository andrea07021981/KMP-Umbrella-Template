package com.example.umbrellatemplate.platform.observability.firebase.analytics

import com.example.umbrellatemplate.observability.analytics.AnalyticsPlatform
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSMutableDictionary
import platform.Foundation.NSNumber
import platform.Foundation.NSString
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding
import swiftPMImport.UmbrellaTemplate.platform.observability.firebase.FIRAnalytics

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<AnalyticsPlatform>(),
)
class FirebaseAnalyticsPlatform : AnalyticsPlatform {

    @OptIn(ExperimentalForeignApi::class)
    override fun logEvent(
        name: String,
        params: Map<String, Any>,
    ) {
        val dictionary = params.toAnalyticsNSDictionary()
        FIRAnalytics.logEventWithName(
            name,
            dictionary as Map<Any?, *>?,
        )
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun Map<String, Any>.toAnalyticsNSDictionary(): NSMutableDictionary {
    val dictionary = NSMutableDictionary()
    forEach { (key, value) ->
        val nsKey = key as NSString
        val nsValue = when (value) {
            is String -> value as NSString
            is Int -> NSNumber(int = value)
            is Long -> NSNumber(longLong = value)
            is Double -> NSNumber(double = value)
            is Float -> NSNumber(float = value)
            is Boolean -> NSNumber(bool = value)
            else -> value.toString() as NSString
        }
        dictionary.setObject(nsValue, forKey = nsKey)
    }
    return dictionary
}
