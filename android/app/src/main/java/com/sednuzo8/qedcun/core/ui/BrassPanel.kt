package com.sednuzo8.qedcun.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sednuzo8.qedcun.core.theme.BevelHighlight
import com.sednuzo8.qedcun.core.theme.Brass
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceWarm

@Composable
fun BrassPanel(
    modifier: Modifier = Modifier,
    fill: Color = PalaceSurfaceWarm,
    corner: Dp = 14.dp,
    elevation: Dp = 16.dp,
    rivets: Boolean = true,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(corner),
        color = fill,
        border = BorderStroke(1.dp, Brass),
        shadowElevation = elevation,
        modifier = modifier.fillMaxWidth()
    ) {
        Box {
            Canvas(modifier = Modifier.matchParentSize()) {
                val inset = 10f
                drawLine(
                    color = BevelHighlight,
                    start = Offset(inset * 1.6f, inset * 0.9f),
                    end = Offset(size.width - inset * 1.6f, inset * 0.9f),
                    strokeWidth = 2f
                )
                if (rivets) {
                    val corners = listOf(
                        Offset(inset, inset),
                        Offset(size.width - inset, inset),
                        Offset(inset, size.height - inset),
                        Offset(size.width - inset, size.height - inset)
                    )
                    for (point in corners) {
                        drawCircle(color = Brass, radius = 3.2f, center = point)
                        drawCircle(color = BevelHighlight, radius = 1.4f, center = point)
                    }
                }
            }
            Box(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    }
}
