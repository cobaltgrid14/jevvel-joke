package com.sednuzo8.qedcun.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.theme.Brass
import com.sednuzo8.qedcun.core.theme.OnGold
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceAlt
import com.sednuzo8.qedcun.core.theme.PrimaryGold
import com.sednuzo8.qedcun.core.theme.TextSecondary
import com.sednuzo8.qedcun.domain.model.Suit

@Composable
fun SuitRibbon(
    activeSuit: Suit?,
    streak: Int,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.height(30.dp)
    ) {
        for (suit in Suit.values()) {
            val active = suit == activeSuit
            val shape = RoundedCornerShape(50)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(shape)
                    .background(if (active) PrimaryGold else PalaceSurfaceAlt)
                    .border(1.dp, Brass, shape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    painter = painterResource(iconFor(suit)),
                    contentDescription = null,
                    tint = if (active) OnGold else TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(labelFor(suit)),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) OnGold else TextSecondary
                )
                if (active && streak > 1) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.suit_streak, streak),
                        style = MaterialTheme.typography.labelSmall,
                        color = OnGold
                    )
                }
            }
        }
    }
}

private fun iconFor(suit: Suit): Int = when (suit) {
    Suit.CROWN -> R.drawable.ic_crown
    Suit.KEY -> R.drawable.ic_key
    Suit.MASK -> R.drawable.ic_mask
}

private fun labelFor(suit: Suit): Int = when (suit) {
    Suit.CROWN -> R.string.suit_crown
    Suit.KEY -> R.string.suit_key
    Suit.MASK -> R.string.suit_mask
}
