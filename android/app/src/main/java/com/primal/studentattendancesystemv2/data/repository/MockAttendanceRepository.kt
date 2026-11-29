package com.primal.studentattendancesystemv2.data.repository

import android.util.Log
import com.primal.studentattendancesystemv2.model.api.ScanRequest
import kotlinx.coroutines.delay

class MockAttendanceRepository : AttendanceRepository {

    override suspend fun sendScan(
        request: ScanRequest
    ): Boolean {

        Log.d(
            "ATTENDANCE_API",
            "MOCK: Sending NFC scan ${request.scanId}"
        )

        // Simulate network delay
        delay(300)

        Log.d(
            "ATTENDANCE_API",
            "MOCK: Scan accepted"
        )

        return true
    }
}