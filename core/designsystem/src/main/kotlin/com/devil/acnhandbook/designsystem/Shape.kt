package com.devil.acnhandbook.designsystem

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.model.AppDesignStyle
import top.yukonga.miuix.kmp.theme.miuixShape

/** Material 3 shape scale in dp. */
val AcnhShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private class SmoothCornerShape(
    private val shape: Shape,
    private val density: Density,
    corner: CornerSize,
) : CornerBasedShape(corner, corner, corner, corner) {
    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline = shape.createOutline(size, layoutDirection, density)

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): CornerBasedShape =
        if (topStart == this.topStart && topEnd == topStart && bottomEnd == topStart && bottomStart == topStart) {
            this
        } else {
            RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)
        }
}

@Composable
private fun smoothCorner(radius: Dp): CornerBasedShape {
    val shape = miuixShape(radius)
    val density = LocalDensity.current
    return remember(shape, density) { SmoothCornerShape(shape, density, CornerSize(radius)) }
}

@Composable
internal fun rememberMiuixShapes(): Shapes {
    val xs = smoothCorner(6.dp)
    val s = smoothCorner(10.dp)
    val m = smoothCorner(16.dp)
    val l = smoothCorner(20.dp)
    val xl = smoothCorner(28.dp)
    return remember(xs, s, m, l, xl) { Shapes(xs, s, m, l, xl) }
}

/**
 * Returns a style-adaptive rounded corner shape: continuous G2 squircle (`miuixShape`) when
 * [AppDesignStyle.Miuix] is active, and standard circular `RoundedCornerShape` otherwise.
 */
@Composable
fun acnhRoundedShape(cornerRadius: Dp): Shape =
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        miuixShape(cornerRadius)
    } else {
        RoundedCornerShape(cornerRadius)
    }
