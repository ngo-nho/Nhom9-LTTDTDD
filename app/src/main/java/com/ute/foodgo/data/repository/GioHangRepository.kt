
package com.ute.foodgo.data.repository

import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.data.model.GioHang
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class GioHangInsert(
    @SerialName("khach_hang_id")
    val khachHangId: String,

    @SerialName("quan_id")
    val quanId: String,

    @SerialName("mon_an_id")
    val monAnId: String? = null,

    @SerialName("ten_mon")
    val tenMon: String,

    @SerialName("don_gia")
    val donGia: Int,

    @SerialName("so_luong")
    val soLuong: Int,

    @SerialName("ghi_chu")
    val ghiChu: String = ""
)

object GioHangRepository {

    private val client
        get() = SupabaseClientProvider.client

    // Lấy toàn bộ giỏ hàng
    suspend fun getAll(): List<GioHang> {
        return client.from("gio_hang")
            .select()
            .decodeList<GioHang>()
    }

    // Lấy giỏ hàng theo khách hàng
    suspend fun getByKhachHangId(
        khachHangId: String
    ): List<GioHang> {
        require(khachHangId.isNotBlank()) {
            "ID khách hàng không được để trống"
        }

        return client.from("gio_hang")
            .select {
                filter {
                    eq("khach_hang_id", khachHangId)
                }
            }
            .decodeList<GioHang>()
    }

    // Lấy giỏ hàng của khách hàng theo quán
    suspend fun getByKhachHangVaQuan(
        khachHangId: String,
        quanId: String
    ): List<GioHang> {
        require(khachHangId.isNotBlank()) {
            "ID khách hàng không được để trống"
        }

        require(quanId.isNotBlank()) {
            "ID quán không được để trống"
        }

        return client.from("gio_hang")
            .select {
                filter {
                    eq("khach_hang_id", khachHangId)
                    eq("quan_id", quanId)
                }
            }
            .decodeList<GioHang>()
    }

    // Thêm món vào giỏ hàng
    // ID và thời gian tạo do database tự xử lý
    suspend fun insert(gioHang: GioHang) {
        require(gioHang.khachHangId.isNotBlank()) {
            "ID khách hàng không được để trống"
        }

        require(gioHang.quanId.isNotBlank()) {
            "ID quán không được để trống"
        }

        require(gioHang.tenMon.isNotBlank()) {
            "Tên món ăn không được để trống"
        }

        require(gioHang.donGia >= 0) {
            "Đơn giá không được âm"
        }

        require(gioHang.soLuong > 0) {
            "Số lượng phải lớn hơn 0"
        }

        client.from("gio_hang").insert(
            GioHangInsert(
                khachHangId = gioHang.khachHangId,
                quanId = gioHang.quanId,
                monAnId = gioHang.monAnId,
                tenMon = gioHang.tenMon,
                donGia = gioHang.donGia,
                soLuong = gioHang.soLuong,
                ghiChu = gioHang.ghiChu
            )
        )
    }

    // Cập nhật số lượng và ghi chú
    suspend fun update(
        id: Long,
        soLuong: Int,
        ghiChu: String
    ) {
        require(id > 0) {
            "ID giỏ hàng không hợp lệ"
        }

        require(soLuong > 0) {
            "Số lượng phải lớn hơn 0"
        }

        client.from("gio_hang").update({
            set("so_luong", soLuong)
            set("ghi_chu", ghiChu)
        }) {
            filter {
                eq("id", id)
            }
        }
    }

    // Xóa một món khỏi giỏ hàng
    suspend fun delete(id: Long) {
        require(id > 0) {
            "ID giỏ hàng không hợp lệ"
        }

        client.from("gio_hang").delete {
            filter {
                eq("id", id)
            }
        }
    }

    // Xóa toàn bộ giỏ hàng của khách hàng
    suspend fun deleteByKhachHangId(
        khachHangId: String
    ) {
        require(khachHangId.isNotBlank()) {
            "ID khách hàng không được để trống"
        }

        client.from("gio_hang").delete {
            filter {
                eq("khach_hang_id", khachHangId)
            }
        }
    }

    // Xóa giỏ hàng của khách hàng tại một quán
    suspend fun deleteByKhachHangVaQuan(
        khachHangId: String,
        quanId: String
    ) {
        require(khachHangId.isNotBlank()) {
            "ID khách hàng không được để trống"
        }

        require(quanId.isNotBlank()) {
            "ID quán không được để trống"
        }

        client.from("gio_hang").delete {
            filter {
                eq("khach_hang_id", khachHangId)
                eq("quan_id", quanId)
            }
        }
    }
}
