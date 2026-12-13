
package com.ute.foodgo.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VoucherKhachHang(
    @SerialName("id")
    val id: String = "",

    @SerialName("khach_hang_id")
    val khachHangId: String = "",

    @SerialName("uu_dai_id")
    val uuDaiId: String? = null,

    @SerialName("ma_voucher")
    val maVoucher: String = "",

    @SerialName("tieu_de")
    val tieuDe: String = "",

    @SerialName("giam_gia")
    val giamGia: Int = 0,

    @SerialName("don_toi_thieu")
    val donToiThieu: Int = 0,

    @SerialName("da_su_dung")
    val daSuDung: Boolean = false,

    @SerialName("don_hang_id")
    val donHangId: String? = null,

    @SerialName("doi_luc")
    val doiLuc: String? = null
)
