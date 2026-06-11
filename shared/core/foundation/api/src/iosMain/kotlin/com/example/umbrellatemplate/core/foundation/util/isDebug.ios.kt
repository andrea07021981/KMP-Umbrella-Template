package com.example.umbrellatemplate.core.foundation.util

import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

@OptIn(ExperimentalNativeApi::class)
public actual val isDebug: Boolean
    get() = Platform.isDebugBinary
