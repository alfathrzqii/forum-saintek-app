package dev.imka.forumsaintek.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.imka.forumsaintek.data.repository.SubforumRepository
import dev.imka.forumsaintek.data.repository.ThreadRepository
import dev.imka.forumsaintek.data.repository.VoteRepository
import dev.imka.forumsaintek.domain.model.Subforum
import dev.imka.forumsaintek.domain.model.Thread
import dev.imka.forumsaintek.domain.model.VoteType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val threads: List<Thread> = emptyList(),
    val subforums: List<Subforum> = emptyList(),
    val selectedSubforumSlug: String? = null,
    val searchQuery: String = "",
    val sortBy: String = "newest", // "newest" or "popular"
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

private data class FilterParams(
    val selectedSlug: String? = null,
    val query: String = "",
    val sort: String = "newest"
)

private data class LoadingStatus(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val threadRepository: ThreadRepository,
    private val subforumRepository: SubforumRepository,
    private val voteRepository: VoteRepository
) : ViewModel() {

    private val _selectedSubforumSlug = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _sortBy = MutableStateFlow("newest")
    private val _isLoading = MutableStateFlow(false)
    private val _isRefreshing = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)

    val cachedThreads = threadRepository.getCachedThreadsFlow()
    val cachedSubforums = subforumRepository.cachedSubforumsFlow

    private val filterFlow = combine(
        _selectedSubforumSlug,
        _searchQuery,
        _sortBy
    ) { slug, query, sort ->
        FilterParams(slug, query, sort)
    }

    private val statusFlow = combine(
        _isLoading,
        _isRefreshing,
        _errorMessage
    ) { loading, refreshing, error ->
        LoadingStatus(loading, refreshing, error)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        cachedThreads,
        cachedSubforums,
        filterFlow,
        statusFlow
    ) { threads: List<Thread>, subforums: List<Subforum>, filters: FilterParams, status: LoadingStatus ->
        val filtered = threads.filter { thread ->
            val matchSubforum = filters.selectedSlug == null || thread.subforum?.slug == filters.selectedSlug
            val matchQuery = filters.query.isBlank() ||
                    thread.title.contains(filters.query, ignoreCase = true) ||
                    thread.content.contains(filters.query, ignoreCase = true)
            matchSubforum && matchQuery
        }.let { list ->
            if (filters.sort == "popular") {
                list.sortedByDescending { it.voteCount }
            } else {
                list
            }
        }

        HomeUiState(
            threads = filtered,
            subforums = subforums,
            selectedSubforumSlug = filters.selectedSlug,
            searchQuery = filters.query,
            sortBy = filters.sort,
            isLoading = status.isLoading,
            isRefreshing = status.isRefreshing,
            errorMessage = status.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )

    init {
        refreshFeed()
        fetchSubforums()
    }

    fun refreshFeed() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            val result = threadRepository.refreshThreads(
                subforumSlug = _selectedSubforumSlug.value,
                sort = _sortBy.value,
                search = _searchQuery.value.takeIf { it.isNotBlank() }
            )
            result.onFailure { error ->
                _errorMessage.value = error.message
            }
            _isRefreshing.value = false
            _isLoading.value = false
        }
    }

    fun fetchSubforums() {
        viewModelScope.launch {
            subforumRepository.refreshSubforums()
        }
    }

    fun selectSubforum(slug: String?) {
        _selectedSubforumSlug.value = if (_selectedSubforumSlug.value == slug) null else slug
        refreshFeed()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortBy(sort: String) {
        _sortBy.value = sort
        refreshFeed()
    }

    fun voteThread(threadId: String, type: VoteType) {
        viewModelScope.launch {
            voteRepository.voteThread(threadId, type)
            refreshFeed()
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
