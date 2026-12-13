
package com.ute.foodgo.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChuyenGiao(
    @SerialName("id")
    val id: String = "",

    @SerialName("ma_hien_thi")
    val maHienThi: String = "",

    @SerialName("tai_xe_id")
    val taiXeId: String? = null,

    @SerialName("quan_id")
    val quanId: String = "",

    @SerialName("la_chuyen_ghep")
    val laChuyenGhep: Boolean = false,

    @SerialName("duoc_admin_dieu_phoi")
    val duocAdminDieuPhoi: Boolean = false,

    @SerialName("buoc_giao")
    val buocGiao: String = "DEN_QUAN",

    @SerialName("tong_thu_nhap_tai_xe")
    val tongThuNhapTaiXe: Int = 0,

    @SerialName("tong_tien_thu_ho")
    val tongTienThuHo: Int = 0,

    @SerialName("nhan_luc")
    val nhanLuc: String? = null,

    @SerialName("den_quan_luc")
    val denQuanLuc: String? = null,

    @SerialName("lay_hang_luc")
    val layHangLuc: String? = null,

    @SerialName("hoan_thanh_luc")
    val hoanThanhLuc: String? = null,

    @SerialName("tao_luc")
    val taoLuc: String? = null
)
