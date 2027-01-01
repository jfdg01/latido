package com.nikashitsa.polar_alert_android.lib

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    @param:ApplicationContext private val context: Context,
): ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name
    private val _volume = MutableStateFlow<Int>(SettingsDefaults.VOLUME)
    val volume: StateFlow<Int> = _volume
    private val _hrMin = MutableStateFlow<Int>(SettingsDefaults.HR_MIN)
    val hrMin: StateFlow<Int> = _hrMin
    private val _hrMax = MutableStateFlow<Int>(SettingsDefaults.HR_MAX)
    val hrMax: StateFlow<Int> = _hrMax
    private val _vibrate = MutableStateFlow<Boolean>(SettingsDefaults.VIBRATE)
    val vibrate: StateFlow<Boolean> = _vibrate
    private val _alertInterval = MutableStateFlow<Int>(SettingsDefaults.ALERT_INTERVAL)
    val alertInterval: StateFlow<Int> = _alertInterval
    private val _outOfRangeFor = MutableStateFlow<Int>(SettingsDefaults.OUT_OF_RANGE_FOR)
    val outOfRangeFor: StateFlow<Int> = _outOfRangeFor
    private val _initialDelay = MutableStateFlow<Int>(SettingsDefaults.INITIAL_DELAY)
    val initialDelay: StateFlow<Int> = _initialDelay
    private val _language = MutableStateFlow<AppLanguage>(AppLanguage.resolve(null))
    val language: StateFlow<AppLanguage> = _language

    private val _zone = MutableStateFlow(0)
    val zone: StateFlow<Int> = _zone
    private val _age = MutableStateFlow<Int?>(null)
    val age: StateFlow<Int?> = _age
    private val _restingHr = MutableStateFlow<Int?>(null)
    val restingHr: StateFlow<Int?> = _restingHr
    private val _restingSource = MutableStateFlow<RestingSource?>(null)
    val restingSource: StateFlow<RestingSource?> = _restingSource
    private val _healthStatus = MutableStateFlow<HealthStatus?>(null)
    val healthStatus: StateFlow<HealthStatus?> = _healthStatus
    private val _healthReading = MutableStateFlow<Result<HealthData.Reading>?>(null)
    val healthReading: StateFlow<Result<HealthData.Reading>?> = _healthReading
    private val _healthRestingHr = MutableStateFlow<Int?>(null)
    val healthRestingHr: StateFlow<Int?> = _healthRestingHr
    private val _zoneData = MutableStateFlow<ZoneData?>(null)
    val zoneData: StateFlow<ZoneData?> = _zoneData

    init {
        observe(repository.zoneFlow, _zone)
        observe(repository.ageFlow, _age)
        observe(repository.restingHrFlow, _restingHr)
        observe(repository.healthRestingHrFlow, _healthRestingHr)
        observe(repository.restingSourceFlow, _restingSource)
        val zoneDataFlow = combine(
            repository.ageFlow,
            repository.restingSourceFlow,
            repository.restingHrFlow,
            repository.healthRestingHrFlow,
        ) { age, source, typedResting, healthResting ->
            val resting = when (source) {
                RestingSource.HEALTH -> healthResting
                RestingSource.MANUAL -> typedResting
                null -> null
            }
            if (resting == null || age == null) null else ZoneData(resting, HeartZones.peakFromAge(age))
        }
        observe(zoneDataFlow, _zoneData)
        // The chosen zone follows the data, so a new resting heart rate moves Min and Max.
        viewModelScope.launch {
            combine(repository.zoneFlow, zoneDataFlow) { zone, data ->
                if (zone == 0 || data == null) null else HeartZones.range(zone, data.resting, data.peak)
            }.collect { range ->
                if (range != null) repository.setHrRange(range)
            }
        }
        observe(repository.nameFlow, _name)
        observe(repository.volumeFlow, _volume)
        observe(repository.hrMinFlow, _hrMin)
        observe(repository.hrMaxFlow, _hrMax)
        observe(repository.vibrateFlow, _vibrate)
        observe(repository.alertIntervalFlow, _alertInterval)
        observe(repository.outOfRangeForFlow, _outOfRangeFor)
        observe(repository.initialDelayFlow, _initialDelay)
        observe(repository.languageFlow.map(AppLanguage::resolve), _language)
    }

    fun setName(value: String) = update { repository.setName(value) }
    fun setVolume(value: Int) = update { repository.setVolume(value) }
    fun setHrRange(range: IntRange) = update {
        repository.setZone(0)
        repository.setHrRange(range)
    }
    fun setZone(value: Int) = update { repository.setZone(value) }
    fun setAge(value: Int?) = update { repository.setAge(value) }
    fun chooseTypedResting() = update { repository.setRestingSource(RestingSource.MANUAL) }
    fun setRestingHr(value: Int?) = update {
        repository.setRestingHr(value)
        repository.setRestingSource(RestingSource.MANUAL)
    }

    fun chooseHealth() = update {
        readHealthStatus()
        if (_healthStatus.value == HealthStatus.READY) {
            repository.setRestingSource(RestingSource.HEALTH)
            readHealth()
        }
    }

    fun refreshHealth() = update {
        readHealthStatus()
        if (repository.restingSourceFlow.first() == RestingSource.HEALTH) readHealth()
    }

    private suspend fun readHealthStatus() {
        healthResult { HealthData.status(context) }.onSuccess { _healthStatus.value = it }
    }

    private suspend fun readHealth() {
        when (_healthStatus.value) {
            null -> {}
            HealthStatus.READY -> _healthReading.value = healthResult { HealthData.read(context) }
                .onSuccess { repository.setHealthRestingHr(it.resting) }
            else -> repository.setHealthRestingHr(null)
        }
    }

    private suspend fun <T> healthResult(call: suspend () -> T): Result<T> = try {
        Result.success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("SettingsViewModel", "Health Connect failed", e)
        Result.failure(e)
    }

    fun setVibrate(value: Boolean) = update { repository.setVibrate(value) }
    fun setAlertInterval(value: Int) = update { repository.setAlertInterval(value) }
    fun setOutOfRangeFor(value: Int) = update { repository.setOutOfRangeFor(value) }
    fun setInitialDelay(value: Int) = update { repository.setInitialDelay(value) }
    fun setLanguage(value: AppLanguage) = update { repository.setLanguage(value) }

    private fun <T> observe(flow: Flow<T>, state: MutableStateFlow<T>) {
        viewModelScope.launch {
            flow.collect { state.value = it }
        }
    }
    private fun update(action: suspend () -> Unit) {
        viewModelScope.launch { action() }
    }
}