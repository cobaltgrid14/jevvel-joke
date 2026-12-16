package com.sednuzo8.qedcun.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceWarm
import com.sednuzo8.qedcun.core.theme.SecondaryGold

@Composable
fun ShiftBanner(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(tween(durationMillis = 260)) { full -> -full } +
            fadeIn(tween(durationMillis = 260)),
        exit = slideOutHorizontally(tween(durationMillis = 260)) { full -> full } +
            fadeOut(tween(durationMillis = 260)),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PalaceSurfaceWarm,
            border = BorderStroke(1.dp, SecondaryGold),
            shadowElevation = 14.dp
        ) {
            Text(
                text = stringResource(R.string.status_shift),
                style = MaterialTheme.typography.titleMedium,
                color = SecondaryGold,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
            )
        }
    }
}
