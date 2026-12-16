package com.sednuzo8.qedcun.presentation.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import com.sednuzo8.qedcun.core.theme.AccentCrimson
import com.sednuzo8.qedcun.core.theme.AccentJade
import com.sednuzo8.qedcun.core.theme.CorridorBrass
import com.sednuzo8.qedcun.core.theme.PrimaryGold
import com.sednuzo8.qedcun.core.theme.SealedRed
import com.sednuzo8.qedcun.domain.model.CorridorState
import com.sednuzo8.qedcun.domain.model.PalaceGrid

@Composable
fun CorridorLayer(
    state: GameUiState,
    cell: Dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val unit = cell.toPx()
        val half = unit / 2f
        val reach = unit * 0.11f

        fun centre(chamber: Int): Offset = Offset(
            PalaceGrid.col(chamber) * unit + half,
            PalaceGrid.row(chamber) * unit + half
        )

        for (path in state.patrols) {
            for (position in 0 until path.size - 1) {
                drawLine(
                    color = AccentCrimson.copy(alpha = 0.27f),
                    start = centre(path[position]),
                    end = centre(path[position + 1]),
                    strokeWidth = unit * 0.035f,
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(unit * 0.08f, unit * 0.08f)
                    )
                )
            }
        }

        for (entry in state.corridors) {
            val edge = entry.key
            val corridor = entry.value
            val ends = PalaceGrid.endpoints(edge)
            val low = centre(ends.first)
            val high = centre(ends.second)
            val mid = Offset((low.x + high.x) / 2f, (low.y + high.y) / 2f)
            val horizontal = PalaceGrid.horizontal(edge)
            val start = if (horizontal) {
                Offset(mid.x - reach, mid.y)
            } else {
                Offset(mid.x, mid.y - reach)
            }
            val finish = if (horizontal) {
                Offset(mid.x + reach, mid.y)
            } else {
                Offset(mid.x, mid.y + reach)
            }
            when (corridor) {
                CorridorState.OPEN -> drawLine(
                    color = CorridorBrass,
                    start = start,
                    end = finish,
                    strokeWidth = unit * 0.05f,
                    cap = StrokeCap.Round
                )

                CorridorState.SEALED -> {
                    drawLine(
                        color = SealedRed,
                        start = start,
                        end = finish,
                        strokeWidth = unit * 0.07f,
                        cap = StrokeCap.Butt
                    )
                    drawCircle(color = SealedRed, radius = unit * 0.035f, center = start)
                    drawCircle(color = SealedRed, radius = unit * 0.035f, center = finish)
                }

                CorridorState.ONE_WAY_FORWARD -> {
                    drawLine(
                        color = CorridorBrass,
                        start = start,
                        end = finish,
                        strokeWidth = unit * 0.05f,
                        cap = StrokeCap.Round
                    )
                    drawChevron(mid, unit, horizontal, true)
                }

                CorridorState.ONE_WAY_BACK -> {
                    drawLine(
                        color = CorridorBrass,
                        start = start,
                        end = finish,
                        strokeWidth = unit * 0.05f,
                        cap = StrokeCap.Round
                    )
                    drawChevron(mid, unit, horizontal, false)
                }
            }
            if (state.pips.contains(edge)) {
                drawCircle(
                    color = PrimaryGold.copy(alpha = 0.6f),
                    radius = unit * 0.045f,
                    center = mid
                )
            }
        }

        val routeNodes = listOf(state.jester) + state.plan
        for (position in 0 until routeNodes.size - 1) {
            drawLine(
                color = AccentJade,
                start = centre(routeNodes[position]),
                end = centre(routeNodes[position + 1]),
                strokeWidth = unit * 0.065f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawChevron(
    mid: Offset,
    unit: Float,
    horizontal: Boolean,
    forward: Boolean
) {
    val tip = unit * 0.075f
    val wing = unit * 0.055f
    val direction = if (forward) 1f else -1f
    val path = Path()
    if (horizontal) {
        path.moveTo(mid.x + tip * direction, mid.y)
        path.lineTo(mid.x - tip * direction * 0.2f, mid.y - wing)
        path.lineTo(mid.x - tip * direction * 0.2f, mid.y + wing)
    } else {
        path.moveTo(mid.x, mid.y + tip * direction)
        path.lineTo(mid.x - wing, mid.y - tip * direction * 0.2f)
        path.lineTo(mid.x + wing, mid.y - tip * direction * 0.2f)
    }
    path.close()
    drawPath(path = path, color = PrimaryGold)
}
