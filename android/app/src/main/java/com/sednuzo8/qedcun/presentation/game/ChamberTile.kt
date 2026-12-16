package com.sednuzo8.qedcun.presentation.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.theme.AccentCrimson
import com.sednuzo8.qedcun.core.theme.AccentJade
import com.sednuzo8.qedcun.core.theme.Brass
import com.sednuzo8.qedcun.core.theme.BrassEdge
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceAlt
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceWarm
import com.sednuzo8.qedcun.core.theme.PrimaryGold
import com.sednuzo8.qedcun.core.theme.SecondaryGold
import com.sednuzo8.qedcun.domain.model.Suit

@Composable
fun ChamberTile(
    chamber: Int,
    cell: Dp,
    state: GameUiState,
    onPress: (Int) -> Unit
) {
    val planIndex = state.plan.indexOf(chamber)
    val isThrone = chamber == state.throne
    val isEntry = chamber == state.entry
    val isRefused = chamber == state.refused
    val card = state.cards[chamber]
    val hasGuard = state.guardChambers.contains(chamber)
    val hasJester = state.jester == chamber
    val hasBell = state.bell == chamber
    val choosing = state.phase == GamePhase.CHOOSING_BELL

    val refusalGlow by animateFloatAsState(
        targetValue = if (isRefused) 1f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "chamberRefusal"
    )

    val shape = RoundedCornerShape(10.dp)
    val fill = when {
        isRefused -> AccentCrimson.copy(alpha = 0.22f + 0.2f * refusalGlow)
        isThrone -> PalaceSurfaceWarm
        choosing -> PrimaryGold.copy(alpha = 0.10f)
        else -> PalaceSurfaceAlt
    }
    val edge = when {
        isRefused -> AccentCrimson
        planIndex >= 0 -> AccentJade
        isThrone -> PrimaryGold
        isEntry -> Brass
        else -> BrassEdge
    }
    val edgeWidth = if (planIndex >= 0 || isThrone || isRefused) 2.dp else 1.dp

    Box(
        modifier = Modifier
            .size(cell)
            .clickable(enabled = state.interactive) { onPress(chamber) }
            .padding(4.dp)
            .clip(shape)
            .background(fill)
            .border(edgeWidth, edge, shape),
        contentAlignment = Alignment.Center
    ) {
        if (isThrone) {
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = stringResource(R.string.cd_throne),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(cell * 0.55f)
            )
        }
        if (isEntry && !hasJester) {
            Box(
                modifier = Modifier
                    .size(cell * 0.4f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .background(Brass.copy(alpha = 0.35f))
            )
        }
        if (card != null) {
            Image(
                painter = painterResource(R.drawable.sprite_3),
                contentDescription = stringResource(R.string.cd_sealed_card),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(cell * 0.45f)
            )
            Icon(
                painter = painterResource(suitIcon(card)),
                contentDescription = null,
                tint = SecondaryGold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(3.dp)
                    .size(12.dp)
            )
        }
        if (hasBell) {
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = stringResource(R.string.cd_bell_marker),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .size(cell * 0.34f)
            )
        }
        if (hasGuard) {
            Box(
                modifier = Modifier
                    .size(cell * 0.62f)
                    .clip(RoundedCornerShape(50))
                    .border(1.5.dp, AccentCrimson, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_2),
                    contentDescription = stringResource(R.string.cd_guard),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(cell * 0.52f)
                )
            }
        }
        if (hasJester) {
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.cd_jester),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(cell * 0.6f)
                    .graphicsLayer { scaleX = if (state.facingLeft) -1f else 1f }
            )
        }
        if (planIndex >= 0) {
            Text(
                text = (planIndex + 1).toString(),
                style = MaterialTheme.typography.labelSmall,
                color = AccentJade,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

private fun suitIcon(suit: Suit): Int = when (suit) {
    Suit.CROWN -> R.drawable.ic_crown
    Suit.KEY -> R.drawable.ic_key
    Suit.MASK -> R.drawable.ic_mask
}
