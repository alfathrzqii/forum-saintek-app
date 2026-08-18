package dev.imka.forumsaintek.ui.screens.subforum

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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SubforumDetailUiState(
    val subforum: Subforum? = null,
    val threads: List<Thread> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SubforumViewModel(
    private val subforumRepository: SubforumRepository,
    private val threadRepository: ThreadRepository,
    private val voteRepository: VoteRepository
) : ViewModel() {

    val subforums: StateFlow<List<Subforum>> = subforumRepository.cachedSubforumsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _detailUiState = MutableStateFlow(SubforumDetailUiState(isLoading = true))
    val detailUiState: StateFlow<SubforumDetailUiState> = _detailUiState.asStateFlow()

    init {
        refreshSubforums()
    }

    fun refreshSubforums() {
        viewModelScope.launch {
            subforumRepository.refreshSubforums()
        }
    }

    fun loadSubforumDetail(slug: String) {
        viewModelScope.launch {
            _detailUiState.value = _detailUiState.value.copy(isLoading = true, errorMessage = null)
            val subforumResult = subforumRepository.getSubforumBySlug(slug)
            val threadsResult = threadRepository.refreshThreads(subforumSlug = slug)

            if (subforumResult.isSuccess) {
                val subforum = subforumResult.getOrNull()
                val threads = threadsResult.getOrDefault(emptyList())
                _detailUiState.value = SubforumDetailUiState(
                    subforum = subforum,
                    threads = threads,
                    isLoading = false
                )
            } else {
                _detailUiState.value = SubforumDetailUiState(
                    isLoading = false,
                    errorMessage = subforumResult.exceptionOrNull()?.message ?: "Gagal memuat subforum"
                )
            }
        }
    }

    fun voteThreadInSubforum(threadId: String, type: VoteType, currentSlug: String) {
        viewModelScope.launch {
            voteRepository.voteThread(threadId, type)
            loadSubforumDetail(currentSlug)
        }
    }
}
