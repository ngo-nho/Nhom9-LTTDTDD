
package com.ute.foodgo.data.repository

import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.data.model.DonHang
import com.ute.foodgo.data.model.GioHang
import com.ute.foodgo.data.model.ChiTietDonHang
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
private data class DonHangInsert(
    val id: String,

    @SerialName("khach_hang_id")
    val khachHangId: String?,

    @SerialName("quan_id")
    val quanId: String,

    @SerialName("tai_xe_id")
    val taiXeId: String? = null,

    @SerialName("chuyen_giao_id")
    val chuyenGiaoId: String? = null,

    @SerialName("thu_tu_giao")
    val thuTuGiao: Int = 1,

    @SerialName("ten_khach")
    val tenKhach: String,

    @SerialName("so_dien_thoai_khach")
    val soDienThoaiKhach: String = "",

    @SerialName("dia_chi_giao")
    val diaChiGiao: String,

    @SerialName("vi_do_giao")
    val viDoGiao: Double = 16.0600,

    @SerialName("kinh_do_giao")
    val kinhDoGiao: Double = 108.2150,

    @SerialName("tien_mon")
    val tienMon: Int = 0,

    @SerialName("phi_giao")
    val phiGiao: Int = 15000,

    @SerialName("giam_gia")
    val giamGia: Int = 0,

    @SerialName("thu_nhap_tai_xe")
    val thuNhapTaiXe: Int = 15000,

    @SerialName("phuong_thuc_giao")
    val phuongThucGiao: String = "HOA_TOC",

    @SerialName("phuong_thuc_thanh_toan")
    val phuongThucThanhToan: String = "TIEN_MAT",

    @SerialName("da_thanh_toan")
    val daThanhToan: Boolean = false,

    @SerialName("da_thu_tien_mat")
    val daThuTienMat: Boolean = false,

    @SerialName("khong_lay_nhua")
    val khongLayNhua: Boolean = false,

    @SerialName("diem_eco_cong")
    val diemEcoCong: Int = 0,

    @SerialName("ghi_chu")
    val ghiChu: String = "",

    @SerialName("chi_tiet_mon_tom_tat")
    val chiTietMonTomTat: String = "",

    @SerialName("trang_thai")
    val trangThai: String = "CHO_XAC_NHAN",

    @SerialName("da_lay_hang")
    val daLayHang: Boolean = false,

    @SerialName("ly_do_huy")
    val lyDoHuy: String = "",

    @SerialName("nguoi_huy")
    val nguoiHuy: String = ""
)

object DonHangRepository {

    private val client
        get() = SupabaseClientProvider.client

    private val trangThaiHopLe = setOf(
        "CHO_XAC_NHAN",
        "DANG_CHUAN_BI",
        "CHO_TAI_XE",
        "DA_NHAN_CHUYEN",
        "DANG_LAY_HANG",
        "DANG_GIAO",
        "HOAN_THANH",
        "DA_HUY"
    )

    private val phuongThucGiaoHopLe = setOf(
        "HOA_TOC",
        "TIET_KIEM_GHEP"
    )

    private val phuongThucThanhToanHopLe = setOf(
        "TIEN_MAT",
        "CHUYEN_KHOAN",
        "VI_DIEN_TU"
    )

    private val nguoiHuyHopLe = setOf(
        "KHACH_HANG",
        "CHU_QUAN",
        "ADMIN"
    )

    // Lấy tất cả đơn hàng
    suspend fun getAll(): List<DonHang> {
        return client.from("don_hang")
            .select()
            .decodeList<DonHang>()
    }

    // Lấy đơn hàng theo ID
    suspend fun getById(id: String): DonHang? {
        require(id.isNotBlank()) {
            "ID đơn hàng không được để trống"
        }

        return client.from("don_hang")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeList<DonHang>()
            .firstOrNull()
    }

    // Lấy đơn hàng của khách hàng
    suspend fun getByKhachHangId(
        khachHangId: String
    ): List<DonHang> {
        require(khachHangId.isNotBlank()) {
            "ID khách hàng không được để trống"
        }

        return client.from("don_hang")
            .select {
                filter {
                    eq("khach_hang_id", khachHangId)
                }
            }
            .decodeList<DonHang>()
    }

    // Lấy đơn hàng của quán
    suspend fun getByQuanId(
        quanId: String
    ): List<DonHang> {
        require(quanId.isNotBlank()) {
            "ID quán không được để trống"
        }

        return client.from("don_hang")
            .select {
                filter {
                    eq("quan_id", quanId)
                }
            }
            .decodeList<DonHang>()
    }

    // Lấy đơn hàng của tài xế
    suspend fun getByTaiXeId(
        taiXeId: String
    ): List<DonHang> {
        require(taiXeId.isNotBlank()) {
            "ID tài xế không được để trống"
        }

        return client.from("don_hang")
            .select {
                filter {
                    eq("tai_xe_id", taiXeId)
                }
            }
            .decodeList<DonHang>()
    }

    // Lấy đơn hàng theo trạng thái
    suspend fun getByTrangThai(
        trangThai: String
    ): List<DonHang> {
        require(trangThai in trangThaiHopLe) {
            "Trạng thái đơn hàng không hợp lệ: $trangThai"
        }

        return client.from("don_hang")
            .select {
                filter {
                    eq("trang_thai", trangThai)
                }
            }
            .decodeList<DonHang>()
    }

    // Tạo đơn hàng
    suspend fun insert(donHang: DonHang) {
        require(donHang.id.isNotBlank()) {
            "ID đơn hàng không được để trống"
        }

        require(donHang.quanId.isNotBlank()) {
            "ID quán không được để trống"
        }

        require(donHang.tenKhach.isNotBlank()) {
            "Tên khách hàng không được để trống"
        }

        require(donHang.diaChiGiao.isNotBlank()) {
            "Địa chỉ giao hàng không được để trống"
        }

        require(donHang.thuTuGiao >= 1) {
            "Thứ tự giao không hợp lệ"
        }

        require(
            donHang.tienMon >= 0 &&
                    donHang.phiGiao >= 0 &&
                    donHang.giamGia >= 0 &&
                    donHang.thuNhapTaiXe >= 0 &&
                    donHang.diemEcoCong >= 0
        ) {
            "Giá trị tiền và điểm Eco không được âm"
        }

        require(donHang.phuongThucGiao in phuongThucGiaoHopLe) {
            "Phương thức giao không hợp lệ"
        }

        require(
            donHang.phuongThucThanhToan in
                    phuongThucThanhToanHopLe
        ) {
            "Phương thức thanh toán không hợp lệ"
        }

        require(donHang.trangThai in trangThaiHopLe) {
            "Trạng thái đơn hàng không hợp lệ"
        }

        require(
            donHang.nguoiHuy.isEmpty() ||
                    donHang.nguoiHuy in nguoiHuyHopLe
        ) {
            "Người hủy đơn không hợp lệ"
        }

        client.from("don_hang").insert(
            DonHangInsert(
                id = donHang.id,
                khachHangId = donHang.khachHangId,
                quanId = donHang.quanId,
                taiXeId = donHang.taiXeId,
                chuyenGiaoId = donHang.chuyenGiaoId,
                thuTuGiao = donHang.thuTuGiao,
                tenKhach = donHang.tenKhach,
                soDienThoaiKhach = donHang.soDienThoaiKhach,
                diaChiGiao = donHang.diaChiGiao,
                viDoGiao = donHang.viDoGiao,
                kinhDoGiao = donHang.kinhDoGiao,
                tienMon = donHang.tienMon,
                phiGiao = donHang.phiGiao,
                giamGia = donHang.giamGia,
                thuNhapTaiXe = donHang.thuNhapTaiXe,
                phuongThucGiao = donHang.phuongThucGiao,
                phuongThucThanhToan = donHang.phuongThucThanhToan,
                daThanhToan = donHang.daThanhToan,
                daThuTienMat = donHang.daThuTienMat,
                khongLayNhua = donHang.khongLayNhua,
                diemEcoCong = donHang.diemEcoCong,
                ghiChu = donHang.ghiChu,
                chiTietMonTomTat = donHang.chiTietMonTomTat,
                trangThai = donHang.trangThai,
                daLayHang = donHang.daLayHang,
                lyDoHuy = donHang.lyDoHuy,
                nguoiHuy = donHang.nguoiHuy
            )
        )
    }

    // Tạo đơn hàng kèm danh sách món
    suspend fun insert(
        donHang: DonHang,
        danhSachMon: List<GioHang>
    ) {
        require(danhSachMon.isNotEmpty()) {
            "Đơn hàng phải có ít nhất một món"
        }

        // Lưu thông tin đơn hàng trước
        insert(donHang)

        // Chuyển danh sách giỏ hàng thành chi tiết đơn hàng
        val danhSachChiTiet = danhSachMon.map { mon ->
            ChiTietDonHang(
                donHangId = donHang.id,
                monAnId = mon.monAnId,
                tenMon = mon.tenMon,
                soLuong = mon.soLuong,
                donGia = mon.donGia,
                ghiChu = mon.ghiChu
            )
        }

        // Lưu chi tiết món vào bảng chi_tiet_don_hang
        ChiTietDonHangRepository.insertAll(danhSachChiTiet)
    }

    // Cập nhật trạng thái đơn hàng
    suspend fun updateTrangThai(
        id: String,
        trangThai: String
    ) {
        require(id.isNotBlank()) {
            "ID đơn hàng không được để trống"
        }

        require(trangThai in trangThaiHopLe) {
            "Trạng thái đơn hàng không hợp lệ: $trangThai"
        }

        val thoiGianHienTai = Instant.now().toString()

        client.from("don_hang").update({
            set("trang_thai", trangThai)
            set("cap_nhat_luc", thoiGianHienTai)

            if (trangThai == "HOAN_THANH") {
                set("giao_luc", thoiGianHienTai)
            }
        }) {
            filter {
                eq("id", id)
            }
        }
    }

    // Hủy đơn hàng
    suspend fun huyDonHang(
        id: String,
        lyDoHuy: String,
        nguoiHuy: String
    ) {
        require(id.isNotBlank()) {
            "ID đơn hàng không được để trống"
        }

        require(nguoiHuy in nguoiHuyHopLe) {
            "Người hủy đơn không hợp lệ"
        }

        require(lyDoHuy.isNotBlank()) {
            "Vui lòng nhập lý do hủy đơn"
        }

        val don = getById(id) ?: error("Không tìm thấy đơn hàng")
        if (nguoiHuy == "KHACH_HANG") {
            check(don.trangThai == "CHO_XAC_NHAN") {
                "Đơn đã được quán xác nhận, không thể hủy."
            }
        }
        val daCapNhat = client.from("don_hang").update({
            set("trang_thai", "DA_HUY")
            set("ly_do_huy", lyDoHuy)
            set("nguoi_huy", nguoiHuy)
            set("cap_nhat_luc", Instant.now().toString())
        }) {
            select()
            filter {
                eq("id", id)
                if (nguoiHuy == "KHACH_HANG") eq("trang_thai", "CHO_XAC_NHAN")
            }
        }.decodeList<DonHang>()
        check(daCapNhat.isNotEmpty()) { "Đơn đã thay đổi trạng thái, vui lòng tải lại." }
    }

    // Xóa đơn hàng
    suspend fun delete(id: String) {
        require(id.isNotBlank()) {
            "ID đơn hàng không được để trống"
        }

        client.from("don_hang").delete {
            filter {
                eq("id", id)
            }
        }
    }
}
