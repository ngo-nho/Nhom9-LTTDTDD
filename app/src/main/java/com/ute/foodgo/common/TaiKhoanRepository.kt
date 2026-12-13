package com.ute.foodgo.common

import android.util.Log
import android.util.Patterns
import com.ute.foodgo.BuildConfig
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
private data class TaiKhoanInsert(
    val id: String,

    @SerialName("ho_ten")
    val hoTen: String,

    @SerialName("so_dien_thoai")
    val soDienThoai: String,

    val email: String?,

    @SerialName("mat_khau")
    val matKhau: String,

    @SerialName("vai_tro")
    val vaiTro: String,

    @SerialName("trang_thai")
    val trangThai: String,

    @SerialName("dia_chi")
    val diaChi: String,

    @SerialName("loai_phuong_tien")
    val loaiPhuongTien: String,

    @SerialName("hang_xe")
    val hangXe: String,

    @SerialName("dong_xe")
    val dongXe: String,

    @SerialName("bien_so")
    val bienSo: String
)

@Serializable
private data class QuanAnInsert(
    val id: String,

    @SerialName("chu_quan_id")
    val chuQuanId: String,

    @SerialName("ten_quan")
    val tenQuan: String,

    @SerialName("dia_chi")
    val diaChi: String,

    @SerialName("so_dien_thoai")
    val soDienThoai: String,

    @SerialName("trang_thai")
    val trangThai: String
)

object TaiKhoanRepository {

    private const val TAG = "FOODGO_LOGIN"

    private val client
        get() = SupabaseClientProvider.client

    private val vaiTroHopLe = setOf(
        "KHACH_HANG",
        "CHU_QUAN",
        "TAI_XE",
        "ADMIN"
    )

    // Đăng nhập bằng email hoặc số điện thoại.
    suspend fun dangNhap(
        taiKhoanNhap: String,
        matKhau: String
    ): TaiKhoan? {

        require(taiKhoanNhap.isNotBlank()) {
            "Vui lòng nhập email hoặc số điện thoại"
        }

        require(matKhau.isNotBlank()) {
            "Vui lòng nhập mật khẩu"
        }

        val nhap = taiKhoanNhap.trim()
        val laEmail = nhap.contains("@")

        Log.d(TAG, "========== BẮT ĐẦU ĐĂNG NHẬP ==========")
        Log.d(TAG, "Tài khoản nhập vào: [$nhap]")
        Log.d(TAG, "Loại tài khoản: ${if (laEmail) "Email" else "Số điện thoại"}")
        Log.d(TAG, "Supabase URL: ${BuildConfig.SUPABASE_URL}")

        try {
            // Bước 1: Đọc danh sách tài khoản từ Supabase.
            val danhSachTaiKhoan = client
                .from("tai_khoan")
                .select()
                .decodeList<TaiKhoan>()

            Log.d(
                TAG,
                "Tổng số tài khoản đọc được: ${danhSachTaiKhoan.size}"
            )

            // Bước 2: Ghi thông tin tài khoản đọc được để kiểm tra.
            danhSachTaiKhoan.forEach { item ->
                Log.d(
                    TAG,
                    "ID=${item.id}, EMAIL=${item.email}, " +
                            "SO_DIEN_THOAI=${item.soDienThoai}, " +
                            "VAI_TRO=${item.vaiTro}"
                )
            }

            // Bước 3: Tìm tài khoản theo email hoặc số điện thoại.
            val taiKhoan = danhSachTaiKhoan.firstOrNull { item ->
                if (laEmail) {
                    item.email?.trim()?.equals(
                        nhap,
                        ignoreCase = true
                    ) == true
                } else {
                    item.soDienThoai.trim() == nhap
                }
            }

            Log.d(TAG, "Tài khoản tìm thấy: ${taiKhoan != null}")
            Log.d(TAG, "ID: ${taiKhoan?.id}")
            Log.d(TAG, "Email: ${taiKhoan?.email}")
            Log.d(TAG, "Vai trò: ${taiKhoan?.vaiTro}")
            Log.d(TAG, "Trạng thái: ${taiKhoan?.trangThai}")

            if (taiKhoan == null) {
                Log.e(TAG, "Không tìm thấy tài khoản")
                return null
            }

            // Bước 4: Kiểm tra mật khẩu.
            val matKhauHopLe = taiKhoan.matKhau == matKhau

            Log.d(TAG, "Mật khẩu khớp: $matKhauHopLe")

            if (!matKhauHopLe) {
                Log.e(TAG, "Mật khẩu không chính xác")
                return null
            }

            // Bước 5: Kiểm tra trạng thái tài khoản.
            if (taiKhoan.trangThai != "HOAT_DONG") {
                Log.e(
                    TAG,
                    "Tài khoản chưa được phép đăng nhập: ${taiKhoan.trangThai}"
                )

                throw IllegalStateException(
                    when (taiKhoan.trangThai) {
                        "CHO_DUYET" ->
                            "Tài khoản đang chờ Admin duyệt"

                        "BI_KHOA" ->
                            "Tài khoản đã bị khóa"

                        else ->
                            "Tài khoản chưa được kích hoạt"
                    }
                )
            }

            Log.d(TAG, "Đăng nhập thành công: ${taiKhoan.id}")
            Log.d(TAG, "========== KẾT THÚC ĐĂNG NHẬP ==========")

            return taiKhoan

        } catch (e: IllegalStateException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi truy vấn Supabase: ${e.message}", e)
            throw e
        }
    }

    // Đăng ký tài khoản và tạo quán ăn nếu là chủ quán.
    suspend fun dangKy(
        taiKhoan: TaiKhoan,
        tenQuan: String = "",
        diaChiQuan: String = ""
    ): String? {

        val hoTen = taiKhoan.hoTen.trim()
        val soDienThoai = taiKhoan.soDienThoai.trim()

        val email = taiKhoan.email
            ?.trim()
            ?.lowercase()
            ?.takeIf { it.isNotBlank() }

        if (hoTen.length < 3) {
            return "Họ tên phải có ít nhất 3 ký tự"
        }

        if (!soDienThoai.matches(Regex("^0[0-9]{9}$"))) {
            return "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0"
        }

        if (taiKhoan.matKhau.length < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự"
        }

        if (taiKhoan.vaiTro !in vaiTroHopLe) {
            return "Vai trò tài khoản không hợp lệ"
        }

        if (email != null &&
            !Patterns.EMAIL_ADDRESS.matcher(email).matches()
        ) {
            return "Email không hợp lệ"
        }

        if (taiKhoan.vaiTro == "CHU_QUAN") {
            if (email == null) {
                return "Chủ quán phải cung cấp email"
            }

            if (tenQuan.isBlank()) {
                return "Vui lòng nhập tên quán"
            }

            if (diaChiQuan.isBlank()) {
                return "Vui lòng nhập địa chỉ quán"
            }
        }

        if (taiKhoan.vaiTro == "TAI_XE" && email == null) {
            return "Tài xế phải cung cấp email"
        }

        // Kiểm tra số điện thoại trùng.
        val trungSoDienThoai = client.from("tai_khoan").select {
            filter {
                eq("so_dien_thoai", soDienThoai)
            }
        }.decodeList<TaiKhoan>().isNotEmpty()

        if (trungSoDienThoai) {
            return "Số điện thoại đã được đăng ký"
        }

        // Kiểm tra email trùng.
        if (email != null) {
            val trungEmail = client.from("tai_khoan").select {
                filter {
                    eq("email", email)
                }
            }.decodeList<TaiKhoan>().isNotEmpty()

            if (trungEmail) {
                return "Email đã được đăng ký"
            }
        }

        val taiKhoanId = UUID.randomUUID().toString()

        val trangThai = if (taiKhoan.vaiTro == "CHU_QUAN") {
            "CHO_DUYET"
        } else {
            "HOAT_DONG"
        }

        // Tạo tài khoản.
        client.from("tai_khoan").insert(
            TaiKhoanInsert(
                id = taiKhoanId,
                hoTen = hoTen,
                soDienThoai = soDienThoai,
                email = email,
                matKhau = taiKhoan.matKhau,
                vaiTro = taiKhoan.vaiTro,
                trangThai = trangThai,
                diaChi = if (taiKhoan.vaiTro == "CHU_QUAN") {
                    diaChiQuan.trim()
                } else {
                    taiKhoan.diaChi
                },
                loaiPhuongTien = taiKhoan.loaiPhuongTien,
                hangXe = taiKhoan.hangXe,
                dongXe = taiKhoan.dongXe,
                bienSo = taiKhoan.bienSo
            )
        )

        // Chủ quán được tạo thêm quán ăn.
        if (taiKhoan.vaiTro == "CHU_QUAN") {
            try {
                client.from("quan_an").insert(
                    QuanAnInsert(
                        id = UUID.randomUUID().toString(),
                        chuQuanId = taiKhoanId,
                        tenQuan = tenQuan.trim(),
                        diaChi = diaChiQuan.trim(),
                        soDienThoai = soDienThoai,
                        trangThai = "CHO_DUYET"
                    )
                )
            } catch (e: Exception) {
                client.from("tai_khoan").delete {
                    filter {
                        eq("id", taiKhoanId)
                    }
                }
                throw e
            }
        }

        return null
    }

    // Lấy tài khoản theo ID.
    suspend fun getById(id: String): TaiKhoan? {
        if (id.isBlank()) return null

        return client.from("tai_khoan").select {
            filter {
                eq("id", id)
            }
        }.decodeList<TaiKhoan>().firstOrNull()
    }

    // Lấy danh sách tài khoản.
    suspend fun getAll(): List<TaiKhoan> {
        return client.from("tai_khoan")
            .select()
            .decodeList<TaiKhoan>()
    }

    // Cập nhật trạng thái tài khoản (ví dụ duyệt chủ quán -> "HOAT_DONG", khóa -> "BI_KHOA").
    suspend fun capNhatTrangThai(
        id: String,
        trangThaiMoi: String
    ) {
        require(id.isNotBlank()) {
            "Không tìm thấy ID tài khoản"
        }

        client.from("tai_khoan").update({
            set("trang_thai", trangThaiMoi)
        }) {
            filter {
                eq("id", id)
            }
        }
    }

    // Đổi mật khẩu.
    suspend fun capNhatMatKhau(
        id: String,
        matKhauCu: String,
        matKhauMoi: String
    ) {
        require(id.isNotBlank()) {
            "Không tìm thấy tài khoản đăng nhập"
        }

        require(matKhauMoi.length >= 6) {
            "Mật khẩu mới phải có ít nhất 6 ký tự"
        }

        val taiKhoan = getById(id)
            ?: error("Không tìm thấy tài khoản")

        require(taiKhoan.matKhau == matKhauCu) {
            "Mật khẩu hiện tại không chính xác"
        }

        client.from("tai_khoan").update({
            set("mat_khau", matKhauMoi)
        }) {
            filter {
                eq("id", id)
            }
        }
    }
}