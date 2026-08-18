package dev.imka.forumsaintek.ui.screens.subforum

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.imka.forumsaintek.domain.model.VoteType
import dev.imka.forumsaintek.ui.components.EmptyStateView
import dev.imka.forumsaintek.ui.components.ErrorView
import dev.imka.forumsaintek.ui.components.ExpressiveTopBar
import dev.imka.forumsaintek.ui.components.LoadingView
import dev.imka.forumsaintek.ui.components.ThreadCard

@Composable
fun SubforumDetailScreen(
    slug: String,
    viewModel: SubforumViewModel,
    onBackClick: () -> Unit,
    onThreadClick: (String) -> Unit
) {
    val uiState by viewModel.detailUiState.collectAsState()

    LaunchedEffect(slug) {
        viewModel.loadSubforumDetail(slug)
    }

    Scaffold(
        topBar = {
            ExpressiveTopBar(
                title = uiState.subforum?.name ?: "s/$slug",
                subtitle = uiState.subforum?.description?.takeIf { it.isNotBlank() } ?: "Diskusi dalam subforum",
                onBackClick = onBackClick
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                LoadingView(
                    message = "Memuat topik s/$slug...",
                    modifier = Modifier.padding(innerPadding)
                )
            }
            uiState.errorMessage != null -> {
                ErrorView(
                    message = uiState.errorMessage ?: "Gagal memuat subforum",
                    onRetry = { viewModel.loadSubforumDetail(slug) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            uiState.threads.isEmpty() -> {
                EmptyStateView(
                    title = "Belum Ada Diskusi",
                    subtitle = "Subforum ini masih sepi. Jadilah pelopor topik pertama!",
                    onAction = { viewModel.loadSubforumDetail(slug) },
                    actionText = "Segarkan",
                    modifier = Modifier.padding(innerPadding)
                )
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    items(
                        items = uiState.threads,
                        key = { it.id }
                    ) { thread ->
                        ThreadCard(
                            thread = thread,
                            onClick = { onThreadClick(thread.id) },
                            onUpvote = { viewModel.voteThreadInSubforum(thread.id, VoteType.UPVOTE, slug) },
                            onDownvote = { viewModel.voteThreadInSubforum(thread.id, VoteType.DOWNVOTE, slug) }
                        )
                    }
                }
            }
        }
    }
}
