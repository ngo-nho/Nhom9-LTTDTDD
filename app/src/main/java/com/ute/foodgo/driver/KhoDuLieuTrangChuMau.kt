package com.ute.foodgo.driver

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/** Driver-only demo storage. Does not access Supabase. */
class KhoDuLieuTrangChuMau(context: Context) {
    private val luu = context.getSharedPreferences("tai_xe_trang_chu_mau", Context.MODE_PRIVATE)
    private val lichSu = KhoLichSuThuNhapMau(luu)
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
            .putString("ma_luot_chuyen", UUID.randomUUID().toString())
            .putLong("nhan_chuyen_luc", System.currentTimeMillis())
            .putBoolean("chuyen_ghep", deNghi.ghep).putBoolean("bo_${deNghi.ma}", true)
            .putString("buoc_giao", BuocGiaoHang.DEN_QUAN.name)
            .putBoolean("lay_0", false).putBoolean("lay_1", false)
            .putBoolean("giao_0", false).putBoolean("giao_1", false)
            .putBoolean("thu_0", false).putBoolean("thu_1", false).apply()
        return true
    }
    val chuyenVuaNhan get() = (luu.getString("ma_chuyen", null) ?: if (coChuyen) "mau_ghep" else null)?.let {
        DeNghiChuyen(it, luu.getBoolean("chuyen_ghep", false), 0)
    }
    val maLuotHienTai get() = luu.getString("ma_luot_chuyen", null) ?: "cu_${chuyenVuaNhan?.ma.orEmpty()}"
    val nhanChuyenLuc get() = luu.getLong("nhan_chuyen_luc", 0)
    val buocGiao: BuocGiaoHang
        get() = BuocGiaoHang.entries.firstOrNull { it.name == luu.getString("buoc_giao", null) }
            ?: BuocGiaoHang.DEN_QUAN
    fun daLay(viTri: Int) = luu.getBoolean("lay_$viTri", false)
    fun daGiao(viTri: Int) = luu.getBoolean("giao_$viTri", false)
    fun daThu(viTri: Int) = luu.getBoolean("thu_$viTri", false)
    val soDonDaGiao get() = chuyenVuaNhan?.cacDon?.indices?.count { daGiao(it) } ?: 0
    val diemDangGiao get() = chuyenVuaNhan?.cacDon?.indices?.firstOrNull { !daGiao(it) } ?: 0
    val cacKhoanThuNhap get() = lichSu.cacKhoan(chuyenVuaNhan)
    private fun laHomNay(luc: Long) = luc > 0 && java.time.Instant.ofEpochMilli(luc).atZone(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDate() == LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))
    val thuNhapHomNay get() = cacKhoanThuNhap.filter { laHomNay(it.giaoLuc) }.sumOf { it.thuNhap }
    val chuyenHomNay get() = cacKhoanThuNhap.filter { laHomNay(it.hoanThanhLuc) }.distinctBy { it.maLuot }.size
    val tongChuyenHoSo get() = 126 + cacKhoanThuNhap.filter { !it.maLuot.startsWith("mau_") && it.hoanThanhLuc > 0 }.distinctBy { it.maLuot }.size
    fun moPhongDangXuat(): Boolean {
        if (coChuyen) return false
        nhanDon = false
        return true
    }

    fun denQuan(): Boolean {
        if (!coChuyen || buocGiao != BuocGiaoHang.DEN_QUAN) return false
        luu.edit().putString("buoc_giao", BuocGiaoHang.LAY_HANG.name).apply()
        return true
    }
    fun danhDauLay(viTri: Int, daLay: Boolean) {
        if (coChuyen && buocGiao == BuocGiaoHang.LAY_HANG && viTri in (chuyenVuaNhan?.cacDon?.indices ?: IntRange.EMPTY)) {
            luu.edit().putBoolean("lay_$viTri", daLay).apply()
        }
    }
    fun batDauGiao(): Boolean {
        val chuyen = chuyenVuaNhan ?: return false
        if (!coChuyen || buocGiao != BuocGiaoHang.LAY_HANG || !chuyen.cacDon.indices.all { daLay(it) }) return false
        luu.edit().putString("buoc_giao", BuocGiaoHang.GIAO_HANG.name).apply()
        return true
    }
    fun danhDauThu(viTri: Int, daThu: Boolean) {
        if (coChuyen && buocGiao == BuocGiaoHang.GIAO_HANG && viTri == diemDangGiao) {
            luu.edit().putBoolean("thu_$viTri", daThu).apply()
        }
    }
    fun giaoDiemHienTai(): Boolean {
        val chuyen = chuyenVuaNhan ?: return false
        val viTri = diemDangGiao
        val don = chuyen.cacDon[viTri]
        if (!coChuyen || buocGiao != BuocGiaoHang.GIAO_HANG || daGiao(viTri)) return false
        if (don.canThu > 0 && !daThu(viTri)) return false
        val xong = chuyen.cacDon.indices.all { it == viTri || daGiao(it) }
        val capNhat = luu.edit().putBoolean("giao_$viTri", true)
        if (xong) capNhat.putBoolean("co_chuyen", false).putString("buoc_giao", BuocGiaoHang.HOAN_THANH.name)
        capNhat.putString("chi_tiet_$maLuotHienTai", JSONArray().apply {
            chuyen.cacDon.forEach { don -> put(JSONObject()
                .put("ma", don.ma).put("khach", don.tenKhach).put("dia_chi", don.diaChi)
                .put("tien_mon", don.tienMon).put("phi_giao", don.phiGiao)
                .put("tra_truoc", don.daThanhToan).put("khong_nhua", don.khongLayNhua)
                .put("mon", don.monAn)) }
        }.toString())
        lichSu.ghiNhan(chuyen, viTri, xong, capNhat)
        capNhat.apply()
        return true
    }
    fun guiBaoCaoSuCo(maChuyen: String, buocLucMo: String, phamVi: String, lyDo: String, ghiChu: String): Boolean {
        val chuyen = chuyenVuaNhan ?: return false
        if (!coChuyen || chuyen.ma != maChuyen || buocGiao.name != buocLucMo) return false
        val cacDon = chuyen.cacDon.filterIndexed { viTri, _ -> !daGiao(viTri) }
        val biAnhHuong = if (phamVi == "ca_chuyen") cacDon else cacDon.filter { it.ma == phamVi }
        if (biAnhHuong.isEmpty()) return false
        val lyDoHopLe = setOf("xe", "khac") + if (buocGiao == BuocGiaoHang.GIAO_HANG) setOf("khach") else setOf("quan")
        if (lyDo !in lyDoHopLe || ghiChu.length > 500 || (lyDo == "khac" && ghiChu.isBlank())) return false
        val baoCao = docBaoCao()
        for (i in 0 until baoCao.length()) {
            val cu = baoCao.getJSONObject(i)
            if (cu.optString("ma_chuyen") == maChuyen && cu.optString("pham_vi") == phamVi &&
                cu.optString("ly_do") == lyDo && cu.optString("ghi_chu") == ghiChu &&
                cu.optString("trang_thai") == "cho_xu_ly") return false
        }
        baoCao.put(JSONObject().put("ma_chuyen", maChuyen).put("pham_vi", phamVi)
            .put("cac_don", JSONArray(biAnhHuong.map { it.ma })).put("ly_do", lyDo)
            .put("ghi_chu", ghiChu).put("buoc_giao", buocLucMo)
            .put("gui_luc", System.currentTimeMillis()).put("trang_thai", "cho_xu_ly"))
        // Reporting does not change pickup, delivery, cash or income records.
        luu.edit().putString("bao_cao_su_co", baoCao.toString()).apply()
        return true
    }
    val coBaoCaoChoXuLy: Boolean get() {
        val ma = chuyenVuaNhan?.ma ?: return false
        val baoCao = docBaoCao()
        return (0 until baoCao.length()).any {
            val muc = baoCao.getJSONObject(it)
            muc.optString("ma_chuyen") == ma && muc.optString("trang_thai") == "cho_xu_ly"
        }
    }
    private fun docBaoCao() = runCatching { JSONArray(luu.getString("bao_cao_su_co", "[]")) }.getOrDefault(JSONArray())
    fun lichSuGiaoHang(): List<ChuyenLichSu> {
        val cacKhoan = cacKhoanThuNhap
        val lichSu = cacKhoan.groupBy { it.maLuot }.map { (maLuot, cacDon) ->
            val hoanThanh = cacDon.size == cacDon.first().soDonTrongChuyen && cacDon.all { it.hoanThanhLuc > 0 }
            ChuyenLichSu(maLuot, cacDon.map { it.maDon }, cacDon.first().tenQuan,
                cacDon.first().soDonTrongChuyen, cacDon.size, cacDon.maxOf { it.giaoLuc },
                cacDon.sumOf { it.thuNhap }, cacDon.sumOf { it.tienThuHo },
                if (hoanThanh) TrangThaiLichSu.HOAN_THANH else TrangThaiLichSu.CHUA_HOAN_TAT)
        }.toMutableList()
        val hienTai = chuyenVuaNhan
        if (coChuyen && hienTai != null) {
            val maLuot = maLuotHienTai
            val daGiao = cacKhoan.filter { it.maLuot == maLuot }
            lichSu.removeAll { it.maLuot == maLuot }
            lichSu += ChuyenLichSu(maLuot, hienTai.cacDon.map { it.ma }, hienTai.tenQuan,
                hienTai.cacDon.size, soDonDaGiao,
                daGiao.maxOfOrNull { it.giaoLuc } ?: nhanChuyenLuc.takeIf { it > 0 } ?: System.currentTimeMillis(),
                daGiao.sumOf { it.thuNhap }, hienTai.cacDon.indices.sumOf { if (daThu(it)) hienTai.cacDon[it].canThu else 0 },
                TrangThaiLichSu.DANG_GIAO)
        }
        return lichSu.sortedWith(compareByDescending<ChuyenLichSu> { it.trangThai == TrangThaiLichSu.DANG_GIAO }
            .thenByDescending { it.thoiDiem })
    }


    fun chiTietDonLichSu(chuyen: ChuyenLichSu): List<DonTrongDeNghi> {
        if (chuyen.maLuot == maLuotHienTai) return chuyenVuaNhan?.cacDon.orEmpty()
        if (chuyen.maLuot.startsWith("mau_")) return chuyen.cacMaDon.mapIndexed { i, ma ->
            DuLieuDonMau.donLichSu(ma, chuyen.soDon, i)
        }
        return runCatching {
            val mang = JSONArray(luu.getString("chi_tiet_${chuyen.maLuot}", "[]"))
            (0 until mang.length()).map { i ->
                val don = mang.getJSONObject(i)
                DonTrongDeNghi(don.getString("ma"), don.getString("khach"), don.getString("dia_chi"),
                    don.getInt("tien_mon"), don.getInt("phi_giao"), don.getBoolean("tra_truoc"),
                    don.getBoolean("khong_nhua"), don.getString("mon"))
            }
        }.getOrDefault(emptyList())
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
        if (coChuyen) {
            luu.edit().putString("ma_chuyen", "mau_ghep").putBoolean("chuyen_ghep", true)
                .putString("buoc_giao", BuocGiaoHang.GIAO_HANG.name)
                .putBoolean("lay_0", true).putBoolean("lay_1", true)
                .putBoolean("giao_0", true).putBoolean("thu_0", true).apply()
        }
        if (kichBan == "trong") {
            luu.edit().putLong("het_han_don", 0).putLong("het_han_ghep", 0).apply()
        } else if (nhanDon && !coChuyen) taoDeNghi()
    }
}
