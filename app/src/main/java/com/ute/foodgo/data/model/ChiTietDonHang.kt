
package com.ute.foodgo.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChiTietDonHang(
    @SerialName("id")
    val id: Long = 0,

    @SerialName("don_hang_id")
    val donHangId: String = "",

    @SerialName("mon_an_id")
    val monAnId: String? = null,

    @SerialName("ten_mon")
    val tenMon: String = "",

    @SerialName("so_luong")
    val soLuong: Int = 1,

    @SerialName("don_gia")
    val donGia: Int = 0,

    @SerialName("ghi_chu")
    val ghiChu: String = ""
)
