package com.example.umbrellatemplate.core.domain

public sealed class KMPResult<out Data : Any, out ErrorData : Any> {
    public data class Success<out Data : Any>(val data: Data) : KMPResult<Data, Nothing>()
    public data class Failure<out ErrorData : Any>(val error: ErrorData) : KMPResult<Nothing, ErrorData>()
}