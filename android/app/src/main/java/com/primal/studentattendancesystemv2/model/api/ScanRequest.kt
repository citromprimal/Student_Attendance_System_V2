package com.primal.studentattendancesystemv2.model.api

import com.google.gson.annotations.SerializedName

data class ScanRequest(

    @SerializedName("card_uid")
    val cardUid: String,

    @SerializedName("scan_id")
    val scanId: String
)