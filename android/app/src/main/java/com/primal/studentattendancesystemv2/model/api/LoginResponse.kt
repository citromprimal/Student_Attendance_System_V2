package com.primal.studentattendancesystemv2.model.api

import com.google.gson.annotations.SerializedName

data class LoginResponse(

    val token: String,

    @SerializedName("teacher_id")
    val teacherId: Int,

    val name: String
)