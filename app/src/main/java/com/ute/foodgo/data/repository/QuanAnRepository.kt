
package com.ute.foodgo.data.repository

import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.data.model.QuanAn
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class QuanAnInsert(
    val id: String,

    @SerialName("chu_quan_id")
    val chuQuanId: String?,

    @SerialName("ten_quan")
    val tenQuan: String,

    @SerialName("dia_chi")
    val diaChi: String,

    @SerialName("so_dien_thoai")
    val soDienThoai: String,

    @SerialName("gio_mo")
    val gioMo: String,

    @SerialName("gio_dong")
    val gioDong: String,

    @SerialName("phi_giao_hang")
    val phiGiaoHang: Int,

    @SerialName("vi_do")
    val viDo: Double,

    @SerialName("kinh_do")
    val kinhDo: Double,

    @SerialName("anh_url")
    val anhUrl: String,

    @SerialName("mo_ta")
    val moTa: String,

    @SerialName("danh_gia")
    val danhGia: Double,

    @SerialName("so_luot_danh_gia")
    val soLuotDanhGia: Int,

    @SerialName("ho_tro_don_xanh")
    val hoTroDonXanh: Boolean,

    @SerialName("dang_mo_cua")
    val dangMoCua: Boolean,

    @SerialName("trang_thai")
    val trangThai: String
)

object QuanAnRepository {

    private val client
        get() = SupabaseClientProvider.client

    private val trangThaiHopLe = setOf(
        "HOAT_DONG",
        "CHO_DUYET",
        "TAM_KHOA"
    )

    // Lấy danh sách tất cả quán ăn
    suspend fun getAll(): List<QuanAn> {
        return client.from("quan_an")
            .select()
            .decodeList<QuanAn>()
    }

    // Lấy quán ăn theo ID
    suspend fun getById(id: String): QuanAn? {
        require(id.isNotBlank()) {
            "ID quán không được để trống"
        }

        return client.from("quan_an")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeList<QuanAn>()
            .firstOrNull()
    }

    // Lấy danh sách quán theo ID chủ quán
    suspend fun getByChuQuanId(chuQuanId: String): List<QuanAn> {
        require(chuQuanId.isNotBlank()) {
            "ID chủ quán không được để trống"
        }

        return client.from("quan_an")
            .select {
                filter {
                    eq("chu_quan_id", chuQuanId)
                }
            }
            .decodeList<QuanAn>()
    }

    // Lấy danh sách quán theo trạng thái
    suspend fun getByTrangThai(trangThai: String): List<QuanAn> {
        require(trangThai in trangThaiHopLe) {
            "Trạng thái quán không hợp lệ"
        }

        return client.from("quan_an")
            .select {
                filter {
                    eq("trang_thai", trangThai)
                }
            }
            .decodeList<QuanAn>()
    }

    // Lấy các quán đang hoạt động
    suspend fun getQuanHoatDong(): List<QuanAn> {
        return getByTrangThai("HOAT_DONG")
    }

    // Cập nhật trạng thái mở / đóng cửa
    suspend fun updateDangMoCua(
        id: String,
        dangMoCua: Boolean
    ) {
        require(id.isNotBlank()) {
            "ID quán không được để trống"
        }

        client.from("quan_an").update({
            set("dang_mo_cua", dangMoCua)
        }) {
            filter {
                eq("id", id)
            }
        }
    }

    suspend fun updateDangMoCua(
        id: String,
        chuQuanId: String,
        dangMoCua: Boolean
    ) {
        require(id.isNotBlank() && chuQuanId.isNotBlank()) {
            "Thiếu thông tin quán hoặc chủ quán"
        }
        client.from("quan_an").update({
            set("dang_mo_cua", dangMoCua)
        }) {
            filter {
                eq("id", id)
                eq("chu_quan_id", chuQuanId)
            }
        }
    }

    // Thêm quán ăn
    // Database tự tạo tao_luc
    suspend fun insert(quanAn: QuanAn) {
        require(quanAn.id.isNotBlank()) {
            "ID quán không được để trống"
        }

        require(quanAn.tenQuan.isNotBlank()) {
            "Tên quán không được để trống"
        }

        require(quanAn.diaChi.isNotBlank()) {
            "Địa chỉ quán không được để trống"
        }

        require(quanAn.phiGiaoHang >= 0) {
            "Phí giao hàng không được âm"
        }

        require(quanAn.soLuotDanhGia >= 0) {
            "Số lượt đánh giá không được âm"
        }

        require(quanAn.trangThai in trangThaiHopLe) {
            "Trạng thái quán không hợp lệ"
        }

        client.from("quan_an").insert(
            QuanAnInsert(
                id = quanAn.id,
                chuQuanId = quanAn.chuQuanId,
                tenQuan = quanAn.tenQuan,
                diaChi = quanAn.diaChi,
                soDienThoai = quanAn.soDienThoai,
                gioMo = quanAn.gioMo,
                gioDong = quanAn.gioDong,
                phiGiaoHang = quanAn.phiGiaoHang,
                viDo = quanAn.viDo,
                kinhDo = quanAn.kinhDo,
                anhUrl = quanAn.anhUrl,
                moTa = quanAn.moTa,
                danhGia = quanAn.danhGia,
                soLuotDanhGia = quanAn.soLuotDanhGia,
                hoTroDonXanh = quanAn.hoTroDonXanh,
                dangMoCua = quanAn.dangMoCua,
                trangThai = quanAn.trangThai
            )
        )
    }

    // Cập nhật thông tin quán
    // Không thay đổi tao_luc
    suspend fun update(quanAn: QuanAn) {
        require(quanAn.id.isNotBlank()) {
            "ID quán không được để trống"
        }

        require(quanAn.tenQuan.isNotBlank()) {
            "Tên quán không được để trống"
        }

        require(quanAn.diaChi.isNotBlank()) {
            "Địa chỉ quán không được để trống"
        }

        require(quanAn.phiGiaoHang >= 0) {
            "Phí giao hàng không được âm"
        }

        require(quanAn.soLuotDanhGia >= 0) {
            "Số lượt đánh giá không được âm"
        }

        require(quanAn.trangThai in trangThaiHopLe) {
            "Trạng thái quán không hợp lệ"
        }

        client.from("quan_an").update({
            set("chu_quan_id", quanAn.chuQuanId)
            set("ten_quan", quanAn.tenQuan)
            set("dia_chi", quanAn.diaChi)
            set("so_dien_thoai", quanAn.soDienThoai)
            set("gio_mo", quanAn.gioMo)
            set("gio_dong", quanAn.gioDong)
            set("phi_giao_hang", quanAn.phiGiaoHang)
            set("vi_do", quanAn.viDo)
            set("kinh_do", quanAn.kinhDo)
            set("anh_url", quanAn.anhUrl)
            set("mo_ta", quanAn.moTa)
            set("danh_gia", quanAn.danhGia)
            set("so_luot_danh_gia", quanAn.soLuotDanhGia)
            set("ho_tro_don_xanh", quanAn.hoTroDonXanh)
            set("dang_mo_cua", quanAn.dangMoCua)
            set("trang_thai", quanAn.trangThai)
        }) {
            filter {
                eq("id", quanAn.id)
            }
        }
    }

    suspend fun updateForChuQuan(quanAn: QuanAn, chuQuanId: String) {
        require(chuQuanId.isNotBlank() && quanAn.id.isNotBlank()) {
            "Thiếu thông tin chủ quán hoặc quán ăn"
        }
        require(quanAn.chuQuanId == chuQuanId) {
            "Quán ăn không thuộc chủ quán hiện tại"
        }
        require(quanAn.tenQuan.isNotBlank() && quanAn.diaChi.isNotBlank()) {
            "Tên quán và địa chỉ không được để trống"
        }
        require(quanAn.phiGiaoHang >= 0) { "Phí giao hàng không được âm" }
        client.from("quan_an").update({
            set("ten_quan", quanAn.tenQuan)
            set("dia_chi", quanAn.diaChi)
            set("so_dien_thoai", quanAn.soDienThoai)
            set("gio_mo", quanAn.gioMo)
            set("gio_dong", quanAn.gioDong)
            set("phi_giao_hang", quanAn.phiGiaoHang)
            set("anh_url", quanAn.anhUrl)
            set("mo_ta", quanAn.moTa)
        }) {
            filter {
                eq("id", quanAn.id)
                eq("chu_quan_id", chuQuanId)
            }
        }
    }

    // Xóa quán ăn theo ID
    suspend fun delete(id: String) {
        require(id.isNotBlank()) {
            "ID quán không được để trống"
        }

        client.from("quan_an").delete {
            filter {
                eq("id", id)
            }
        }
    }
}
