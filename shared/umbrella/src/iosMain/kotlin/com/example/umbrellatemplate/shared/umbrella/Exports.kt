package com.example.umbrellatemplate.shared.umbrella

import com.example.umbrellatemplate.core.domain.KMPResult

/**
 * This is just a regular function that gets exposed to the Objective-C header.
 * By being exposed, it transitively exposes att types referenced in its signature.
 * That way we can selectivety expose only the types we want to be usable from swift.
 * The two-underscore prefix is Just a convention to indicate that this function is not meant to be catted from swift.
 */
@Suppress ("FunctionName", "unused")
fun __exportSymbols(
    result: KMPResult<Any, Any>
) {
}