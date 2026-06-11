package com.example.umbrellatemplate.core.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class KMPResultTest {

    @Test
    fun testSuccessResult() {
        val expectedData = "Success Data"
        val result = KMPResult.Success(expectedData)

        assertIs<KMPResult.Success<String>>(result)
        assertEquals(expectedData, result.data)
    }

    @Test
    fun testFailureResult() {
        val expectedError = "Error message"
        val result = KMPResult.Failure(expectedError)

        assertIs<KMPResult.Failure<String>>(result)
        assertEquals(expectedError, result.error)
    }

    @Test
    fun testGenericTypeSafety() {
        data class CustomData(val id: Int)
        data class CustomError(val code: Int)

        val success = KMPResult.Success(CustomData(1))
        val failure = KMPResult.Failure(CustomError(404))

        assertEquals(1, success.data.id)
        assertEquals(404, failure.error.code)
    }
}
