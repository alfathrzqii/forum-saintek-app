package dev.imka.forumsaintek.ui.screens.saintekfess

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.imka.forumsaintek.domain.model.VoteType
import dev.imka.forumsaintek.ui.components.EmptyStateView
import dev.imka.forumsaintek.ui.components.ExpressiveTopBar
import dev.imka.forumsaintek.ui.components.ThreadCard
import dev.imka.forumsaintek.ui.screens.home.HomeViewModel

@Composable
fun SaintekfessScreen(
    viewModel: HomeViewModel,
    onThreadClick: (String) -> Unit,
    onSubforumClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val anonymousThreads = uiState.threads.filter { it.isAnonymous || it.subforum?.slug == "saintekfess" }

    Scaffold(
        topBar = {
            ExpressiveTopBar(
                title = "Saintekfess 🎭",
                subtitle = "Ruang curhat & opini anonim mahasiswa Saintek"
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (anonymousThreads.isEmpty()) {
            EmptyStateView(
                title = "Belum Ada Pesan Anonim",
                subtitle = "Punya unek-unek kuliah, info beasiswa, atau cerita kampus? Kirim tanpa nama!",
                icon = Icons.Outlined.Lock,
                onAction = { viewModel.refreshFeed() },
                actionText = "Segarkan",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                items(
                    items = anonymousThreads,
                    key = { it.id }
                ) { thread ->
                    ThreadCard(
                        thread = thread,
                        onClick = { onThreadClick(thread.id) },
                        onUpvote = { viewModel.voteThread(thread.id, VoteType.UPVOTE) },
                        onDownvote = { viewModel.voteThread(thread.id, VoteType.DOWNVOTE) },
                        onSubforumClick = onSubforumClick
                    )
                }
            }
        }
    }
}
