package com.nikashitsa.polar_alert_android.ui.screens

import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nikashitsa.polar_alert_android.R
import com.nikashitsa.polar_alert_android.lib.AlertState
import com.nikashitsa.polar_alert_android.lib.AlertsViewModel
import com.nikashitsa.polar_alert_android.lib.SettingsViewModel
import com.nikashitsa.polar_alert_android.lib.ZoneData
import com.nikashitsa.polar_alert_android.ui.components.AppButton
import com.nikashitsa.polar_alert_android.ui.components.SessionTimes
import com.nikashitsa.polar_alert_android.ui.theme.Colors
import com.nikashitsa.polar_alert_android.ui.theme.Fonts
import com.nikashitsa.polar_alert_android.ui.theme.LatidoTheme

@Composable
fun SummaryScreen(
    alertsViewModel: AlertsViewModel = hiltViewModel(),
    settings: SettingsViewModel = hiltViewModel(),
    onDone: () -> Unit = {},
) {
    val session by alertsViewModel.alerts.state.collectAsState()
    val zoneData by settings.zoneData.collectAsState()
    BackHandler(onBack = onDone)
    SummaryScreenContent(session, zoneData, onDone)
}

@Composable
fun SummaryScreenContent(session: AlertState, zoneData: ZoneData?, onDone: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Colors.Black)
            .padding(16.dp, 40.dp, 16.dp, 16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.summary),
                style = Fonts.textXlBold,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            Box(
                modifier = Modifier
                    .background(Colors.Gray, RoundedCornerShape(16.dp))
                    .padding(vertical = 20.dp),
            ) {
                SessionTimes(session.inRangeMs / 1000, session.totalMs / 1000)
            }
            SettingSection(title = stringResource(R.string.time_by_zone)) {
                if (zoneData == null) {
                    Text(stringResource(R.string.zones_need_data))
                } else {
                    ZoneChart(session.summarySeconds(zoneData))
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        AppButton(stringResource(R.string.done), onClick = onDone)
    }
}

@Composable
private fun ZoneChart(seconds: List<Long>) {
    val longest = seconds.max()
    val textSize = with(LocalDensity.current) { Fonts.textMd.fontSize.toDp() }
    val labelWidth = textSize * 5.5f
    val timeWidth = textSize * 4.5f
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 8.dp)) {
        seconds.forEachIndexed { row, time ->
            val noPulse = row == seconds.lastIndex
            if (noPulse && time == 0L) return@forEachIndexed
            val label = when {
                noPulse -> stringResource(R.string.no_pulse)
                row == 0 -> stringResource(R.string.below_zone_1)
                else -> "Z$row"
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, modifier = Modifier.width(labelWidth))
                val shape = RoundedCornerShape(6.dp)
                Box(modifier = Modifier.weight(1f).height(12.dp).background(Colors.Black, shape)) {
                    if (time > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(time.toFloat() / longest)
                                .fillMaxHeight()
                                .then(
                                    if (noPulse) Modifier.border(2.dp, Colors.NoZone, shape)
                                    else Modifier.background(Colors.Zones.getOrElse(row - 1) { Colors.NoZone }, shape)
                                )
                        )
                    }
                }
                Text(
                    DateUtils.formatElapsedTime(time),
                    style = Fonts.textMdBold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(timeWidth),
                )
            }
        }
    }
}

@Preview
@Composable
fun SummaryScreenPreview() {
    LatidoTheme {
        SummaryScreenContent(
            session = AlertState(
                totalMs = 2_400_000,
                inRangeMs = 1_200_000,
                msByBpm = mapOf(100 to 120_000, 125 to 300_000, 135 to 1_200_000, 150 to 600_000, 160 to 120_000),
            ),
            zoneData = ZoneData(resting = 60, peak = 180),
        )
    }
}
