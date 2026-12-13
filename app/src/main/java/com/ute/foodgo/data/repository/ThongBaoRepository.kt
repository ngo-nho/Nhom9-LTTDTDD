package com.ute.foodgo.data.repository

import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.data.model.ThongBao
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class ThongBaoInsert(
    val id: String,

    @SerialName("tai_khoan_id")
    val taiKhoanId: String,

    val loai: String,

    @SerialName("tieu_de")
    val tieuDe: String = "",

    @SerialName("noi_dung")
    val noiDung: String,

    @SerialName("ma_dich")
    val maDich: String = "",

    @SerialName("da_doc")
    val daDoc: Boolean = false
)

object ThongBaoRepository {

    private val client
        get() = SupabaseClientProvider.client

    // Lấy tất cả thông báo
    suspend fun getAll(): List<ThongBao> {
        return client.from("thong_bao")
            .select()
            .decodeList<ThongBao>()
    }

    // Lấy thông báo theo ID
    suspend fun getById(id: String): ThongBao? {
        return client.from("thong_bao")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeList<ThongBao>()
            .firstOrNull()
    }

    // Lấy thông báo theo tài khoản
    suspend fun getByTaiKhoanId(taiKhoanId: String): List<ThongBao> {
        return client.from("thong_bao")
            .select {
                filter {
                    eq("tai_khoan_id", taiKhoanId)
                }
            }
            .decodeList<ThongBao>()
    }

    // Lấy thông báo chưa đọc
    suspend fun getChuaDoc(taiKhoanId: String): List<ThongBao> {
        return client.from("thong_bao")
            .select {
                filter {
                    eq("tai_khoan_id", taiKhoanId)
                    eq("da_doc", false)
                }
            }
            .decodeList<ThongBao>()
    }

    // Lấy thông báo theo loại
    suspend fun getByLoai(
        taiKhoanId: String,
        loai: String
    ): List<ThongBao> {
        return client.from("thong_bao")
            .select {
                filter {
                    eq("tai_khoan_id", taiKhoanId)
                    eq("loai", loai)
                }
            }
            .decodeList<ThongBao>()
    }

    // Tạo thông báo
    suspend fun insert(thongBao: ThongBao) {
        client.from("thong_bao").insert(
            ThongBaoInsert(
                id = thongBao.id,
                taiKhoanId = thongBao.taiKhoanId,
                loai = thongBao.loai,
                tieuDe = thongBao.tieuDe,
                noiDung = thongBao.noiDung,
                maDich = thongBao.maDich,
                daDoc = thongBao.daDoc
            )
        )
    }

    // Đánh dấu một thông báo đã đọc
    suspend fun danhDauDaDoc(id: String) {
        client.from("thong_bao").update({
            set("da_doc", true)
        }) {
            filter {
                eq("id", id)
            }
        }
    }

    // Đánh dấu tất cả thông báo của tài khoản đã đọc
    suspend fun danhDauTatCaDaDoc(taiKhoanId: String) {
        client.from("thong_bao").update({
            set("da_doc", true)
        }) {
            filter {
                eq("tai_khoan_id", taiKhoanId)
                eq("da_doc", false)
            }
        }
    }

    // Xóa một thông báo
    suspend fun delete(id: String) {
        client.from("thong_bao").delete {
            filter {
                eq("id", id)
            }
        }
    }

    // Xóa tất cả thông báo của tài khoản
    suspend fun deleteByTaiKhoanId(taiKhoanId: String) {
        client.from("thong_bao").delete {
            filter {
                eq("tai_khoan_id", taiKhoanId)
            }
        }
    }
}