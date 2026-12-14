package com.ute.foodgo.common

import android.content.Context
import org.json.JSONObject

object PhienDangNhap {

    private const val PREF_NAME = "foodgo_phien"
    private const val KEY_TAI_KHOAN = "tai_khoan"

    fun luu(context: Context, taiKhoan: TaiKhoan) {
        val json = JSONObject().apply {
            put("id", taiKhoan.id)
            put("hoTen", taiKhoan.hoTen)
            put("soDienThoai", taiKhoan.soDienThoai)
            put("email", taiKhoan.email ?: "")
            put("vaiTro", taiKhoan.vaiTro)
            put("trangThai", taiKhoan.trangThai)
            put("diaChi", taiKhoan.diaChi)
            put("diemEco", taiKhoan.diemEco)
            put("dangTrucTuyen", taiKhoan.dangTrucTuyen)
            put("trangThaiHoatDong", taiKhoan.trangThaiHoatDong)
            put("loaiPhuongTien", taiKhoan.loaiPhuongTien)
            put("hangXe", taiKhoan.hangXe)
            put("dongXe", taiKhoan.dongXe)
            put("bienSo", taiKhoan.bienSo)
        }

        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putString(KEY_TAI_KHOAN, json.toString())
            .apply()
    }

    fun layTaiKhoanHienTai(context: Context): TaiKhoan? {
        val json = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        ).getString(KEY_TAI_KHOAN, null) ?: return null

        return try {
            val obj = JSONObject(json)

            TaiKhoan(
                id = obj.optString("id"),
                hoTen = obj.optString("hoTen"),
                soDienThoai = obj.optString("soDienThoai"),
                email = obj.optString("email").ifBlank { null },
                vaiTro = obj.optString("vaiTro"),
                trangThai = obj.optString("trangThai"),
                diaChi = obj.optString("diaChi"),
                diemEco = obj.optInt("diemEco"),
                dangTrucTuyen = obj.optBoolean("dangTrucTuyen"),
                trangThaiHoatDong = obj.optString("trangThaiHoatDong"),
                loaiPhuongTien = obj.optString("loaiPhuongTien"),
                hangXe = obj.optString("hangXe"),
                dongXe = obj.optString("dongXe"),
                bienSo = obj.optString("bienSo")
            )
        } catch (e: Exception) {
            null
        }
    }

    fun dangXuat(context: Context) {
        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .remove(KEY_TAI_KHOAN)
            .apply()
    }
}