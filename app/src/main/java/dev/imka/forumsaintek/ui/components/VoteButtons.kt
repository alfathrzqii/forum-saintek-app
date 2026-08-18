package dev.imka.forumsaintek.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.imka.forumsaintek.domain.model.VoteType
import dev.imka.forumsaintek.ui.theme.DownvoteBlue
import dev.imka.forumsaintek.ui.theme.UpvoteOrange

@Composable
fun VoteButtons(
    voteCount: Int,
    userVote: VoteType?,
    onUpvote: () -> Unit,
    onDownvote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val upvoteColor by animateColorAsState(
        targetValue = if (userVote == VoteType.UPVOTE) UpvoteOrange else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "upvoteColor"
    )

    val downvoteColor by animateColorAsState(
        targetValue = if (userVote == VoteType.DOWNVOTE) DownvoteBlue else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "downvoteColor"
    )

    val countColor by animateColorAsState(
        targetValue = when (userVote) {
            VoteType.UPVOTE -> UpvoteOrange
            VoteType.DOWNVOTE -> DownvoteBlue
            null -> MaterialTheme.colorScheme.onSurface
        },
        label = "countColor"
    )

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            // Upvote Button
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onUpvote() }
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = if (userVote == VoteType.UPVOTE) Icons.Filled.KeyboardArrowUp else Icons.Outlined.KeyboardArrowUp,
                    contentDescription = "Upvote",
                    tint = upvoteColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Vote Count
            Text(
                text = "$voteCount",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = countColor,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            // Downvote Button
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onDownvote() }
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = if (userVote == VoteType.DOWNVOTE) Icons.Filled.KeyboardArrowDown else Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Downvote",
                    tint = downvoteColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
