// SPDX-License-Identifier: GPL-3.0-or-later
// SPDX-FileCopyrightText: Copyright © 2026 Uwe Trottmann <uwe@uwetrottmann.com>

package com.battlelancer.seriesguide.util

import retrofit2.Call
import retrofit2.awaitResponse

/**
 * Returns the response body, or null on an unsuccessful response or request failure.
 * A successful response with an empty body also returns null without reporting an error.
 * Cancellation is rethrown by [Errors.logAndReport].
 */
internal suspend fun <T> Call<T>.awaitBodyOrNull(action: String): T? =
    awaitBodyOrNull(action) { this }

/** Creates and executes a call, also handling failures during its creation. */
internal suspend fun <T> awaitBodyOrNull(action: String, createCall: () -> Call<T>): T? {
    try {
        val response = createCall().awaitResponse()
        if (response.isSuccessful) {
            return response.body()
        } else {
            Errors.logAndReport(action, response)
        }
    } catch (e: Exception) {
        Errors.logAndReport(action, e)
    }
    return null
}
