package com.primal.studentattendancesystemv2.model.api

import com.google.gson.annotations.SerializedName

data class HeartbeatRequest(

    @SerializedName("device_id")
    val deviceId: String,

    @SerializedName("nfc_enabled")
    val nfcEnabled: Boolean
)