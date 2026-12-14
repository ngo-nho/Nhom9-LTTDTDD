
package com.ute.foodgo.data.repository

import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.data.model.MonAn
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class MonAnInsert(
    val id: String,

    @SerialName("quan_id")
    val quanId: String,

    @SerialName("ten_mon")
    val tenMon: String,

    val gia: Int,

    @SerialName("danh_muc")
    val danhMuc: String,

    @SerialName("mo_ta")
    val moTa: String,

    @SerialName("anh_url")
    val anhUrl: String,

    @SerialName("con_mon")
    val conMon: Boolean
)

object MonAnRepository {

    private val client
        get() = SupabaseClientProvider.client

    // Lấy toàn bộ món ăn
    suspend fun getAll(): List<MonAn> {
        return client.from("mon_an")
            .select()
            .decodeList<MonAn>()
    }

    // Lấy món ăn theo ID
    suspend fun getById(id: String): MonAn? {
        require(id.isNotBlank()) {
            "ID món ăn không được để trống"
        }

        return client.from("mon_an")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeList<MonAn>()
            .firstOrNull()
    }

    // Lấy danh sách món ăn của một quán
    suspend fun getByQuanId(quanId: String): List<MonAn> {
        require(quanId.isNotBlank()) {
            "ID quán không được để trống"
        }

        return client.from("mon_an")
            .select {
                filter {
                    eq("quan_id", quanId)
                }
            }
            .decodeList<MonAn>()
    }

    // Lấy các món còn bán của một quán
    suspend fun getMonConBan(quanId: String): List<MonAn> {
        require(quanId.isNotBlank()) {
            "ID quán không được để trống"
        }

        return client.from("mon_an")
            .select {
                filter {
                    eq("quan_id", quanId)
                    eq("con_mon", true)
                }
            }
            .decodeList<MonAn>()
    }

    // Thêm món ăn
    // Database tự tạo tao_luc
    suspend fun insert(monAn: MonAn) {
        require(monAn.id.isNotBlank()) {
            "ID món ăn không được để trống"
        }

        require(monAn.quanId.isNotBlank()) {
            "ID quán không được để trống"
        }

        require(monAn.tenMon.isNotBlank()) {
            "Tên món ăn không được để trống"
        }

        require(monAn.gia >= 0) {
            "Giá món ăn không được âm"
        }

        client.from("mon_an").insert(
            MonAnInsert(
                id = monAn.id,
                quanId = monAn.quanId,
                tenMon = monAn.tenMon,
                gia = monAn.gia,
                danhMuc = monAn.danhMuc,
                moTa = monAn.moTa,
                anhUrl = monAn.anhUrl,
                conMon = monAn.conMon
            )
        )
    }

    // Cập nhật thông tin món ăn
    // Không thay đổi tao_luc
    suspend fun update(monAn: MonAn) {
        require(monAn.id.isNotBlank()) {
            "ID món ăn không được để trống"
        }

        require(monAn.quanId.isNotBlank()) {
            "ID quán không được để trống"
        }

        require(monAn.tenMon.isNotBlank()) {
            "Tên món ăn không được để trống"
        }

        require(monAn.gia >= 0) {
            "Giá món ăn không được âm"
        }

        client.from("mon_an").update({
            set("quan_id", monAn.quanId)
            set("ten_mon", monAn.tenMon)
            set("gia", monAn.gia)
            set("danh_muc", monAn.danhMuc)
            set("mo_ta", monAn.moTa)
            set("anh_url", monAn.anhUrl)
            set("con_mon", monAn.conMon)
        }) {
            filter {
                eq("id", monAn.id)
            }
        }
    }

    // Xóa món ăn
    suspend fun delete(id: String) {
        require(id.isNotBlank()) {
            "ID món ăn không được để trống"
        }

        client.from("mon_an").delete {
            filter {
                eq("id", id)
            }
        }
    }
}
