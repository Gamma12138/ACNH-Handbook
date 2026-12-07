package com.devil.acnhandbook.designsystem

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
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

/**
 * HyperOS / Miuix continuous G2 squircle shape scale backed by `miuixShape`.
 */
@Composable
internal fun rememberMiuixShapes(): Shapes {
    val xs = (miuixShape(6.dp) as? CornerBasedShape) ?: RoundedCornerShape(6.dp)
    val s = (miuixShape(10.dp) as? CornerBasedShape) ?: RoundedCornerShape(10.dp)
    val m = (miuixShape(16.dp) as? CornerBasedShape) ?: RoundedCornerShape(16.dp)
    val l = (miuixShape(20.dp) as? CornerBasedShape) ?: RoundedCornerShape(20.dp)
    val xl = (miuixShape(28.dp) as? CornerBasedShape) ?: RoundedCornerShape(28.dp)
    return remember(xs, s, m, l, xl) {
        Shapes(
            extraSmall = xs,
            small = s,
            medium = m,
            large = l,
            extraLarge = xl,
        )
    }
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
