
package com.ute.foodgo.data.repository

import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.data.model.ChiTietDonHang
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class ChiTietDonHangInsert(
    @SerialName("don_hang_id")
    val donHangId: String,

    @SerialName("mon_an_id")
    val monAnId: String? = null,

    @SerialName("ten_mon")
    val tenMon: String,

    @SerialName("so_luong")
    val soLuong: Int,

    @SerialName("don_gia")
    val donGia: Int,

    @SerialName("ghi_chu")
    val ghiChu: String = ""
)

object ChiTietDonHangRepository {

    suspend fun getByDonHangIds(ids: List<String>): List<ChiTietDonHang> {
        if (ids.isEmpty()) return emptyList()
        return client.from("chi_tiet_don_hang").select {
            filter { isIn("don_hang_id", ids.distinct()) }
        }.decodeList<ChiTietDonHang>()
    }

    private val client
        get() = SupabaseClientProvider.client

    // Kiểm tra dữ liệu trước khi thêm
    private fun validate(chiTiet: ChiTietDonHang) {
        require(chiTiet.donHangId.isNotBlank()) {
            "ID đơn hàng không được để trống"
        }

        require(chiTiet.tenMon.isNotBlank()) {
            "Tên món không được để trống"
        }

        require(chiTiet.soLuong > 0) {
            "Số lượng phải lớn hơn 0"
        }

        require(chiTiet.donGia >= 0) {
            "Đơn giá không được âm"
        }
    }

    // Lấy toàn bộ chi tiết đơn hàng
    suspend fun getAll(): List<ChiTietDonHang> {
        return client.from("chi_tiet_don_hang")
            .select()
            .decodeList<ChiTietDonHang>()
    }

    // Lấy chi tiết theo ID
    suspend fun getById(id: Long): ChiTietDonHang? {
        require(id > 0) {
            "ID chi tiết đơn hàng không hợp lệ"
        }

        return client.from("chi_tiet_don_hang")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeList<ChiTietDonHang>()
            .firstOrNull()
    }

    // Lấy danh sách món trong một đơn hàng
    suspend fun getByDonHangId(
        donHangId: String
    ): List<ChiTietDonHang> {
        require(donHangId.isNotBlank()) {
            "ID đơn hàng không được để trống"
        }

        return client.from("chi_tiet_don_hang")
            .select {
                filter {
                    eq("don_hang_id", donHangId)
                }
            }
            .decodeList<ChiTietDonHang>()
    }

    // Thêm một món vào chi tiết đơn hàng
    suspend fun insert(chiTiet: ChiTietDonHang) {
        validate(chiTiet)

        client.from("chi_tiet_don_hang").insert(
            ChiTietDonHangInsert(
                donHangId = chiTiet.donHangId,
                monAnId = chiTiet.monAnId,
                tenMon = chiTiet.tenMon,
                soLuong = chiTiet.soLuong,
                donGia = chiTiet.donGia,
                ghiChu = chiTiet.ghiChu
            )
        )
    }

    // Thêm nhiều món vào chi tiết đơn hàng
    suspend fun insertAll(
        danhSach: List<ChiTietDonHang>
    ) {
        require(danhSach.isNotEmpty()) {
            "Danh sách chi tiết đơn hàng không được rỗng"
        }

        danhSach.forEach { validate(it) }

        val duLieu = danhSach.map {
            ChiTietDonHangInsert(
                donHangId = it.donHangId,
                monAnId = it.monAnId,
                tenMon = it.tenMon,
                soLuong = it.soLuong,
                donGia = it.donGia,
                ghiChu = it.ghiChu
            )
        }

        client.from("chi_tiet_don_hang").insert(duLieu)
    }

    // Cập nhật số lượng và ghi chú món
    suspend fun update(
        id: Long,
        soLuong: Int,
        ghiChu: String
    ) {
        require(id > 0) {
            "ID chi tiết đơn hàng không hợp lệ"
        }

        require(soLuong > 0) {
            "Số lượng phải lớn hơn 0"
        }

        client.from("chi_tiet_don_hang").update({
            set("so_luong", soLuong)
            set("ghi_chu", ghiChu)
        }) {
            filter {
                eq("id", id)
            }
        }
    }

    // Xóa một món khỏi chi tiết đơn hàng
    suspend fun delete(id: Long) {
        require(id > 0) {
            "ID chi tiết đơn hàng không hợp lệ"
        }

        client.from("chi_tiet_don_hang").delete {
            filter {
                eq("id", id)
            }
        }
    }

    // Xóa toàn bộ chi tiết của đơn hàng
    suspend fun deleteByDonHangId(
        donHangId: String
    ) {
        require(donHangId.isNotBlank()) {
            "ID đơn hàng không được để trống"
        }

        client.from("chi_tiet_don_hang").delete {
            filter {
                eq("don_hang_id", donHangId)
            }
        }
    }
}
