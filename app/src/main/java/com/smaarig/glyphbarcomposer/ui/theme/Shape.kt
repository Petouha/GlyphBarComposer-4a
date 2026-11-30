package com.smaarig.glyphbarcomposer.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Design system shapes — see docs/design-system.md (nothing/docs).
 * Rule: no hardcoded RoundedCornerShape(XX.dp) literals in components.
 */
object GbcShapes {
    val Card = RoundedCornerShape(24.dp)
    val Dialog = RoundedCornerShape(28.dp)
    val Button = RoundedCornerShape(26.dp)
    val Field = RoundedCornerShape(12.dp)
    val Row = RoundedCornerShape(20.dp)
    val RowSmall = RoundedCornerShape(10.dp)
    val Chip = RoundedCornerShape(8.dp)
    val Circle = CircleShape
}
