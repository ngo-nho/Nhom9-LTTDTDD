
package com.ute.foodgo.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GioHang(
    @SerialName("id")
    val id: Long = 0,

    @SerialName("khach_hang_id")
    val khachHangId: String = "",

    @SerialName("quan_id")
    val quanId: String = "",

    @SerialName("mon_an_id")
    val monAnId: String? = null,

    @SerialName("ten_mon")
    val tenMon: String = "",

    @SerialName("don_gia")
    val donGia: Int = 0,

    @SerialName("so_luong")
    val soLuong: Int = 1,

    @SerialName("ghi_chu")
    val ghiChu: String = "",

    @SerialName("tao_luc")
    val taoLuc: String? = null
)
