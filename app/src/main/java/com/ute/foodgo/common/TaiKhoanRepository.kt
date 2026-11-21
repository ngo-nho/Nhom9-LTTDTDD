package com.ute.foodgo.common

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object TaiKhoanRepository {

    private const val PREF_NAME = "foodgo_tai_khoan"
    private const val KEY_DANH_SACH = "danh_sach_tai_khoan"

    private fun getPrefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private fun docDanhSach(context: Context): MutableList<TaiKhoan> {
        val json = getPrefs(context).getString(KEY_DANH_SACH, "[]")
            ?: "[]"

        val danhSach = mutableListOf<TaiKhoan>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)

                danhSach.add(
                    TaiKhoan(
                        id = obj.optString("id"),
                        hoTen = obj.optString("hoTen"),
                        soDienThoai = obj.optString("soDienThoai"),
                        email = obj.optString("email"),
                        matKhau = obj.optString("matKhau"),
                        vaiTro = obj.optString("vaiTro"),
                        tenQuan = obj.optString("tenQuan"),
                        diaChiQuan = obj.optString("diaChiQuan"),
                        loaiPhuongTien = obj.optString("loaiPhuongTien"),
                        bienSo = obj.optString("bienSo")
                    )
                )
            }
        } catch (_: Exception) {
        }

        return danhSach
    }

    private fun luuDanhSach(context: Context, danhSach: List<TaiKhoan>) {
        val array = JSONArray()

        danhSach.forEach { tk ->
            val obj = JSONObject().apply {
                put("id", tk.id)
                put("hoTen", tk.hoTen)
                put("soDienThoai", tk.soDienThoai)
                put("email", tk.email)
                put("matKhau", tk.matKhau)
                put("vaiTro", tk.vaiTro)
                put("tenQuan", tk.tenQuan)
                put("diaChiQuan", tk.diaChiQuan)
                put("loaiPhuongTien", tk.loaiPhuongTien)
                put("bienSo", tk.bienSo)
            }

            array.put(obj)
        }

        getPrefs(context).edit()
            .putString(KEY_DANH_SACH, array.toString())
            .apply()
    }

    fun dangKy(
        context: Context,
        taiKhoan: TaiKhoan
    ): String? {
        val danhSach = docDanhSach(context)

        if (danhSach.any {
                it.soDienThoai == taiKhoan.soDienThoai
            }) {
            return "Số điện thoại đã được đăng ký"
        }

        if (taiKhoan.email.isNotBlank() &&
            danhSach.any {
                it.email.equals(taiKhoan.email, ignoreCase = true)
            }) {
            return "Email đã được đăng ký"
        }

        val taiKhoanMoi = taiKhoan.copy(
            id = UUID.randomUUID().toString()
        )

        danhSach.add(taiKhoanMoi)
        luuDanhSach(context, danhSach)

        return null
    }

    fun dangNhap(
        context: Context,
        taiKhoanNhap: String,
        matKhau: String
    ): TaiKhoan? {
        val danhSach = docDanhSach(context)

        return danhSach.firstOrNull {
            (it.soDienThoai == taiKhoanNhap ||
                    it.email.equals(taiKhoanNhap, ignoreCase = true)) &&
                    it.matKhau == matKhau
        }
    }

    fun layDanhSach(context: Context): List<TaiKhoan> {
        return docDanhSach(context)
    }
}