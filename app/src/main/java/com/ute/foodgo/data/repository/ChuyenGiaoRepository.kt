
package com.ute.foodgo.data.repository

import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.data.model.ChuyenGiao
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import io.github.jan.supabase.postgrest.postgrest
@Serializable
private data class NhanChuyenParams(
    @SerialName("p_tai_xe_id")
    val taiXeId: String,

    @SerialName("p_don_ids")
    val donIds: List<String>
)

@Serializable
private data class GiaoDonParams(
    @SerialName("p_tai_xe_id")
    val taiXeId: String,

    @SerialName("p_chuyen_giao_id")
    val chuyenGiaoId: String,

    @SerialName("p_don_hang_id")
    val donHangId: String,

    @SerialName("p_da_thu_tien_mat")
    val daThuTienMat: Boolean
)

@Serializable
private data class CapNhatBuocGiaoParams(
    @SerialName("p_tai_xe_id")
    val taiXeId: String,

    @SerialName("p_chuyen_giao_id")
    val chuyenGiaoId: String,

    @SerialName("p_buoc_moi")
    val buocMoi: String
)

object ChuyenGiaoRepository {

    suspend fun getByIds(ids: List<String>): List<ChuyenGiao> {
        if (ids.isEmpty()) return emptyList()
        return client.from("chuyen_giao").select {
            filter { isIn("id", ids.distinct()) }
        }.decodeList<ChuyenGiao>()
    }

    private val client
        get() = SupabaseClientProvider.client

    // Lấy tất cả chuyến giao
    suspend fun getAll(): List<ChuyenGiao> {
        return client.from("chuyen_giao")
            .select()
            .decodeList<ChuyenGiao>()
    }

    // Lấy chuyến giao theo ID
    suspend fun getById(id: String): ChuyenGiao? {
        return client.from("chuyen_giao")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeList<ChuyenGiao>()
            .firstOrNull()
    }

    // Lấy chuyến giao của tài xế
    suspend fun getByTaiXeId(taiXeId: String): List<ChuyenGiao> {
        return client.from("chuyen_giao")
            .select {
                filter {
                    eq("tai_xe_id", taiXeId)
                }
            }
            .decodeList<ChuyenGiao>()
    }

    // Lấy chuyến giao theo quán
    suspend fun getByQuanId(quanId: String): List<ChuyenGiao> {
        return client.from("chuyen_giao")
            .select {
                filter {
                    eq("quan_id", quanId)
                }
            }
            .decodeList<ChuyenGiao>()
    }

    // Lấy chuyến giao theo bước giao
    suspend fun getByBuocGiao(buocGiao: String): List<ChuyenGiao> {
        return client.from("chuyen_giao")
            .select {
                filter {
                    eq("buoc_giao", buocGiao)
                }
            }
            .decodeList<ChuyenGiao>()
    }

    // Tài xế nhận một hoặc hai đơn hàng
    // Database tự tạo chuyến giao và cập nhật các đơn liên quan
    suspend fun nhanChuyen(
        taiXeId: String,
        donIds: List<String>
    ): String {
        require(taiXeId.isNotBlank()) {
            "ID tài xế không được để trống"
        }

        require(donIds.size in 1..2) {
            "Một chuyến chỉ được nhận 1 hoặc 2 đơn hàng"
        }

        require(donIds.all { it.isNotBlank() }) {
            "ID đơn hàng không được để trống"
        }

        require(donIds.distinct().size == donIds.size) {
            "Danh sách đơn hàng không được trùng ID"
        }

        val params = NhanChuyenParams(
            taiXeId = taiXeId,
            donIds = donIds
        )

        return client.postgrest
            .rpc("tai_xe_nhan_chuyen", params)
            .decodeSingle<String>()
    }

    // Cập nhật bước giao: LAY_HANG hoặc GIAO_HANG
    // Database đồng bộ trạng thái chuyến, đơn hàng và tài xế
    suspend fun capNhatBuocGiao(
        taiXeId: String,
        chuyenGiaoId: String,
        buocMoi: String
    ): Boolean {
        require(taiXeId.isNotBlank()) {
            "ID tài xế không được để trống"
        }

        require(chuyenGiaoId.isNotBlank()) {
            "ID chuyến giao không được để trống"
        }

        require(buocMoi in setOf("LAY_HANG", "GIAO_HANG")) {
            "Bước giao không hợp lệ"
        }

        val params = CapNhatBuocGiaoParams(
            taiXeId = taiXeId,
            chuyenGiaoId = chuyenGiaoId,
            buocMoi = buocMoi
        )

        return client.postgrest
            .rpc("tai_xe_cap_nhat_buoc_giao", params)
            .decodeSingle<Boolean>()
    }

    // Tài xế xác nhận giao thành công một đơn trong chuyến
    // Database cập nhật đơn hàng, điểm Eco, tiền thu hộ,
    // thu nhập và trạng thái chuyến
    suspend fun xacNhanGiaoDon(
        taiXeId: String,
        chuyenGiaoId: String,
        donHangId: String,
        daThuTienMat: Boolean
    ): Boolean {
        require(taiXeId.isNotBlank()) {
            "ID tài xế không được để trống"
        }

        require(chuyenGiaoId.isNotBlank()) {
            "ID chuyến giao không được để trống"
        }

        require(donHangId.isNotBlank()) {
            "ID đơn hàng không được để trống"
        }

        val params = GiaoDonParams(
            taiXeId = taiXeId,
            chuyenGiaoId = chuyenGiaoId,
            donHangId = donHangId,
            daThuTienMat = daThuTienMat
        )

        return client.postgrest
            .rpc("tai_xe_giao_don", params)
            .decodeSingle<Boolean>()
    }
}
