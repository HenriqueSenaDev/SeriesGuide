// SPDX-License-Identifier: GPL-3.0-or-later
// SPDX-FileCopyrightText: Copyright © 2026 Uwe Trottmann <uwe@uwetrottmann.com>

package com.battlelancer.seriesguide.util

import android.content.Context
import androidx.annotation.StringRes
import com.battlelancer.seriesguide.R
import com.uwetrottmann.androidutils.AndroidUtils

/**
 * Selects the message for a failed API request using the current connection state.
 * Call after the request so cached responses can still be used while offline.
 */
internal fun Context.getNetworkErrorMessage(@StringRes serviceNameResId: Int): String =
    if (AndroidUtils.isNetworkConnected(this)) {
        getString(R.string.api_error_generic, getString(serviceNameResId))
    } else {
        getString(R.string.offline)
    }
