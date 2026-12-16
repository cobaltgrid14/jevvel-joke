package com.sednuzo8.qedcun.presentation.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.sednuzo8.qedcun.core.theme.AccentCrimson
import com.sednuzo8.qedcun.core.theme.BevelHighlight
import com.sednuzo8.qedcun.core.theme.Brass
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceWarm
import com.sednuzo8.qedcun.domain.model.PalaceGrid
import kotlin.math.floor

private val BoardPad = 6.dp
private val BoardBorder = 2.dp
private val BoardMaxWidth = 310.dp

@Composable
fun PalaceBoard(
    state: GameUiState,
    onChamberPress: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val frame = BoardPad + BoardBorder
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val available = minOf(screenWidth - 32.dp, BoardMaxWidth)
    val cellValue = floor((available - frame * 2).value / PalaceGrid.COLS.toFloat())
    val cell = cellValue.dp
    val boardWidth = cell * PalaceGrid.COLS + frame * 2
    val boardHeight = cell * PalaceGrid.ROWS + frame * 2

    val flash by animateFloatAsState(
        targetValue = if (state.flash) 0.55f else 0f,
        animationSpec = tween(durationMillis = 260),
        label = "boardFlash"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PalaceSurfaceWarm,
        border = BorderStroke(BoardBorder, Brass),
        shadowElevation = 16.dp,
        modifier = modifier.size(width = boardWidth, height = boardHeight)
    ) {
        Box {
            Canvas(modifier = Modifier.matchParentSize()) {
                val inset = 11f
                val corners = listOf(
                    Offset(inset, inset),
                    Offset(size.width - inset, inset),
                    Offset(inset, size.height - inset),
                    Offset(size.width - inset, size.height - inset)
                )
                for (point in corners) {
                    drawCircle(color = Brass, radius = 3.4f, center = point)
                    drawCircle(color = BevelHighlight, radius = 1.5f, center = point)
                }
            }
            Box(
                modifier = Modifier
                    .padding(frame)
                    .size(width = cell * PalaceGrid.COLS, height = cell * PalaceGrid.ROWS)
            ) {
                CorridorLayer(
                    state = state,
                    cell = cell,
                    modifier = Modifier.matchParentSize()
                )
                Column {
                    for (line in 0 until PalaceGrid.ROWS) {
                        Row {
                            for (column in 0 until PalaceGrid.COLS) {
                                ChamberTile(
                                    chamber = PalaceGrid.at(column, line),
                                    cell = cell,
                                    state = state,
                                    onPress = onChamberPress
                                )
                            }
                        }
                    }
                }
            }
            if (flash > 0f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(AccentCrimson.copy(alpha = flash))
                )
            }
        }
    }
}
