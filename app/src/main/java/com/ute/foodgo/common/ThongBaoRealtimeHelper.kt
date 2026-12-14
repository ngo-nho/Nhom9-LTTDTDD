package com.ute.foodgo.common

import com.ute.foodgo.data.model.ThongBao
import com.ute.foodgo.data.repository.ThongBaoRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
private data class TaiXeOnlineRow(
    val id: String,
    @SerialName("dang_truc_tuyen") val dangTrucTuyen: Boolean = false,
)

/**
 * Trung tam gui & doc thong bao realtime dung chung qua bang thong_bao cua Supabase
 * giua 3 actor: Khach hang <-> Chu quan <-> Tai xe.
 */
object ThongBaoRealtimeHelper {

    private fun taoId(tienTo: String): String {
        val random = UUID.randomUUID().toString().replace("-", "").take(10)
        return "${tienTo}_${System.currentTimeMillis()}_$random"
    }

    suspend fun gui(
        taiKhoanId: String?,
        loai: String,
        tieuDe: String,
        noiDung: String,
        maDich: String = "",
    ) {
        val dich = taiKhoanId?.trim().orEmpty()
        if (dich.isBlank()) return
        runCatching {
            withContext(Dispatchers.IO) {
                ThongBaoRepository.insert(
                    ThongBao(
                        id = taoId("tb"),
                        taiKhoanId = dich,
                        loai = loai,
                        tieuDe = tieuDe,
                        noiDung = noiDung,
                        maDich = maDich,
                        daDoc = false,
                    )
                )
            }
        }
    }

    suspend fun guiChoTaiXeDangTrucTuyen(
        loai: String,
        tieuDe: String,
        noiDung: String,
        maDich: String = "",
    ) {
        runCatching {
            withContext(Dispatchers.IO) {
                val dsTaiXe = SupabaseClientProvider.client.from("tai_khoan")
                    .select {
                        filter {
                            eq("vai_tro", "TAI_XE")
                            eq("trang_thai", "HOAT_DONG")
                        }
                    }
                    .decodeList<TaiXeOnlineRow>()
                val uuTien = dsTaiXe.filter { it.dangTrucTuyen }.ifEmpty { dsTaiXe }
                uuTien.forEach { tx ->
                    gui(
                        taiKhoanId = tx.id,
                        loai = loai,
                        tieuDe = tieuDe,
                        noiDung = noiDung,
                        maDich = maDich,
                    )
                }
            }
        }
    }

    suspend fun demChuaDoc(taiKhoanId: String?): Int {
        val id = taiKhoanId?.trim().orEmpty()
        if (id.isBlank()) return 0
        return runCatching {
            withContext(Dispatchers.IO) {
                ThongBaoRepository.getChuaDoc(id).size
            }
        }.getOrDefault(0)
    }
}
