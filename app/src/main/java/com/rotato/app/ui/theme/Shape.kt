package com.rotato.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Fresh Meadow shape tokens:
 * - Cards: 28 dp
 * - Stat tiles: 22 dp
 * - List rows: 18 dp
 * - Pills and buttons: 999 dp (CircleShape)
 */
object RotatoRadii {
    val Card = RoundedCornerShape(28.dp)
    val StatTile = RoundedCornerShape(22.dp)
    val ListRow = RoundedCornerShape(18.dp)
    val Pill = CircleShape
}

object RotatoSpacing {
    val ScreenHorizontal = 22.dp
    val CardGap = 12.dp
    val SectionGap = 20.dp
    val Grid = 4.dp
    val MinTouchTarget = 48.dp
}

val RotatoShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RotatoRadii.ListRow,
    medium = RotatoRadii.StatTile,
    large = RotatoRadii.Card,
    extraLarge = RoundedCornerShape(32.dp)
)
