// SPDX-License-Identifier: GPL-3.0-or-later
// SPDX-FileCopyrightText: Copyright © 2026 Uwe Trottmann <uwe@uwetrottmann.com>

package com.battlelancer.seriesguide.lists

import com.uwetrottmann.seriesguide.backend.lists.model.SgList
import com.uwetrottmann.seriesguide.backend.lists.model.SgListItem

/** Creates the Cloud payload used to add or remove one item from a list. */
internal fun buildCloudListWithItem(listId: String, listItemId: String): SgList =
    SgList().apply {
        this.listId = listId
        listItems = listOf(SgListItem().apply {
            this.listItemId = listItemId
        })
    }
