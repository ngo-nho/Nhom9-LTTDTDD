
package com.ute.foodgo.data.repository

import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.data.model.VoucherKhachHang
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class VoucherKhachHangInsert(
    val id: String,

    @SerialName("khach_hang_id")
    val khachHangId: String,

    @SerialName("uu_dai_id")
    val uuDaiId: String?,

    @SerialName("ma_voucher")
    val maVoucher: String,

    @SerialName("tieu_de")
    val tieuDe: String,

    @SerialName("giam_gia")
    val giamGia: Int,

    @SerialName("don_toi_thieu")
    val donToiThieu: Int,

    @SerialName("da_su_dung")
    val daSuDung: Boolean = false,

    @SerialName("don_hang_id")
    val donHangId: String? = null
)

object VoucherKhachHangRepository {

    private val client
        get() = SupabaseClientProvider.client

    // Lấy tất cả voucher
    suspend fun getAll(): List<VoucherKhachHang> {
        return client.from("voucher_khach_hang")
            .select()
            .decodeList<VoucherKhachHang>()
    }

    // Lấy voucher theo ID
    suspend fun getById(id: String): VoucherKhachHang? {
        return client.from("voucher_khach_hang")
            .select {
                filter {
                    eq("id", id)
                }
            }
            .decodeList<VoucherKhachHang>()
            .firstOrNull()
    }

    // Lấy voucher của khách hàng
    suspend fun getByKhachHangId(
        khachHangId: String
    ): List<VoucherKhachHang> {
        return client.from("voucher_khach_hang")
            .select {
                filter {
                    eq("khach_hang_id", khachHangId)
                }
            }
            .decodeList<VoucherKhachHang>()
    }

    // Lấy voucher chưa sử dụng của khách hàng
    suspend fun getChuaSuDung(
        khachHangId: String
    ): List<VoucherKhachHang> {
        return client.from("voucher_khach_hang")
            .select {
                filter {
                    eq("khach_hang_id", khachHangId)
                    eq("da_su_dung", false)
                }
            }
            .decodeList<VoucherKhachHang>()
    }

    // Tìm voucher theo mã
    suspend fun getByMaVoucher(maVoucher: String): VoucherKhachHang? {
        return client.from("voucher_khach_hang")
            .select {
                filter {
                    eq("ma_voucher", maVoucher)
                }
            }
            .decodeList<VoucherKhachHang>()
            .firstOrNull()
    }

    // Thêm voucher cho khách hàng
    suspend fun insert(voucher: VoucherKhachHang) {
        client.from("voucher_khach_hang").insert(
            VoucherKhachHangInsert(
                id = voucher.id,
                khachHangId = voucher.khachHangId,
                uuDaiId = voucher.uuDaiId,
                maVoucher = voucher.maVoucher,
                tieuDe = voucher.tieuDe,
                giamGia = voucher.giamGia,
                donToiThieu = voucher.donToiThieu,
                daSuDung = voucher.daSuDung,
                donHangId = voucher.donHangId
            )
        )
    }

    // Đánh dấu voucher đã sử dụng
    suspend fun danhDauDaSuDung(
        id: String,
        donHangId: String
    ) {
        client.from("voucher_khach_hang").update({
            set("da_su_dung", true)
            set("don_hang_id", donHangId)
        }) {
            filter {
                eq("id", id)
            }
        }
    }

    // Xóa voucher
    suspend fun delete(id: String) {
        client.from("voucher_khach_hang").delete {
            filter {
                eq("id", id)
            }
        }
    }
}
