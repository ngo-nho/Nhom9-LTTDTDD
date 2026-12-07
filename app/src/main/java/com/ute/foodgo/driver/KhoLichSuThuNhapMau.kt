package com.ute.foodgo.driver

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId

class KhoLichSuThuNhapMau(private val luu: SharedPreferences) {
    private val muiGio = ZoneId.of("Asia/Ho_Chi_Minh")

    fun cacKhoan(chuyen: DeNghiChuyen?): List<MucThuNhap> {
        val daLuu = docDaLuu().toMutableList()
        if (nhapMauCu(chuyen, daLuu)) luu.edit().putString("lich_su_thu_nhap", thanhJson(daLuu)).apply()
        return taoLichSuMau() + daLuu
    }

    fun ghiNhan(chuyen: DeNghiChuyen, viTri: Int, xong: Boolean, capNhat: SharedPreferences.Editor) {
        val cacKhoan = docDaLuu().toMutableList()
        nhapMauCu(chuyen, cacKhoan)
        val maLuot = maLuot(chuyen)
        val don = chuyen.cacDon[viTri]
        val bayGio = System.currentTimeMillis()
        if (cacKhoan.none { it.maLuot == maLuot && it.maDon == don.ma }) {
            cacKhoan += MucThuNhap(maLuot, don.ma, chuyen.tenQuan, chuyen.cacDon.size, bayGio,
                if (chuyen.ghep) 6000 else 15000, don.canThu)
        }
        val ketQua = if (xong) cacKhoan.map {
            if (it.maLuot == maLuot) it.copy(hoanThanhLuc = bayGio) else it
        } else cacKhoan
        capNhat.putLong("giao_luc_$viTri", bayGio).putString("lich_su_thu_nhap", thanhJson(ketQua))
    }

    private fun maLuot(chuyen: DeNghiChuyen) = luu.getString("ma_luot_chuyen", null) ?: "cu_${chuyen.ma}"

    private fun nhapMauCu(chuyen: DeNghiChuyen?, cacKhoan: MutableList<MucThuNhap>): Boolean {
        if (chuyen == null) return false
        val maLuot = maLuot(chuyen)
        val bayGio = System.currentTimeMillis()
        var thayDoi = false
        chuyen.cacDon.forEachIndexed { i, don ->
            if (luu.getBoolean("giao_$i", false) && cacKhoan.none { it.maLuot == maLuot && it.maDon == don.ma }) {
                cacKhoan += MucThuNhap(maLuot, don.ma, chuyen.tenQuan, chuyen.cacDon.size,
                    luu.getLong("giao_luc_$i", bayGio), if (chuyen.ghep) 6000 else 15000,
                    if (luu.getBoolean("thu_$i", false)) don.canThu else 0,
                    if (luu.getString("buoc_giao", "") == BuocGiaoHang.HOAN_THANH.name) bayGio else 0)
                thayDoi = true
            }
        }
        return thayDoi
    }

    private fun taoLichSuMau(): List<MucThuNhap> {
        val homNay = LocalDate.now(muiGio)
        val bayGio = System.currentTimeMillis()
        return buildList {
            for (cachNgay in 0..30) {
                val ngay = homNay.minusDays(cachNgay.toLong())
                val dauNgay = ngay.atStartOfDay(muiGio).toInstant().toEpochMilli()
                val soChuyen = if (cachNgay == 0) 8 else 2 + cachNgay % 4
                repeat(soChuyen) { i ->
                    // Five single trips + three batches today: 111,000 VND, 8 trips, 11 orders.
                    val ghep = if (cachNgay == 0) i >= 5 else (cachNgay + i) % 3 == 0
                    val soDon = if (ghep) 2 else 1
                    val luc = if (cachNgay == 0) dauNgay + ((bayGio - dauNgay - 60000).coerceAtLeast(0) / soChuyen) * (i + 1)
                        else ngay.atTime(9 + i * 2, 15).atZone(muiGio).toInstant().toEpochMilli()
                    repeat(soDon) { j ->
                        add(MucThuNhap("mau_${ngay}_$i", "FG${8000 + cachNgay * 20 + i * 2 + j}",
                            if (ghep) "Pizza Fresh" else "Quán Ăn Ngon", soDon, luc,
                            if (ghep) 6000 else 15000, if (j == 0) { if (ghep) 88000 else 100000 } else 0, luc))
                    }
                }
            }
        }
    }

    private fun docDaLuu(): List<MucThuNhap> = runCatching {
        val mang = JSONArray(luu.getString("lich_su_thu_nhap", "[]"))
        (0 until mang.length()).map { i ->
            val muc = mang.getJSONObject(i)
            MucThuNhap(muc.getString("ma_luot"), muc.getString("ma_don"), muc.getString("ten_quan"),
                muc.getInt("so_don"), muc.getLong("giao_luc"), muc.getInt("thu_nhap"),
                muc.getInt("thu_ho"), muc.optLong("hoan_thanh_luc"))
        }
    }.getOrDefault(emptyList())

    private fun thanhJson(cacKhoan: List<MucThuNhap>) = JSONArray().apply {
        cacKhoan.forEach {
            put(JSONObject().put("ma_luot", it.maLuot).put("ma_don", it.maDon).put("ten_quan", it.tenQuan)
                .put("so_don", it.soDonTrongChuyen).put("giao_luc", it.giaoLuc).put("thu_nhap", it.thuNhap)
                .put("thu_ho", it.tienThuHo).put("hoan_thanh_luc", it.hoanThanhLuc))
        }
    }.toString()
}
