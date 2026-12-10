package com.ute.foodgo.driver

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.ute.foodgo.BuildConfig

/**
 * Quan ly phien dang nhap va che do du lieu cua module Tai xe.
 * Doc dung SharedPreferences("foodgo_phien") / key "tai_khoan_id" trung khop voi nhanh Men.
 */
object PhienTaiXe {
    private const val PREF_PHIEN_CHUNG = "foodgo_phien"
    private const val KEY_TAI_KHOAN_ID = "tai_khoan_id"

    private const val PREF_CHE_DO_DRIVER = "tai_xe_che_do_runtime"
    private const val KEY_KICH_BAN_DEBUG = "kich_ban_debug"

    const val TAI_XE_MAC_DINH_ID = "tx_01"

    fun layTaiXeId(context: Context): String {
        val id = context.getSharedPreferences(PREF_PHIEN_CHUNG, Context.MODE_PRIVATE)
            .getString(KEY_TAI_KHOAN_ID, null)
            ?.trim()
        return if (!id.isNullOrEmpty()) id else TAI_XE_MAC_DINH_ID
    }

    fun xoaPhienDangNhap(context: Context) {
        context.getSharedPreferences(PREF_PHIEN_CHUNG, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_TAI_KHOAN_ID)
            .apply()
    }

    fun datCheDoKichBanDebug(context: Context, bat: Boolean) {
        context.getSharedPreferences(PREF_CHE_DO_DRIVER, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_KICH_BAN_DEBUG, bat)
            .apply()
    }

    fun laCheDoSupabase(context: Context): Boolean {
        val cauHinhHopLe = BuildConfig.SUPABASE_URL.startsWith("https://") &&
            BuildConfig.SUPABASE_PUBLISHABLE_KEY.startsWith("sb_publishable_")
        if (!cauHinhHopLe) return false
        if (BuildConfig.DEBUG) {
            val dangKichBanMock = context.getSharedPreferences(PREF_CHE_DO_DRIVER, Context.MODE_PRIVATE)
                .getBoolean(KEY_KICH_BAN_DEBUG, false)
            if (dangKichBanMock) return false
        }
        return true
    }

    /**
     * Sau khi ghep nhanh cua Men (co DangNhapActivity), tu dong dieu huong ve man Dang nhap.
     * Khi chay doc lap tren nhanh Duyen, mo lai TrangChuActivity o trang thai nghi.
     */
    fun dieuHuongSauDangXuat(activity: Activity) {
        val dangNhapClass = runCatching {
            Class.forName("com.ute.foodgo.common.DangNhapActivity")
        }.getOrNull()

        val dich = dangNhapClass ?: TrangChuActivity::class.java
        activity.startActivity(
            Intent(activity, dich).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        activity.finish()
    }
}
