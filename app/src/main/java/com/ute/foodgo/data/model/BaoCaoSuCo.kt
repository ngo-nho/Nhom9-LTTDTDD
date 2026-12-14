
package com.ute.foodgo.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BaoCaoSuCo(
    @SerialName("id")
    val id: Long = 0,

    @SerialName("chuyen_giao_id")
    val chuyenGiaoId: String? = null,

    @SerialName("tai_xe_id")
    val taiXeId: String = "",

    @SerialName("pham_vi")
    val phamVi: String = "",

    @SerialName("cac_don_anh_huong")
    val cacDonAnhHuong: List<String> = emptyList(),

    @SerialName("buoc_giao")
    val buocGiao: String = "",

    @SerialName("ly_do")
    val lyDo: String = "",

    @SerialName("ghi_chu")
    val ghiChu: String = "",

    @SerialName("trang_thai")
    val trangThai: String = "CHO_XU_LY",

    @SerialName("tao_luc")
    val taoLuc: String? = null
)
