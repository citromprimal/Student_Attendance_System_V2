package com.primal.studentattendancesystemv2.model.api

data class LoginRequest(
    val email: String,
    val password: String
)