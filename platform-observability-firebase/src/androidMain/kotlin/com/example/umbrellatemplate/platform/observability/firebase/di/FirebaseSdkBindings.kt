package com.example.umbrellatemplate.platform.observability.firebase.di

import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.perf.FirebasePerformance
import com.google.firebase.perf.performance
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object FirebaseSdkBindings {

    @Provides
    fun provideFirebaseAnalytics(): FirebaseAnalytics =
        Firebase.analytics

    @Provides
    fun provideFirebaseCrashlytics(): FirebaseCrashlytics =
        Firebase.crashlytics

    @Provides
    fun provideFirebaseRemoteConfig(): FirebaseRemoteConfig =
        Firebase.remoteConfig

    @Provides
    fun provideFirebasePerformance(): FirebasePerformance =
        Firebase.performance
}
