package com.example.umbrellatemplate.core.foundation.util

import java.lang.management.ManagementFactory

public actual val isDebug: Boolean
    get() =
        ManagementFactory.getRuntimeMXBean().inputArguments.any { argument ->
            argument.startsWith("-agentlib:jdwp") ||
                argument.startsWith("-Xrunjdwp") ||
                argument.startsWith("-Xdebug")
        }
