
package com.ute.foodgo.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UuDaiEco(
    @SerialName("id")
    val id: String = "",

    @SerialName("tieu_de")
    val tieuDe: String = "",

    @SerialName("mo_ta")
    val moTa: String = "",

    @SerialName("diem_can_doi")
    val diemCanDoi: Int,

    @SerialName("giam_gia")
    val giamGia: Int = 0,

    @SerialName("don_toi_thieu")
    val donToiThieu: Int = 0,

    @SerialName("con_hieu_luc")
    val conHieuLuc: Boolean = true
)
