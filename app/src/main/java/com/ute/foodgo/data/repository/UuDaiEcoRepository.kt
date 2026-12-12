
package com.ute.foodgo.data.repository

import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.data.model.UuDaiEco
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object UuDaiEcoRepository {

    private val client
        get() = SupabaseClientProvider.client

    // Lấy toàn bộ ưu đãi
    suspend fun getAll(): List<UuDaiEco> {
        return client.from("uu_dai_eco")
            .select()
            .decodeList<UuDaiEco>()
    }

    // Lấy ưu đãi theo ID
    suspend fun getById(id: String): UuDaiEco? {
        return client.from("uu_dai_eco")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeList<UuDaiEco>()
            .firstOrNull()
    }

    // Lấy các ưu đãi còn hiệu lực
    suspend fun getConHieuLuc(): List<UuDaiEco> {
        return client.from("uu_dai_eco")
            .select {
                filter {
                    eq("con_hieu_luc", true)
                }
            }
            .decodeList<UuDaiEco>()
    }

    // Thêm ưu đãi
    suspend fun insert(uuDai: UuDaiEco) {
        client.from("uu_dai_eco").insert(
            uuDai
        )
    }

    // Cập nhật thông tin ưu đãi
    suspend fun update(uuDai: UuDaiEco) {
        client.from("uu_dai_eco").update({
            set("tieu_de", uuDai.tieuDe)
            set("mo_ta", uuDai.moTa)
            set("diem_can_doi", uuDai.diemCanDoi)
            set("giam_gia", uuDai.giamGia)
            set("don_toi_thieu", uuDai.donToiThieu)
            set("con_hieu_luc", uuDai.conHieuLuc)
        }) {
            filter {
                eq("id", uuDai.id)
            }
        }
    }

    // Cập nhật trạng thái hiệu lực
    suspend fun updateTrangThai(id: String, conHieuLuc: Boolean) {
        client.from("uu_dai_eco").update({
            set("con_hieu_luc", conHieuLuc)
        }) {
            filter {
                eq("id", id)
            }
        }
    }

    // Xóa ưu đãi
    suspend fun delete(id: String) {
        client.from("uu_dai_eco").delete {
            filter {
                eq("id", id)
            }
        }
    }
}
