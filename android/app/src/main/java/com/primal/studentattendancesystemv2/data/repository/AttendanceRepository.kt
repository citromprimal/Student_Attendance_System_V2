package com.primal.studentattendancesystemv2.data.repository

import com.primal.studentattendancesystemv2.model.api.ScanRequest

interface AttendanceRepository {

    suspend fun sendScan(
        request: ScanRequest
    ): Boolean
}