package com.primal.studentattendancesystemv2.data.remote

import com.primal.studentattendancesystemv2.model.api.HeartbeatRequest
import com.primal.studentattendancesystemv2.model.api.LoginRequest
import com.primal.studentattendancesystemv2.model.api.LoginResponse
import com.primal.studentattendancesystemv2.model.api.ScanRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {

    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("logout")
    suspend fun logout(
        @Header("Authorization") token: String
    ): Response<Unit>

    @POST("device/heartbeat")
    suspend fun heartbeat(
        @Header("Authorization") token: String,
        @Body request: HeartbeatRequest
    ): Response<Unit>

    @POST("attendance/scan")
    suspend fun sendScan(
        @Header("Authorization") token: String,
        @Body request: ScanRequest
    ): Response<Unit>
}