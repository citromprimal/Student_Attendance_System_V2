package com.primal.studentattendancesystemv2.data.repository

import com.primal.studentattendancesystemv2.data.remote.ApiService
import com.primal.studentattendancesystemv2.model.api.ScanRequest

class RemoteAttendanceRepository(
    private val apiService: ApiService,
    private val tokenProvider: () -> String
) : AttendanceRepository {

    override suspend fun sendScan(
        request: ScanRequest
    ): Boolean {

        val response = apiService.sendScan(
            token = "Bearer ${tokenProvider()}",
            request = request
        )

        return response.isSuccessful
    }
}