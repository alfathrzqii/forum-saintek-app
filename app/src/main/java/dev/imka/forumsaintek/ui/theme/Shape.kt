package dev.imka.forumsaintek.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val AsymmetricCardShape = RoundedCornerShape(
    topStart = 24.dp,
    topEnd = 8.dp,
    bottomEnd = 24.dp,
    bottomStart = 8.dp
)
