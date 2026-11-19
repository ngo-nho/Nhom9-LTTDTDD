package com.ute.foodgo.driver

import android.content.Context

/** Driver-only demo storage. Does not access Supabase. */
class KhoDuLieuTrangChuMau(context: Context) {
    private val luu = context.getSharedPreferences("tai_xe_trang_chu_mau", Context.MODE_PRIVATE)
    var nhanDon: Boolean
        get() = luu.getBoolean("nhan_don", false)
        set(value) { luu.edit().putBoolean("nhan_don", value).apply() }
    var coChuyen: Boolean
        get() = luu.getBoolean("co_chuyen", false)
        private set(value) { luu.edit().putBoolean("co_chuyen", value).apply() }

    fun deNghi(): List<DeNghiChuyen> {
        // Seed once. Retry, rotation and reopening do not extend the same offer's deadline.
        if (!luu.contains("het_han_don")) taoDeNghi()
        return listOf(
            DeNghiChuyen("mau_don", false, luu.getLong("het_han_don", 0)),
            DeNghiChuyen("mau_ghep", true, luu.getLong("het_han_ghep", 0)),
        ).filter { !luu.getBoolean("bo_${it.ma}", false) && it.hetHanLuc > System.currentTimeMillis() }
    }
    fun boQua(ma: String) { luu.edit().putBoolean("bo_$ma", true).apply() }
    fun nhanChuyen(ma: String, hetHanLuc: Long): Boolean {
        if (!nhanDon || coChuyen) return false
        val deNghi = deNghi().firstOrNull { it.ma == ma && it.hetHanLuc == hetHanLuc } ?: return false
        if (deNghi.hetHanLuc <= System.currentTimeMillis()) return false
        // Store the whole trip in one edit; a second tap cannot accept another offer.
        luu.edit().putBoolean("co_chuyen", true).putString("ma_chuyen", deNghi.ma)
            .putBoolean("chuyen_ghep", deNghi.ghep).putBoolean("bo_${deNghi.ma}", true).apply()
        return true
    }
    val chuyenVuaNhan get() = luu.getString("ma_chuyen", null)?.let {
        DeNghiChuyen(it, luu.getBoolean("chuyen_ghep", false), 0)
    }
    private fun taoDeNghi() {
        val bayGio = System.currentTimeMillis()
        luu.edit().putLong("het_han_don", bayGio + 25_000)
            .putLong("het_han_ghep", bayGio + 45_000).apply()
    }
    /** Explicit debug scenarios, not business transitions. */
    fun chonKichBan(kichBan: String) {
        luu.edit().clear().apply()
        nhanDon = kichBan != "dang_nghi"
        coChuyen = kichBan == "dang_giao"
        if (kichBan == "trong") {
            luu.edit().putLong("het_han_don", 0).putLong("het_han_ghep", 0).apply()
        } else if (nhanDon && !coChuyen) taoDeNghi()
    }
}
