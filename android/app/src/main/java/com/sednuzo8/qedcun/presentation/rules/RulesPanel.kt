package com.sednuzo8.qedcun.presentation.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.theme.PalaceBlack
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceWarm
import com.sednuzo8.qedcun.core.theme.PrimaryGold
import com.sednuzo8.qedcun.core.theme.SecondaryGold
import com.sednuzo8.qedcun.core.theme.TextPrimary
import com.sednuzo8.qedcun.core.ui.BrassPanel
import com.sednuzo8.qedcun.core.ui.ScreenBackground
import com.sednuzo8.qedcun.core.ui.SecondaryButton
import com.sednuzo8.qedcun.core.ui.SectionLabel
import com.sednuzo8.qedcun.data.sample.SampleData

@Composable
fun RulesPanel(
    onMenu: () -> Unit
) {
    ScreenBackground(
        overlay = Brush.verticalGradient(
            listOf(
                PalaceBlack.copy(alpha = 0.88f),
                PalaceSurfaceWarm.copy(alpha = 0.92f),
                PalaceBlack.copy(alpha = 0.94f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.headlineMedium,
                color = SecondaryGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            SectionLabel(text = stringResource(R.string.rules_subtitle))
            Spacer(modifier = Modifier.height(12.dp))
            BrassPanel(modifier = Modifier.weight(1f)) {
                Column(verticalArrangement = Arrangement.SpaceEvenly) {
                    for (position in SampleData.ruleLines.indices) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = (position + 1).toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryGold,
                                modifier = Modifier.width(26.dp)
                            )
                            Text(
                                text = stringResource(SampleData.ruleLines[position]),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                icon = R.drawable.icon_home,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
