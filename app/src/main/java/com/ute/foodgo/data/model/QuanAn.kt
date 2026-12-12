
package com.ute.foodgo.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuanAn(
    @SerialName("id")
    val id: String = "",

    @SerialName("chu_quan_id")
    val chuQuanId: String? = null,

    @SerialName("ten_quan")
    val tenQuan: String = "",

    @SerialName("dia_chi")
    val diaChi: String = "",

    @SerialName("so_dien_thoai")
    val soDienThoai: String = "",

    @SerialName("gio_mo")
    val gioMo: String = "07:00",

    @SerialName("gio_dong")
    val gioDong: String = "22:00",

    @SerialName("phi_giao_hang")
    val phiGiaoHang: Int = 15000,

    @SerialName("vi_do")
    val viDo: Double = 16.0678,

    @SerialName("kinh_do")
    val kinhDo: Double = 108.2208,

    @SerialName("anh_url")
    val anhUrl: String = "",

    @SerialName("mo_ta")
    val moTa: String = "",

    @SerialName("danh_gia")
    val danhGia: Double = 4.8,

    @SerialName("so_luot_danh_gia")
    val soLuotDanhGia: Int = 0,

    @SerialName("ho_tro_don_xanh")
    val hoTroDonXanh: Boolean = true,

    @SerialName("dang_mo_cua")
    val dangMoCua: Boolean = true,

    @SerialName("trang_thai")
    val trangThai: String = "HOAT_DONG",

    @SerialName("tao_luc")
    val taoLuc: String? = null
)
