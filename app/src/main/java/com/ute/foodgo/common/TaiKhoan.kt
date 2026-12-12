package com.ute.foodgo.common

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class TaiKhoan(
    @SerialName("id")
    val id: String = "",

    @SerialName("ho_ten")
    val hoTen: String = "",

    @SerialName("so_dien_thoai")
    val soDienThoai: String = "",

    @SerialName("email")
    val email: String? = null,

    @SerialName("mat_khau")
    val matKhau: String = "",

    @SerialName("vai_tro")
    val vaiTro: String = "",

    @SerialName("trang_thai")
    val trangThai: String = "HOAT_DONG",

    @SerialName("dia_chi")
    val diaChi: String = "",

    @SerialName("diem_eco")
    val diemEco: Int = 0,

    @SerialName("dang_truc_tuyen")
    val dangTrucTuyen: Boolean = false,

    @SerialName("trang_thai_hoat_dong")
    val trangThaiHoatDong: String = "OFFLINE",

    @SerialName("vi_do")
    val viDo: Double? = null,

    @SerialName("kinh_do")
    val kinhDo: Double? = null,
    @SerialName("cap_nhat_vi_tri_luc")
    val capNhatViTriLuc: String? = null,

    @SerialName("danh_gia")
    val danhGia: Double = 4.9,

    @SerialName("da_xac_minh")
    val daXacMinh: Boolean = true,

    @SerialName("loai_phuong_tien")
    val loaiPhuongTien: String = "Xe máy",

    @SerialName("hang_xe")
    val hangXe: String = "Honda",

    @SerialName("dong_xe")
    val dongXe: String = "Wave Alpha",

    @SerialName("bien_so")
    val bienSo: String = "",

    @SerialName("tao_luc")
    val taoLuc: String? = null,

    // Hai thuộc tính hỗ trợ tương thích code giao diện cũ,
    // không ánh xạ thành cột trong database.
    @Transient
    val tenQuan: String = "",

    @Transient
    val diaChiQuan: String = ""
)