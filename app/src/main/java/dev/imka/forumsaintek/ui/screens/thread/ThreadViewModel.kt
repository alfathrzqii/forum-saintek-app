package dev.imka.forumsaintek.ui.screens.thread

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.imka.forumsaintek.data.local.datastore.UserSessionManager
import dev.imka.forumsaintek.data.repository.CommentRepository
import dev.imka.forumsaintek.data.repository.SubforumRepository
import dev.imka.forumsaintek.data.repository.ThreadRepository
import dev.imka.forumsaintek.data.repository.VoteRepository
import dev.imka.forumsaintek.domain.model.Comment
import dev.imka.forumsaintek.domain.model.Subforum
import dev.imka.forumsaintek.domain.model.Thread
import dev.imka.forumsaintek.domain.model.User
import dev.imka.forumsaintek.domain.model.VoteType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ThreadDetailUiState(
    val thread: Thread? = null,
    val comments: List<Comment> = emptyList(),
    val isLoading: Boolean = false,
    val isPostingComment: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
    val replyingToComment: Comment? = null
)

data class CreateThreadUiState(
    val subforums: List<Subforum> = emptyList(),
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val createdThreadId: String? = null,
    val errorMessage: String? = null
)

class ThreadViewModel(
    private val threadRepository: ThreadRepository,
    private val commentRepository: CommentRepository,
    private val subforumRepository: SubforumRepository,
    private val voteRepository: VoteRepository,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    val currentUser: StateFlow<User?> = sessionManager.currentUserFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _detailUiState = MutableStateFlow(ThreadDetailUiState(isLoading = true))
    val detailUiState: StateFlow<ThreadDetailUiState> = _detailUiState.asStateFlow()

    private val _createUiState = MutableStateFlow(CreateThreadUiState())
    val createUiState: StateFlow<CreateThreadUiState> = _createUiState.asStateFlow()

    val subforums: StateFlow<List<Subforum>> = subforumRepository.cachedSubforumsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun loadThreadDetail(threadId: String) {
        viewModelScope.launch {
            _detailUiState.value = _detailUiState.value.copy(isLoading = true, errorMessage = null)
            val result = threadRepository.getThreadDetail(threadId)
            result.fold(
                onSuccess = { (thread, comments) ->
                    _detailUiState.value = ThreadDetailUiState(
                        thread = thread,
                        comments = comments,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _detailUiState.value = _detailUiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal memuat detail thread"
                    )
                }
            )
        }
    }

    fun addComment(threadId: String, content: String, parentId: String? = null) {
        if (content.isBlank()) return

        viewModelScope.launch {
            _detailUiState.value = _detailUiState.value.copy(isPostingComment = true)
            val result = commentRepository.addComment(threadId, content.trim(), parentId)
            result.fold(
                onSuccess = {
                    _detailUiState.value = _detailUiState.value.copy(
                        isPostingComment = false,
                        replyingToComment = null
                    )
                    loadThreadDetail(threadId)
                },
                onFailure = { error ->
                    _detailUiState.value = _detailUiState.value.copy(
                        isPostingComment = false,
                        errorMessage = error.message ?: "Gagal mengirim komentar"
                    )
                }
            )
        }
    }

    fun deleteComment(commentId: String, threadId: String) {
        viewModelScope.launch {
            val result = commentRepository.deleteComment(commentId)
            result.fold(
                onSuccess = {
                    loadThreadDetail(threadId)
                },
                onFailure = { error ->
                    _detailUiState.value = _detailUiState.value.copy(
                        errorMessage = error.message ?: "Gagal menghapus komentar"
                    )
                }
            )
        }
    }

    fun setReplyingTo(comment: Comment?) {
        _detailUiState.value = _detailUiState.value.copy(replyingToComment = comment)
    }

    fun voteThread(threadId: String, type: VoteType) {
        viewModelScope.launch {
            voteRepository.voteThread(threadId, type)
            loadThreadDetail(threadId)
        }
    }

    fun voteComment(commentId: String, type: VoteType, threadId: String) {
        viewModelScope.launch {
            voteRepository.voteComment(commentId, type)
            loadThreadDetail(threadId)
        }
    }

    fun deleteThread(threadId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _detailUiState.value = _detailUiState.value.copy(isDeleting = true)
            val result = threadRepository.deleteThread(threadId)
            result.fold(
                onSuccess = {
                    _detailUiState.value = _detailUiState.value.copy(isDeleting = false)
                    onSuccess()
                },
                onFailure = { error ->
                    _detailUiState.value = _detailUiState.value.copy(
                        isDeleting = false,
                        errorMessage = error.message ?: "Gagal menghapus thread"
                    )
                }
            )
        }
    }

    fun createThread(
        title: String,
        content: String,
        subforumSlug: String,
        isAnonymous: Boolean,
        imageUrl: String? = null
    ) {
        if (title.isBlank() || content.isBlank() || subforumSlug.isBlank()) {
            _createUiState.value = _createUiState.value.copy(errorMessage = "Judul, isi, dan subforum wajib diisi")
            return
        }

        viewModelScope.launch {
            _createUiState.value = _createUiState.value.copy(isLoading = true, errorMessage = null)
            val result = threadRepository.createThread(
                title = title.trim(),
                content = content.trim(),
                subforumSlug = subforumSlug,
                isAnonymous = isAnonymous,
                imageUrl = imageUrl?.takeIf { it.isNotBlank() }
            )
            result.fold(
                onSuccess = { newId ->
                    _createUiState.value = CreateThreadUiState(
                        isSuccess = true,
                        createdThreadId = newId
                    )
                },
                onFailure = { error ->
                    _createUiState.value = _createUiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal membuat thread"
                    )
                }
            )
        }
    }

    fun resetCreateState() {
        _createUiState.value = CreateThreadUiState()
    }

    fun clearError() {
        _detailUiState.value = _detailUiState.value.copy(errorMessage = null)
        _createUiState.value = _createUiState.value.copy(errorMessage = null)
    }
}
