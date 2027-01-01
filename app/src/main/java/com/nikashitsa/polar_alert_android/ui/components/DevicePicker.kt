package com.nikashitsa.polar_alert_android.ui.components

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.nikashitsa.polar_alert_android.R
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nikashitsa.polar_alert_android.lib.BleDevice
import com.nikashitsa.polar_alert_android.lib.BluetoothViewModel
import com.nikashitsa.polar_alert_android.lib.GOOGLE_HEALTH_PACKAGE
import com.nikashitsa.polar_alert_android.lib.label
import com.nikashitsa.polar_alert_android.ui.theme.Colors
import com.nikashitsa.polar_alert_android.ui.theme.Fonts
import com.nikashitsa.polar_alert_android.ui.theme.LatidoTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

enum class DevicePickerState {
    Searching,
    Connecting,
    NotFound,
    ConnectFailed
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevicePicker(
    sheetState: SheetState,
    bluetooth: BluetoothViewModel = hiltViewModel(),
    onDismissRequest: () -> Unit = {},
) {
    val isBluetoothOn = bluetooth.isBluetoothOn.collectAsState()
    val foundDevices = bluetooth.foundDevices.collectAsState()
    val demoEnabled = bluetooth.demoEnabled.collectAsState()
    val bandNames = bluetooth.bandNames.collectAsState()

    DevicePickerContent(
        sheetState = sheetState,
        onDismissRequest = onDismissRequest,
        // The demo strap needs no Bluetooth, so don't block the list on it.
        isBluetoothOn = isBluetoothOn.value || demoEnabled.value,
        foundDevices = foundDevices.value,
        bandNames = bandNames.value,
        searchForDevice = bluetooth::searchForDevice,
        stopDevicesSearch = bluetooth::stopDevicesSearch,
        connectToDevice = bluetooth::connectToDevice,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevicePickerContent(
    sheetState: SheetState,
    onDismissRequest: () -> Unit = {},
    isBluetoothOn: Boolean,
    foundDevices: List<BleDevice>,
    bandNames: Map<String, String> = emptyMap(),
    searchForDevice: () -> Unit = {},
    stopDevicesSearch: () -> Unit = {},
    connectToDevice: (BleDevice, () -> Unit, () -> Unit) -> Unit = { _, _, _ -> },
    initialState: DevicePickerState = DevicePickerState.Searching,
) {
    var state by rememberSaveable { mutableStateOf(initialState) }
    var timeoutTask by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var permissionsGranted by remember { mutableStateOf(hasBluetoothPermissions(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionsGranted = hasBluetoothPermissions(context)
        // Android shows no dialog after two refusals, so only the app settings page can help.
        if (!permissionsGranted) {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            )
        }
    }
    val bluetoothLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {}
    LifecycleResumeEffect(Unit) {
        permissionsGranted = hasBluetoothPermissions(context)
        onPauseOrDispose {}
    }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Colors.Gray
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (permissionsGranted && isBluetoothOn) {
                when (state) {
                    DevicePickerState.Searching -> {
                        if (foundDevices.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.choose_device),
                                style = Fonts.textLgBold
                            )
                            Column(
                                modifier = Modifier
                                    .heightIn(max = 320.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                foundDevices.forEach { device ->
                                    DeviceListItem(name = device.label(bandNames)) {
                                        state = DevicePickerState.Connecting
                                        connectToDevice(
                                            device,
                                            {
                                                scope.launch { sheetState.hide() }.invokeOnCompletion {
                                                    if (!sheetState.isVisible) {
                                                        onDismissRequest()
                                                    }
                                                }
                                            },
                                            { state = DevicePickerState.ConnectFailed },
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.searching_for_devices),
                                style = Fonts.textLgBold
                            )
                            AppLoader()
                            LaunchedEffect(Unit) {
                                searchForDevice()
                                timeoutTask = launch {
                                    try {
                                        delay(10_000L.milliseconds) // 10s
                                        if (foundDevices.isEmpty()) {
                                            stopDevicesSearch()
                                            state = DevicePickerState.NotFound
                                        }
                                    } catch (_: CancellationException) {}
                                }
                            }
                        }
                    }

                    DevicePickerState.Connecting -> {
                        Text(
                            text = stringResource(R.string.connecting),
                            style = Fonts.textLgBold,
                        )
                        AppLoader()
                    }

                    DevicePickerState.NotFound, DevicePickerState.ConnectFailed -> {
                        Text(
                            text = stringResource(
                                if (state == DevicePickerState.NotFound) R.string.devices_not_found else R.string.connect_failed
                            ),
                            style = Fonts.textLgBold,
                        )
                        Text(
                            text = stringResource(R.string.devices_not_found_hint),
                            style = Fonts.textMd,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppButton(stringResource(R.string.open_google_health)) {
                                context.packageManager.getLaunchIntentForPackage(GOOGLE_HEALTH_PACKAGE)
                                    ?.let(context::startActivity)
                            }
                            AppButton(stringResource(R.string.try_again)) {
                                state = DevicePickerState.Searching
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.before_search),
                    style = Fonts.textLgBold,
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CheckRow(permissionsGranted, R.string.check_permission)
                    CheckRow(isBluetoothOn, R.string.check_bluetooth)
                }
                if (!permissionsGranted) {
                    AppButton(stringResource(R.string.allow_permission)) {
                        permissionLauncher.launch(BLUETOOTH_PERMISSIONS)
                    }
                } else {
                    AppButton(stringResource(R.string.turn_on_bluetooth)) {
                        bluetoothLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                    }
                }
            }
        }
        DisposableEffect(Unit) {
            onDispose {
                stopDevicesSearch()
                timeoutTask?.cancel()
            }
        }
    }
}

private val BLUETOOTH_PERMISSIONS = arrayOf(
    Manifest.permission.BLUETOOTH_SCAN,
    Manifest.permission.BLUETOOTH_CONNECT,
)

private fun hasBluetoothPermissions(context: Context) = BLUETOOTH_PERMISSIONS.all {
    context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
}

@Composable
private fun CheckRow(ok: Boolean, @StringRes label: Int) {
    Text(
        text = (if (ok) "✓  " else "✗  ") + stringResource(label),
        style = Fonts.textMd,
        color = if (ok) Colors.White else Colors.Red,
    )
}

@Composable
fun DeviceListItem(name: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Colors.Black)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(name, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Colors.White)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun DevicePickerContentPreview() {
    val expandedState = SheetState(
        skipPartiallyExpanded = true,
        initialValue = SheetValue.Expanded,
        density = LocalDensity.current,
    )
    LatidoTheme {
        DevicePickerContent(
            sheetState = expandedState,
            isBluetoothOn = true,
            foundDevices = emptyList(),
        )
    }
}