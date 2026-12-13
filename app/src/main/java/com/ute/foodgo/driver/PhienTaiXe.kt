package com.ute.foodgo.driver

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.ute.foodgo.BuildConfig
import com.ute.foodgo.common.PhienDangNhap

/**
 * Quan ly phien dang nhap va che do du lieu cua module Tai xe.
 * Dong bo truc tiep voi PhienDangNhap chung (nhanh Men) va van co fallback "tx_01" khi chay doc lap.
 */
object PhienTaiXe {
    private const val PREF_PHIEN_CHUNG = "foodgo_phien"
    private const val KEY_TAI_KHOAN_ID_CU = "tai_khoan_id"

    private const val PREF_CHE_DO_DRIVER = "tai_xe_che_do_runtime"
    private const val KEY_KICH_BAN_DEBUG = "kich_ban_debug"

    const val TAI_XE_MAC_DINH_ID = "tx_01"

    fun layTaiXeId(context: Context): String {
        val tuPhienChung = PhienDangNhap.layTaiKhoanHienTai(context)?.id?.trim()
        if (!tuPhienChung.isNullOrEmpty()) return tuPhienChung

        val tuKeyCu = context.getSharedPreferences(PREF_PHIEN_CHUNG, Context.MODE_PRIVATE)
            .getString(KEY_TAI_KHOAN_ID_CU, null)
            ?.trim()
        return if (!tuKeyCu.isNullOrEmpty()) tuKeyCu else TAI_XE_MAC_DINH_ID
    }

    fun xoaPhienDangNhap(context: Context) {
        PhienDangNhap.dangXuat(context)
        context.getSharedPreferences(PREF_PHIEN_CHUNG, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_TAI_KHOAN_ID_CU)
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
