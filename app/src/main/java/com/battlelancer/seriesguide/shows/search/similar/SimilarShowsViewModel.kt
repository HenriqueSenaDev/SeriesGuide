// Copyright 2023 Uwe Trottmann
// SPDX-License-Identifier: GPL-3.0-or-later

package com.battlelancer.seriesguide.shows.search.similar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.battlelancer.seriesguide.R
import com.battlelancer.seriesguide.SgApp
import com.battlelancer.seriesguide.shows.ShowsSettings
import com.battlelancer.seriesguide.shows.search.discover.SearchResult
import com.battlelancer.seriesguide.shows.search.discover.TmdbSearchResultMapper
import com.battlelancer.seriesguide.util.awaitBodyOrNull
import com.battlelancer.seriesguide.util.getNetworkErrorMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Loads similar shows from TMDB and maps the results to standard search results.
 */
class SimilarShowsViewModel(
    application: Application,
    showTmdbId: Int
) : AndroidViewModel(application) {

    val resultLiveData = MutableLiveData<Result>()

    init {
        loadSimilarShows(showTmdbId)
    }

    fun loadSimilarShows(showTmdbId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()

            // Get similar shows.
            val languageCode = ShowsSettings.getShowsSearchLanguage(getApplication())
            val page = awaitBodyOrNull("get similar shows") {
                SgApp.getServicesComponent(getApplication()).tmdb()
                    .tvService()
                    .recommendations(showTmdbId, null, languageCode)
            }

            val results = if (page?.results == null) {
                postFailedResult()
                return@launch
            } else {
                page.results
            }

            val searchResults = TmdbSearchResultMapper(context, languageCode)
                .mapToSearchResults(results)
            postSuccessfulResult(searchResults)
        }
    }

    private fun postFailedResult() {
        val context = getApplication<Application>()
        val message = context.getNetworkErrorMessage(R.string.tmdb)
        resultLiveData.postValue(Result(message, null))
    }

    private fun postSuccessfulResult(results: List<SearchResult>) {
        resultLiveData.postValue(
            Result(
                getApplication<Application>().getString(R.string.empty_no_results),
                results
            )
        )
    }

    fun setStateForTmdbId(showTmdbId: Int, newState: Int) {
        val results = resultLiveData.value?.results ?: return
        viewModelScope.launch(Dispatchers.IO) {
            // Make a copy (otherwise will modify the item instances used by the adapter).
            val modifiedResults = results.map {
                it.copy().apply {
                    setStateIfMatches(showTmdbId, newState)
                }
            }
            // Set as new value.
            postSuccessfulResult(modifiedResults)
        }
    }

    fun setAllPendingNotAdded() {
        val results = resultLiveData.value?.results ?: return
        viewModelScope.launch(Dispatchers.IO) {
            // Make a copy (otherwise will modify the item instances used by the adapter).
            val modifiedResults = results.map {
                it.copy().apply {
                    resetPendingAdd()
                }
            }
            // Set as new value.
            postSuccessfulResult(modifiedResults)
        }
    }

    data class Result(
        val emptyMessage: String,
        val results: List<SearchResult>?
    )

}
