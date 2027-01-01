package com.nikashitsa.polar_alert_android.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.core.net.toUri
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.nikashitsa.polar_alert_android.lib.HealthData
import com.nikashitsa.polar_alert_android.lib.HealthStatus
import com.nikashitsa.polar_alert_android.lib.HeartZones
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nikashitsa.polar_alert_android.ui.components.AppButton
import com.nikashitsa.polar_alert_android.ui.theme.Colors
import com.nikashitsa.polar_alert_android.ui.theme.Fonts
import com.nikashitsa.polar_alert_android.ui.theme.HeartAlertTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.nikashitsa.polar_alert_android.R
import com.nikashitsa.polar_alert_android.lib.AppLanguage
import com.nikashitsa.polar_alert_android.lib.BatteryStatusFeature
import com.nikashitsa.polar_alert_android.lib.BleDevice
import com.nikashitsa.polar_alert_android.lib.BluetoothViewModel
import com.nikashitsa.polar_alert_android.lib.DeviceConnectionState
import com.nikashitsa.polar_alert_android.lib.GOOGLE_HEALTH_PACKAGE
import com.nikashitsa.polar_alert_android.lib.HEALTH_CONNECT_PACKAGE
import com.nikashitsa.polar_alert_android.lib.RestingSource
import com.nikashitsa.polar_alert_android.lib.label
import com.nikashitsa.polar_alert_android.lib.SettingsDefaults
import com.nikashitsa.polar_alert_android.lib.SettingsOptions
import com.nikashitsa.polar_alert_android.lib.SettingsViewModel
import com.nikashitsa.polar_alert_android.lib.SoundType
import com.nikashitsa.polar_alert_android.lib.SoundViewModel
import com.nikashitsa.polar_alert_android.ui.components.Accordion
import com.nikashitsa.polar_alert_android.ui.components.AppSlider
import com.nikashitsa.polar_alert_android.ui.components.AppSwitch
import com.nikashitsa.polar_alert_android.ui.components.Brand
import com.nikashitsa.polar_alert_android.ui.components.DevicePicker
import com.nikashitsa.polar_alert_android.ui.components.DropdownMenuSelector
import com.nikashitsa.polar_alert_android.ui.components.LanguageSelector
import com.nikashitsa.polar_alert_android.ui.components.NameField
import com.nikashitsa.polar_alert_android.ui.components.NumberField
import com.nikashitsa.polar_alert_android.ui.components.rememberNumberEntry
import com.nikashitsa.polar_alert_android.ui.components.RoomSection

@Composable
fun SettingsScreen(
    bluetooth: BluetoothViewModel = hiltViewModel(),
    settings: SettingsViewModel = hiltViewModel(),
    sound: SoundViewModel = hiltViewModel(),
    onNext: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    val device by bluetooth.connectedDevice.collectAsState()
    val deviceNames by bluetooth.bandNames.collectAsState()
    val connectionState by bluetooth.deviceConnectionState.collectAsState()
    val batteryStatusFeature = bluetooth.batteryStatusFeature.collectAsState()
    val demoEnabled by bluetooth.demoEnabled.collectAsState()
    val name by settings.name.collectAsState()
    val volume by settings.volume.collectAsState()
    val vibrate by settings.vibrate.collectAsState()
    val hrMin by settings.hrMin.collectAsState()
    val hrMax by settings.hrMax.collectAsState()
    val alertInterval by settings.alertInterval.collectAsState()
    val outOfRangeFor by settings.outOfRangeFor.collectAsState()
    val initialDelay by settings.initialDelay.collectAsState()
    val language by settings.language.collectAsState()
    val zone by settings.zone.collectAsState()
    val age by settings.age.collectAsState()
    val restingHr by settings.restingHr.collectAsState()
    val healthRestingHr by settings.healthRestingHr.collectAsState()
    val restingSource by settings.restingSource.collectAsState()
    val zoneData by settings.zoneData.collectAsState()
    val healthStatus by settings.healthStatus.collectAsState()
    val healthReading by settings.healthReading.collectAsState()
    val healthPermission = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { settings.chooseHealth() }

    LifecycleResumeEffect(Unit) {
        settings.refreshHealth()
        onPauseOrDispose {}
    }

    BackHandler {
        onBack()
    }

    SettingsScreenContent(
        device = device,
        deviceNames = deviceNames,
        renameDevice = bluetooth::renameBand,
        connected = connectionState is DeviceConnectionState.Connected,
        batteryStatusFeature = batteryStatusFeature.value,
        demoEnabled = demoEnabled,
        enableDemo = bluetooth::enableDemo,
        name = name,
        setName = settings::setName,
        volume = volume,
        setVolume = settings::setVolume,
        vibrate = vibrate,
        setVibrate = settings::setVibrate,
        alertInterval = alertInterval,
        setAlertInterval = settings::setAlertInterval,
        outOfRangeFor = outOfRangeFor,
        setOutOfRangeFor = settings::setOutOfRangeFor,
        initialDelay = initialDelay,
        setInitialDelay = settings::setInitialDelay,
        hrMin = hrMin,
        hrMax = hrMax,
        setHrRange = settings::setHrRange,
        zone = zone,
        setZone = settings::setZone,
        age = age,
        setAge = settings::setAge,
        restingHr = restingHr,
        setRestingHr = settings::setRestingHr,
        healthRestingHr = healthRestingHr,
        restingSource = restingSource,
        chooseTypedResting = settings::chooseTypedResting,
        chooseHealth = settings::chooseHealth,
        zonesReady = zoneData != null,
        healthStatus = healthStatus,
        healthReading = healthReading,
        askHealthPermission = { healthPermission.launch(HealthData.PERMISSIONS) },
        playSound = sound::play,
        language = language,
        setLanguage = settings::setLanguage,
        roomSection = { RoomSection() },
        onNext = onNext,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreenContent(
    device: BleDevice? = BleDevice("00:00:00:00:25:93", "Fitbit Air"),
    deviceNames: Map<String, String> = emptyMap(),
    renameDevice: (BleDevice, String) -> Unit = { _, _ -> },
    connected: Boolean = true,
    batteryStatusFeature: BatteryStatusFeature = BatteryStatusFeature(true),
    demoEnabled: Boolean = false,
    enableDemo: () -> Unit = {},
    name: String = "",
    setName: (String) -> Unit = {},
    volume: Int = SettingsDefaults.VOLUME,
    setVolume: (Int) -> Unit = {},
    vibrate: Boolean = SettingsDefaults.VIBRATE,
    setVibrate: (Boolean) -> Unit = {},
    alertInterval: Int = SettingsDefaults.ALERT_INTERVAL,
    setAlertInterval: (Int) -> Unit = {},
    outOfRangeFor: Int = SettingsDefaults.OUT_OF_RANGE_FOR,
    setOutOfRangeFor: (Int) -> Unit = {},
    initialDelay: Int = SettingsDefaults.INITIAL_DELAY,
    setInitialDelay: (Int) -> Unit = {},
    hrMin: Int = SettingsDefaults.HR_MIN,
    hrMax: Int = SettingsDefaults.HR_MAX,
    setHrRange: (IntRange) -> Unit = {},
    zone: Int = 0,
    setZone: (Int) -> Unit = {},
    age: Int? = null,
    setAge: (Int?) -> Unit = {},
    restingHr: Int? = null,
    setRestingHr: (Int?) -> Unit = {},
    healthRestingHr: Int? = null,
    restingSource: RestingSource? = null,
    chooseTypedResting: () -> Unit = {},
    chooseHealth: () -> Unit = {},
    zonesReady: Boolean = false,
    healthStatus: HealthStatus? = null,
    healthReading: Result<HealthData.Reading>? = null,
    askHealthPermission: () -> Unit = {},
    playSound: (SoundType) -> Unit = {},
    language: AppLanguage = AppLanguage.DEFAULT,
    setLanguage: (AppLanguage) -> Unit = {},
    roomSection: @Composable () -> Unit = {},
    onNext: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var showZonesHelp by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ageEntry = rememberNumberEntry(SettingsOptions.AGE)
    val restingEntry = rememberNumberEntry(SettingsOptions.RESTING_HR)
    LaunchedEffect(restingSource, healthRestingHr) {
        if (restingSource == RestingSource.HEALTH && healthRestingHr != null) restingEntry.typed = null
    }
    val minEntry = rememberNumberEntry(SettingsOptions.HR)
    val maxEntry = rememberNumberEntry(SettingsOptions.HR)
    val focusManager = LocalFocusManager.current
    val keyboardVisible = WindowInsets.isImeVisible
    LaunchedEffect(keyboardVisible) {
        if (!keyboardVisible) focusManager.clearFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Colors.Black)
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
            .padding(16.dp, 40.dp, 16.dp, 16.dp),
    ) {
    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
            Brand(onDemo = enableDemo)
            if (demoEnabled) Text(stringResource(R.string.demo_mode), modifier = Modifier.padding(start = 12.dp))
            Spacer(modifier = Modifier.weight(1f))
            LanguageSelector(value = language, setValue = setLanguage)
        }

        SettingSection(
            title = stringResource(R.string.device),
            titleAction = { ConnectionStatus(connected, batteryStatusFeature) },
        ) {
            if (device != null) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 40.dp)) {
                    Text(stringResource(R.string.band_name), modifier = Modifier.padding(end = 8.dp))
                    Box(contentAlignment = Alignment.CenterEnd, modifier = Modifier.weight(1f)) {
                        key(device.address) {
                            NameField(
                                value = device.label(deviceNames),
                                setValue = { renameDevice(device, it) },
                                label = stringResource(R.string.band_name),
                                maxLength = SettingsOptions.BAND_NAME_MAX,
                            )
                        }
                    }
                }
            }
            Pill(
                text = stringResource(if (device == null) R.string.choose_device else R.string.change_device),
                onClick = { showPicker = true },
                modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
            )
        }

        SettingSection(
            title = stringResource(R.string.runner_name),
            titleAction = {
                NameField(
                    value = name,
                    setValue = setName,
                    label = stringResource(R.string.runner_name),
                    maxLength = SettingsOptions.NAME_MAX,
                    placeholder = stringResource(R.string.default_name),
                )
            },
        )

        SettingSection(
            title = stringResource(R.string.age),
            titleAction = {
                NumberField(
                    entry = ageEntry,
                    saved = age,
                    label = stringResource(R.string.age),
                    onType = { setAge(ageEntry.number(null)) },
                    placeholder = NO_VALUE,
                )
                Text(" " + stringResource(R.string.years))
            },
        ) {
            if (ageEntry.isWrong) {
                FieldWarning(stringResource(R.string.age_wrong, SettingsOptions.AGE.first, SettingsOptions.AGE.last))
            }
        }

        SettingSection(title = stringResource(R.string.resting_hr)) {
            HealthRestingOption(
                selected = restingSource == RestingSource.HEALTH,
                resting = healthRestingHr,
                status = healthStatus,
                reading = healthReading,
                choose = {
                    focusManager.clearFocus()
                    chooseHealth()
                },
                askPermission = askHealthPermission,
            )
            Spacer(modifier = Modifier.height(8.dp))
            RestingOption(
                title = stringResource(R.string.resting_typed),
                selected = restingSource == RestingSource.MANUAL,
                onClick = {
                    chooseTypedResting()
                    restingEntry.focusRequester.requestFocus()
                },
            ) {
                NumberField(
                    entry = restingEntry,
                    saved = restingHr,
                    label = stringResource(R.string.resting_hr),
                    onType = { setRestingHr(restingEntry.number(null)) },
                    warn = restingSource == RestingSource.MANUAL && restingEntry.isWrong,
                    placeholder = NO_VALUE,
                )
                Text(" " + stringResource(R.string.bpm))
            }
            if (restingSource == RestingSource.MANUAL && restingEntry.isWrong) {
                FieldWarning(
                    stringResource(
                        R.string.resting_wrong,
                        SettingsOptions.RESTING_HR.first,
                        SettingsOptions.RESTING_HR.last,
                    )
                )
            }
        }

        SettingSection(
            title = stringResource(R.string.zones),
            titleAction = {
                IconButton(onClick = { showZonesHelp = true }, modifier = Modifier.offset(x = 12.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = stringResource(R.string.zones_help))
                }
            },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                HeartZones.NUMBERS.forEach { n ->
                    Pill(
                        text = "Z$n",
                        selected = zonesReady && n == zone,
                        enabled = zonesReady,
                        onClick = {
                            focusManager.clearFocus()
                            minEntry.typed = null
                            maxEntry.typed = null
                            setZone(n)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (!zonesReady) Warning(stringResource(R.string.zones_need_data))
            val typedMin = minEntry.number(hrMin)
            val typedMax = maxEntry.number(hrMax)
            val crossed = typedMin != null && typedMax != null && typedMin > typedMax
            val saveRange = {
                val min = minEntry.number(hrMin)
                val max = maxEntry.number(hrMax)
                if (min != null && max != null && min <= max) setHrRange(min..max)
            }
            SettingRow(label = stringResource(R.string.work_range)) {
                NumberField(
                    entry = minEntry,
                    saved = hrMin,
                    label = stringResource(R.string.lowest_hr),
                    onType = saveRange,
                    warn = crossed || minEntry.isWrong,
                )
                Text(" – ")
                NumberField(
                    entry = maxEntry,
                    saved = hrMax,
                    label = stringResource(R.string.highest_hr),
                    onType = saveRange,
                    warn = crossed || maxEntry.isWrong,
                )
                Text(" " + stringResource(R.string.bpm))
            }
            if (crossed || minEntry.isWrong || maxEntry.isWrong) {
                val problem = if (crossed) {
                    stringResource(R.string.range_crossed)
                } else {
                    stringResource(R.string.range_wrong, SettingsOptions.HR.first, SettingsOptions.HR.last)
                }
                FieldWarning(problem + " " + stringResource(R.string.range_in_use, hrMin, hrMax))
            }
            if (showZonesHelp) {
                AlertDialog(
                    onDismissRequest = { showZonesHelp = false },
                    containerColor = Colors.Gray,
                    confirmButton = {
                        TextButton(onClick = { showZonesHelp = false }, colors = Colors.LinkButton) {
                            Text(stringResource(android.R.string.ok))
                        }
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(stringResource(R.string.zones_peak_age))
                            Text(stringResource(R.string.zones_warning))
                        }
                    },
                )
            }
        }

        SettingSection(title = stringResource(R.string.alert)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeMute,
                    contentDescription = stringResource(R.string.volume_down),
                )
                AppSlider(
                    value = volume,
                    onValueChange = {
                        setVolume(it)
                        playSound(SoundType.LOW_BEEP)
                    },
                    valueRange = 0f..100f,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.volume_up),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Accordion(label = stringResource(R.string.advanced)) {
                SettingRow(label = stringResource(R.string.vibration)) {
                    AppSwitch(vibrate) {
                        setVibrate(it)
                    }
                }
                SettingRow(label = stringResource(R.string.interval)) {
                    DropdownMenuSelector(
                        alertInterval,
                        options = SettingsOptions.ALERT_INTERVAL,
                        label = { stringResource(R.string.seconds_value, it) },
                        setValue = { it -> setAlertInterval(it) }
                    )
                }
                SettingRow(label = stringResource(R.string.out_of_range_for)) {
                    DropdownMenuSelector(
                        outOfRangeFor,
                        options = SettingsOptions.OUT_OF_RANGE_FOR,
                        label = { formatDuration(it) },
                        itemLabel = { formatDuration(it) },
                        setValue = { it -> setOutOfRangeFor(it) }
                    )
                }
                SettingRow(label = stringResource(R.string.initial_delay)) {
                    DropdownMenuSelector(
                        initialDelay,
                        options = SettingsOptions.INITIAL_DELAY,
                        label = { formatInitialDelay(it) },
                        itemLabel = { formatInitialDelay(it) },
                        setValue = { it -> setInitialDelay(it) }
                    )
                }
            }
        }

        roomSection()
    }
        Spacer(modifier = Modifier.height(12.dp))
        if (!connected) {
            Warning(stringResource(R.string.start_needs_device), Modifier.align(Alignment.CenterHorizontally))
        }
        AppButton(stringResource(R.string.start), enabled = connected, onClick = onNext)

        if (showPicker) {
            DevicePicker(sheetState) {
                showPicker = false
            }
        }
    }
}

@Composable
private fun ConnectionStatus(connected: Boolean, battery: BatteryStatusFeature) {
    Text(
        text = stringResource(if (connected) R.string.connected else R.string.disconnected),
        style = Fonts.textSm,
        color = if (connected) Colors.Connected else Colors.Disconnected,
    )
    if (connected && battery.isSupported) {
        Text(
            text = " · " + stringResource(R.string.battery) + " " + stringResource(R.string.battery_value, battery.batteryLevel),
            style = Fonts.textSm,
            color = Colors.Muted,
        )
    }
}

@Composable
private fun Warning(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Colors.Warning,
        modifier = modifier.padding(vertical = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun FieldWarning(text: String) {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(Unit) { requester.bringIntoView() }
    Warning(text, Modifier.bringIntoViewRequester(requester))
}

@Composable
private fun RestingOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    note: String? = null,
    noteColor: Color = Colors.Muted,
    value: @Composable RowScope.() -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(Colors.Black)
            .border(2.dp, if (selected) Colors.White else Colors.Transparent, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = Colors.White, unselectedColor = Colors.White),
        )
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title)
            if (note != null) Text(note, style = Fonts.textSm, color = noteColor)
        }
        value()
    }
}

@Composable
private fun HealthRestingOption(
    selected: Boolean,
    resting: Int?,
    status: HealthStatus?,
    reading: Result<HealthData.Reading>?,
    choose: () -> Unit,
    askPermission: () -> Unit,
) {
    val context = LocalContext.current
    var showInstall by rememberSaveable { mutableStateOf(false) }
    val missing = when (status) {
        HealthStatus.NO_GOOGLE_HEALTH -> GOOGLE_HEALTH_PACKAGE
        HealthStatus.NO_HEALTH_CONNECT -> HEALTH_CONNECT_PACKAGE
        else -> null
    }
    val days = reading?.getOrNull()?.restingDays
    val problem = when {
        status == HealthStatus.NO_GOOGLE_HEALTH -> stringResource(R.string.health_missing)
        status == HealthStatus.NO_HEALTH_CONNECT -> stringResource(R.string.health_connect_missing)
        !selected -> null
        status == HealthStatus.NO_PERMISSION -> stringResource(R.string.health_no_permission)
        days == 0 -> stringResource(R.string.health_no_resting)
        reading?.isFailure == true -> stringResource(R.string.health_failed)
        else -> null
    }
    val picked = selected && missing == null
    RestingOption(
        title = stringResource(R.string.health),
        selected = picked,
        onClick = {
            when {
                missing != null -> showInstall = true
                status == HealthStatus.NO_PERMISSION -> askPermission()
                else -> choose()
            }
        },
        note = problem
            ?: if (picked && days != null) pluralStringResource(R.plurals.health_resting_days, days, days)
            else stringResource(R.string.health_automatic),
        noteColor = if (problem != null) Colors.Warning else Colors.Muted,
    ) {
        if (missing != null) {
            Text(stringResource(R.string.install))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        } else if (picked) {
            Text((resting?.toString() ?: NO_VALUE) + " " + stringResource(R.string.bpm))
        }
    }
    if (showInstall && missing != null) {
        val isGoogleHealth = missing == GOOGLE_HEALTH_PACKAGE
        AlertDialog(
            onDismissRequest = { showInstall = false },
            containerColor = Colors.Gray,
            title = {
                Text(stringResource(if (isGoogleHealth) R.string.health_install else R.string.health_connect_install))
            },
            text = {
                Text(stringResource(if (isGoogleHealth) R.string.health_why else R.string.health_connect_why))
            },
            dismissButton = {
                TextButton(onClick = { showInstall = false }, colors = Colors.LinkButton) {
                    Text(stringResource(R.string.not_now))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showInstall = false
                        openStore(context, missing)
                    },
                    colors = Colors.LinkButton,
                ) { Text(stringResource(R.string.open_play_store)) }
            },
        )
    }
}

private fun openStore(context: Context, packageName: String) {
    val open = { page: String -> context.startActivity(Intent(Intent.ACTION_VIEW, (page + packageName).toUri())) }
    try {
        open("market://details?id=")
    } catch (_: ActivityNotFoundException) {
        open("https://play.google.com/store/apps/details?id=")
    }
}

private const val NO_VALUE = "––"

@Composable
private fun Pill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Colors.White else Colors.Black)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.selected = selected },
    ) {
        Text(
            text = text,
            color = when {
                selected -> Colors.Black
                enabled -> Colors.White
                else -> Colors.White.copy(alpha = 0.4f)
            },
        )
    }
}

@Composable
private fun formatDuration(seconds: Int): String =
    if (seconds < 60) {
        stringResource(R.string.seconds_value, seconds)
    } else {
        stringResource(R.string.minutes_value, seconds / 60)
    }

@Composable
private fun formatInitialDelay(seconds: Int): String = when (seconds) {
    0 -> stringResource(R.string.initial_delay_off)
    SettingsOptions.UNTIL_IN_RANGE -> stringResource(R.string.initial_delay_until_in_range)
    else -> formatDuration(seconds)
}

@Composable
fun SettingSection(
    title: String,
    titleAction: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Colors.Gray)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 40.dp)) {
            Text(text = title, style = Fonts.textLgBold, modifier = Modifier.weight(1f))
            titleAction()
        }
        Column(content = content)
    }
}

@Composable
fun SettingRow(
    label: String,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.heightIn(min = 40.dp)
    ) {
        Text(label, modifier = Modifier.weight(1f).padding(end = 8.dp))
        content()
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    HeartAlertTheme {
        SettingsScreenContent()
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenFreeSessionsPreview() {
    HeartAlertTheme {
        SettingsScreenContent()
    }
}
