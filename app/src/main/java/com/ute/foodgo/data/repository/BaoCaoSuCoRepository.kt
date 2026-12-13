
package com.ute.foodgo.data.repository

import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.data.model.BaoCaoSuCo
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class BaoCaoSuCoInsert(
    @SerialName("chuyen_giao_id")
    val chuyenGiaoId: String?,

    @SerialName("tai_xe_id")
    val taiXeId: String,

    @SerialName("pham_vi")
    val phamVi: String,

    @SerialName("cac_don_anh_huong")
    val cacDonAnhHuong: List<String>,

    @SerialName("buoc_giao")
    val buocGiao: String,

    @SerialName("ly_do")
    val lyDo: String,

    @SerialName("ghi_chu")
    val ghiChu: String,

    @SerialName("trang_thai")
    val trangThai: String
)

object BaoCaoSuCoRepository {

    private val client
        get() = SupabaseClientProvider.client

    // Lấy tất cả báo cáo sự cố
    suspend fun getAll(): List<BaoCaoSuCo> {
        return client.from("bao_cao_su_co")
            .select()
            .decodeList<BaoCaoSuCo>()
    }

    // Lấy báo cáo theo ID
    suspend fun getById(id: Long): BaoCaoSuCo? {
        return client.from("bao_cao_su_co")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeList<BaoCaoSuCo>()
            .firstOrNull()
    }

    // Lấy báo cáo của tài xế
    suspend fun getByTaiXeId(taiXeId: String): List<BaoCaoSuCo> {
        return client.from("bao_cao_su_co")
            .select {
                filter {
                    eq("tai_xe_id", taiXeId)
                }
            }
            .decodeList<BaoCaoSuCo>()
    }

    // Lấy báo cáo theo chuyến giao
    suspend fun getByChuyenGiaoId(chuyenGiaoId: String): List<BaoCaoSuCo> {
        return client.from("bao_cao_su_co")
            .select {
                filter {
                    eq("chuyen_giao_id", chuyenGiaoId)
                }
            }
            .decodeList<BaoCaoSuCo>()
    }

    // Lấy báo cáo theo trạng thái
    suspend fun getByTrangThai(trangThai: String): List<BaoCaoSuCo> {
        return client.from("bao_cao_su_co")
            .select {
                filter {
                    eq("trang_thai", trangThai)
                }
            }
            .decodeList<BaoCaoSuCo>()
    }

    // Tạo báo cáo sự cố
    suspend fun insert(baoCao: BaoCaoSuCo) {
        client.from("bao_cao_su_co").insert(
            BaoCaoSuCoInsert(
                chuyenGiaoId = baoCao.chuyenGiaoId,
                taiXeId = baoCao.taiXeId,
                phamVi = baoCao.phamVi,
                cacDonAnhHuong = baoCao.cacDonAnhHuong,
                buocGiao = baoCao.buocGiao,
                lyDo = baoCao.lyDo,
                ghiChu = baoCao.ghiChu,
                trangThai = baoCao.trangThai
            )
        )
    }

    // Cập nhật trạng thái xử lý
    suspend fun updateTrangThai(id: Long, trangThai: String) {
        client.from("bao_cao_su_co").update({
            set("trang_thai", trangThai)
        }) {
            filter {
                eq("id", id)
            }
        }
    }

    // Cập nhật ghi chú xử lý
    suspend fun updateGhiChu(id: Long, ghiChu: String) {
        client.from("bao_cao_su_co").update({
            set("ghi_chu", ghiChu)
        }) {
            filter {
                eq("id", id)
            }
        }
    }

    // Xóa báo cáo
    suspend fun delete(id: Long) {
        client.from("bao_cao_su_co").delete {
            filter {
                eq("id", id)
            }
        }
    }
}
