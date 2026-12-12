package com.ute.foodgo.common

import android.content.Context

object PhienDangNhap {

    private const val PREF_NAME = "foodgo_phien"
    private const val KEY_ID = "tai_khoan_id"

    fun luu(context: Context, taiKhoan: TaiKhoan) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ID, taiKhoan.id)
            .apply()
    }

    fun layTaiKhoanHienTai(context: Context): TaiKhoan? {
        val id = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ID, null) ?: return null

        return TaiKhoanRepository.layDanhSach(context)
            .firstOrNull { it.id == id }
    }

    fun dangXuat(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_ID)
            .apply()
    }
}