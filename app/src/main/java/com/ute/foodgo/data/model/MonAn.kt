
package com.ute.foodgo.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MonAn(
    @SerialName("id")
    val id: String = "",

    @SerialName("quan_id")
    val quanId: String = "",

    @SerialName("ten_mon")
    val tenMon: String = "",

    @SerialName("gia")
    val gia: Int = 0,

    @SerialName("danh_muc")
    val danhMuc: String = "Món chính",

    @SerialName("mo_ta")
    val moTa: String = "",

    @SerialName("anh_url")
    val anhUrl: String = "",

    @SerialName("con_mon")
    val conMon: Boolean = true,

    @SerialName("tao_luc")
    val taoLuc: String? = null
)
