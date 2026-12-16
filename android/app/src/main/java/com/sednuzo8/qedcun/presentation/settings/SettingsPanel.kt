package com.sednuzo8.qedcun.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sednuzo8.qedcun.R
import com.sednuzo8.qedcun.core.di.ServiceLocator
import com.sednuzo8.qedcun.core.theme.Brass
import com.sednuzo8.qedcun.core.theme.BrassEdge
import com.sednuzo8.qedcun.core.theme.OnGold
import com.sednuzo8.qedcun.core.theme.PalaceBlack
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceAlt
import com.sednuzo8.qedcun.core.theme.PalaceSurfaceWarm
import com.sednuzo8.qedcun.core.theme.PrimaryGold
import com.sednuzo8.qedcun.core.theme.SecondaryGold
import com.sednuzo8.qedcun.core.theme.TextMuted
import com.sednuzo8.qedcun.core.theme.TextPrimary
import com.sednuzo8.qedcun.core.theme.TextSecondary
import com.sednuzo8.qedcun.core.ui.BrassPanel
import com.sednuzo8.qedcun.core.ui.ScreenBackground
import com.sednuzo8.qedcun.core.ui.SecondaryButton
import com.sednuzo8.qedcun.core.ui.SectionLabel

@Composable
fun SettingsPanel(
    onMenu: () -> Unit
) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = ServiceLocator.factory)
    val state by settingsViewModel.state.collectAsStateWithLifecycle()
    val onLabel = stringResource(R.string.state_on)
    val offLabel = stringResource(R.string.state_off)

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
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = SecondaryGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            SectionLabel(text = stringResource(R.string.settings_subtitle))
            Spacer(modifier = Modifier.height(16.dp))

            SwitchRow(
                title = stringResource(R.string.option_rumour),
                detail = stringResource(R.string.option_rumour_detail),
                checked = state.rumourEnabled,
                stateLabel = if (state.rumourEnabled) onLabel else offLabel,
                onChange = { value -> settingsViewModel.toggleRumour(value) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SwitchRow(
                title = stringResource(R.string.option_guard_paths),
                detail = stringResource(R.string.option_guard_paths_detail),
                checked = state.guardPathsEnabled,
                stateLabel = if (state.guardPathsEnabled) onLabel else offLabel,
                onChange = { value -> settingsViewModel.toggleGuardPaths(value) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            BrassPanel(fill = PalaceSurfaceAlt, rivets = false) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.option_entry_floor),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.option_entry_floor_detail),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    StepperButton(
                        icon = R.drawable.ic_minus,
                        description = stringResource(R.string.cd_lower_floor),
                        enabled = state.canLower,
                        onClick = { settingsViewModel.lowerEntryFloor() }
                    )
                    Text(
                        text = state.entryFloor.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(44.dp)
                    )
                    StepperButton(
                        icon = R.drawable.ic_plus,
                        description = stringResource(R.string.cd_raise_floor),
                        enabled = state.canRaise,
                        onClick = { settingsViewModel.raiseEntryFloor() }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                icon = R.drawable.icon_home,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    detail: String,
    checked: Boolean,
    stateLabel: String,
    onChange: (Boolean) -> Unit
) {
    BrassPanel(fill = PalaceSurfaceAlt, rivets = false) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnGold,
                    checkedTrackColor = PrimaryGold,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = PalaceSurfaceWarm,
                    uncheckedBorderColor = Brass
                ),
                modifier = Modifier.semantics { stateDescription = stateLabel }
            )
        }
    }
}

@Composable
private fun StepperButton(
    icon: Int,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .background(if (enabled) PalaceSurfaceWarm else PalaceSurfaceAlt)
            .border(1.dp, if (enabled) Brass else BrassEdge, shape)
            .clickable(enabled = enabled) { onClick() }
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = description,
            tint = if (enabled) PrimaryGold else TextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}
