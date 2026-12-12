package com.ute.foodgo.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DonHang(
    @SerialName("id")
    val id: String = "",

    @SerialName("khach_hang_id")
    val khachHangId: String? = null,

    @SerialName("quan_id")
    val quanId: String = "",

    @SerialName("tai_xe_id")
    val taiXeId: String? = null,

    @SerialName("chuyen_giao_id")
    val chuyenGiaoId: String? = null,

    @SerialName("thu_tu_giao")
    val thuTuGiao: Int = 1,

    @SerialName("ten_khach")
    val tenKhach: String = "",

    @SerialName("so_dien_thoai_khach")
    val soDienThoaiKhach: String = "",

    @SerialName("dia_chi_giao")
    val diaChiGiao: String = "",

    @SerialName("vi_do_giao")
    val viDoGiao: Double = 16.0600,

    @SerialName("kinh_do_giao")
    val kinhDoGiao: Double = 108.2150,

    @SerialName("tien_mon")
    val tienMon: Int = 0,

    @SerialName("phi_giao")
    val phiGiao: Int = 15000,

    @SerialName("giam_gia")
    val giamGia: Int = 0,

    @SerialName("thu_nhap_tai_xe")
    val thuNhapTaiXe: Int = 15000,

    @SerialName("phuong_thuc_giao")
    val phuongThucGiao: String = "HOA_TOC",

    @SerialName("phuong_thuc_thanh_toan")
    val phuongThucThanhToan: String = "TIEN_MAT",

    @SerialName("da_thanh_toan")
    val daThanhToan: Boolean = false,

    @SerialName("da_thu_tien_mat")
    val daThuTienMat: Boolean = false,

    @SerialName("khong_lay_nhua")
    val khongLayNhua: Boolean = false,

    @SerialName("diem_eco_cong")
    val diemEcoCong: Int = 0,

    @SerialName("ghi_chu")
    val ghiChu: String = "",

    @SerialName("chi_tiet_mon_tom_tat")
    val chiTietMonTomTat: String = "",

    @SerialName("trang_thai")
    val trangThai: String = "CHO_XAC_NHAN",

    @SerialName("da_lay_hang")
    val daLayHang: Boolean = false,

    @SerialName("ly_do_huy")
    val lyDoHuy: String = "",

    @SerialName("nguoi_huy")
    val nguoiHuy: String = "",

    @SerialName("giao_luc")
    val giaoLuc: String? = null,

    @SerialName("tao_luc")
    val taoLuc: String? = null,

    @SerialName("cap_nhat_luc")
    val capNhatLuc: String? = null
)
