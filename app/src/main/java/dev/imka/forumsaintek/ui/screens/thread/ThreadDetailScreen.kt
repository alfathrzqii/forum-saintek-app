package dev.imka.forumsaintek.ui.screens.thread

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import dev.imka.forumsaintek.domain.model.VoteType
import dev.imka.forumsaintek.ui.components.EmptyStateView
import dev.imka.forumsaintek.ui.components.ErrorView
import dev.imka.forumsaintek.ui.components.LoadingView
import dev.imka.forumsaintek.ui.components.VoteButtons
import dev.imka.forumsaintek.ui.theme.AnonymousPurple
import dev.imka.forumsaintek.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadDetailScreen(
    threadId: String,
    viewModel: ThreadViewModel,
    onBackClick: () -> Unit,
    onSubforumClick: (String) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.detailUiState.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var commentInput by remember { mutableStateOf("") }
    var showDeleteThreadDialog by remember { mutableStateOf(false) }
    var showImageModal by remember { mutableStateOf(false) }

    val canDeleteThread = currentUser != null && uiState.thread != null && (
            currentUser!!.id == uiState.thread!!.author?.id ||
                    currentUser!!.role == "ADMIN" ||
                    currentUser!!.role == "MODERATOR"
            )

    LaunchedEffect(threadId) {
        viewModel.loadThreadDetail(threadId)
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearError()
        }
    }

    // Delete Thread Dialog Confirmation
    if (showDeleteThreadDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteThreadDialog = false },
            title = { Text("Hapus Thread") },
            text = { Text("Apakah Anda yakin ingin menghapus thread ini? Seluruh komentar di dalamnya juga akan terhapus.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteThreadDialog = false
                        viewModel.deleteThread(threadId) {
                            onBackClick()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteThreadDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Fullscreen Image Dialog
    if (showImageModal && !uiState.thread?.imageUrl.isNullOrBlank()) {
        Dialog(
            onDismissRequest = { showImageModal = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.9f))
            ) {
                AsyncImage(
                    model = uiState.thread!!.imageUrl,
                    contentDescription = "Full image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = { showImageModal = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = uiState.thread?.subforum?.let { "s/${it.slug}" } ?: "Detail Thread",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    // Share Button
                    uiState.thread?.let { thread ->
                        IconButton(onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, thread.title)
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${thread.title}\n\n${thread.content}\n\nDibagikan dari Forum SAINTEK App"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Thread"))
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Bagikan",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Delete Button
                    if (canDeleteThread) {
                        IconButton(onClick = { showDeleteThreadDialog = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Hapus Thread",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            // Comment input bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 6.dp,
                modifier = Modifier.imePadding()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Replying to badge
                    uiState.replyingToComment?.let { replyingTo ->
                        val targetAuthor = replyingTo.author?.fullName ?: replyingTo.author?.username ?: "Komentar"
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Membalas $targetAuthor: \"${replyingTo.content.take(30)}...\"",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                            IconButton(
                                onClick = { viewModel.setReplyingTo(null) },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Cancel reply",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = commentInput,
                            onValueChange = { commentInput = it },
                            placeholder = { Text("Tulis komentar...") },
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent
                            ),
                            maxLines = 4,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                if (commentInput.isNotBlank()) {
                                    viewModel.addComment(
                                        threadId = threadId,
                                        content = commentInput,
                                        parentId = uiState.replyingToComment?.id
                                    )
                                    commentInput = ""
                                }
                            },
                            enabled = !uiState.isPostingComment && commentInput.isNotBlank(),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (commentInput.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                .size(44.dp)
                        ) {
                            if (uiState.isPostingComment) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                    tint = if (commentInput.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                LoadingView(
                    message = "Memuat postingan & komentar...",
                    modifier = Modifier.padding(innerPadding)
                )
            }
            uiState.errorMessage != null && uiState.thread == null -> {
                ErrorView(
                    message = uiState.errorMessage ?: "Thread tidak ditemukan",
                    onRetry = { viewModel.loadThreadDetail(threadId) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            uiState.thread != null -> {
                val thread = uiState.thread!!
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = innerPadding.calculateTopPadding() + 8.dp,
                        bottom = innerPadding.calculateBottomPadding() + 16.dp
                    ),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Thread Header Section
                    item {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (thread.isAnonymous) {
                                        Surface(
                                            shape = CircleShape,
                                            color = AnonymousPurple.copy(alpha = 0.15f),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Lock,
                                                    contentDescription = null,
                                                    tint = AnonymousPurple,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Anonim (Saintekfess)",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = AnonymousPurple
                                            )
                                            Text(
                                                text = TimeUtils.toFormattedDate(thread.createdAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    } else {
                                        val authorName = thread.author?.fullName?.takeIf { it.isNotBlank() }
                                            ?: thread.author?.username ?: "Mahasiswa"
                                        val prodi = thread.author?.prodi?.takeIf { it.isNotBlank() } ?: "SAINTEK"

                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Face,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = authorName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "$prodi • ${TimeUtils.toFormattedDate(thread.createdAt)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                thread.subforum?.let { subforum ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onSubforumClick(subforum.slug) }
                                    ) {
                                        Text(
                                            text = "s/${subforum.slug}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Thread Title
                            Text(
                                text = thread.title,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Thread Content
                            Text(
                                text = thread.content,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (!thread.imageUrl.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                AsyncImage(
                                    model = thread.imageUrl,
                                    contentDescription = "Thread Image (Tap untuk melihat penuh)",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { showImageModal = true }
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Voting Bar
                            VoteButtons(
                                voteCount = thread.voteCount,
                                userVote = thread.userVote,
                                onUpvote = { viewModel.voteThread(thread.id, VoteType.UPVOTE) },
                                onDownvote = { viewModel.voteThread(thread.id, VoteType.DOWNVOTE) }
                            )

                            Spacer(modifier = Modifier.height(20.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(16.dp))

                            // Comments Section Header
                            Text(
                                text = "Komentar (${uiState.comments.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    // Comments List
                    if (uiState.comments.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "Belum Ada Komentar",
                                subtitle = "Tulis tanggapan atau opini Anda pertama kali di bawah ini!",
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        }
                    } else {
                        items(
                            items = uiState.comments,
                            key = { it.id }
                        ) { comment ->
                            CommentTreeItem(
                                comment = comment,
                                currentUser = currentUser,
                                depth = 0,
                                onReplyClick = { target -> viewModel.setReplyingTo(target) },
                                onDeleteClick = { target -> viewModel.deleteComment(target.id, threadId) },
                                onUpvote = { id -> viewModel.voteComment(id, VoteType.UPVOTE, threadId) },
                                onDownvote = { id -> viewModel.voteComment(id, VoteType.DOWNVOTE, threadId) },
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
