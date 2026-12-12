
package com.ute.foodgo.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ThongBao(
    @SerialName("id")
    val id: String = "",

    @SerialName("tai_khoan_id")
    val taiKhoanId: String = "",

    @SerialName("loai")
    val loai: String,

    @SerialName("tieu_de")
    val tieuDe: String = "",

    @SerialName("noi_dung")
    val noiDung: String = "",

    @SerialName("ma_dich")
    val maDich: String = "",

    @SerialName("da_doc")
    val daDoc: Boolean = false,

    @SerialName("tao_luc")
    val taoLuc: String? = null
)
