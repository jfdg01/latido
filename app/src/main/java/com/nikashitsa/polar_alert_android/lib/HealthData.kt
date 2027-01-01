package com.nikashitsa.polar_alert_android.lib

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.temporal.ChronoUnit

const val GOOGLE_HEALTH_PACKAGE = "com.fitbit.FitbitMobile"
const val HEALTH_CONNECT_PACKAGE = "com.google.android.apps.healthdata"

enum class HealthStatus { NO_GOOGLE_HEALTH, NO_HEALTH_CONNECT, NO_PERMISSION, READY }

/** What Google Health and other apps stored in Health Connect, on this phone only. */
object HealthData {
    val PERMISSIONS = setOf(
        HealthPermission.getReadPermission(RestingHeartRateRecord::class),
    )

    data class Reading(val resting: Int?, val restingDays: Int)

    suspend fun status(context: Context): HealthStatus {
        if (context.packageManager.getLaunchIntentForPackage(GOOGLE_HEALTH_PACKAGE) == null) {
            return HealthStatus.NO_GOOGLE_HEALTH
        }
        if (HealthConnectClient.getSdkStatus(context) != HealthConnectClient.SDK_AVAILABLE) {
            return HealthStatus.NO_HEALTH_CONNECT
        }
        val granted = HealthConnectClient.getOrCreate(context).permissionController.getGrantedPermissions()
        return if (granted.containsAll(PERMISSIONS)) HealthStatus.READY else HealthStatus.NO_PERMISSION
    }

    suspend fun read(context: Context): Reading {
        val client = HealthConnectClient.getOrCreate(context)
        val resting = client.readRecords(
            ReadRecordsRequest(
                RestingHeartRateRecord::class,
                TimeRangeFilter.after(Instant.now().minus(14, ChronoUnit.DAYS)),
                ascendingOrder = false,
                pageSize = 7,
            )
        ).records.map { it.beatsPerMinute.toInt() }
        return Reading(HeartZones.median(resting), resting.size)
    }
}
