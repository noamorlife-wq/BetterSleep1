package com.bettersleep.app.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.runBlocking
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Kotlin-only bridge for Health Connect's suspend APIs; the app screens and data layer remain Java. */
object HealthConnectBridge {
    const val PROVIDER_PACKAGE = "com.google.android.apps.healthdata"
    const val STATUS_AVAILABLE = 3

    data class SleepData(
        val recordId: String,
        val startMillis: Long,
        val endMillis: Long,
        val durationMinutes: Int,
        val formattedDate: String,
        val stageCount: Int,
        val efficiencyPercent: Int?
    )

    @JvmStatic fun sdkStatus(context: Context): Int =
        HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE)

    @JvmStatic fun readPermission(): String =
        HealthPermission.getReadPermission(SleepSessionRecord::class)

    @JvmStatic fun hasSleepPermissionBlocking(context: Context): Boolean = runBlocking { withContext(Dispatchers.IO) {
        val client = HealthConnectClient.getOrCreate(context)
        client.permissionController.getGrantedPermissions().contains(readPermission())
    } }

    @JvmStatic fun revokePermissionsBlocking(context: Context) = runBlocking { withContext(Dispatchers.IO) {
        HealthConnectClient.getOrCreate(context).permissionController.revokeAllPermissions()
    } }

    @JvmStatic fun readSleepBlocking(context: Context, from: Instant, to: Instant): List<SleepData> = runBlocking { readSleep(context, from, to) }

    private suspend fun readSleep(context: Context, from: Instant, to: Instant): List<SleepData> = withContext(Dispatchers.IO) {
        val client = HealthConnectClient.getOrCreate(context)
        val records = mutableListOf<SleepSessionRecord>()
        var pageToken: String? = null
        do {
            val response = client.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(from, to),
                    ascendingOrder = false,
                    pageSize = 1000,
                    pageToken = pageToken
                )
            )
            records.addAll(response.records)
            pageToken = response.pageToken
        } while (!pageToken.isNullOrEmpty())
        val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")
            .withZone(ZoneId.systemDefault())
        records.map { record ->
            val intervalMinutes = ((record.endTime.toEpochMilli() - record.startTime.toEpochMilli()) / 60000L).toInt().coerceAtLeast(0)
            val asleepMinutes = record.stages.filter { stage ->
                stage.stage == SleepSessionRecord.STAGE_TYPE_SLEEPING ||
                    stage.stage == SleepSessionRecord.STAGE_TYPE_LIGHT ||
                    stage.stage == SleepSessionRecord.STAGE_TYPE_DEEP ||
                    stage.stage == SleepSessionRecord.STAGE_TYPE_REM
            }.sumOf { stage -> ((stage.endTime.toEpochMilli() - stage.startTime.toEpochMilli()) / 60000L).toInt().coerceAtLeast(0) }
            val hasStages = asleepMinutes > 0 && intervalMinutes > 0
            SleepData(
                recordId = record.metadata.id,
                startMillis = record.startTime.toEpochMilli(),
                endMillis = record.endTime.toEpochMilli(),
                durationMinutes = if (hasStages) asleepMinutes.coerceAtMost(intervalMinutes) else intervalMinutes,
                formattedDate = formatter.format(record.endTime),
                stageCount = record.stages.size,
                efficiencyPercent = if (hasStages) ((asleepMinutes * 100.0 / intervalMinutes).toInt()).coerceIn(0, 100) else null
            )
        }
    }
}
