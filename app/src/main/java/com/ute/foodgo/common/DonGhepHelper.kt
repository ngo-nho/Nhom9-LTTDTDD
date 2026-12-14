package com.ute.foodgo.common

import java.text.NumberFormat
import java.util.Locale

/**
 * Quan ly nghiep vu Don ghep da quan kieu GrabMore (1 khach dat nhieu quan trong 1 Gio hang tong hop,
 * 1 tai xe lay lan luot tung quan roi giao cung luc cho khach).
 *
 * Dung the [GHEP:GMxxxxxx] o dau truong ghi_chu cua don_hang de lien ket cac don con
 * ma khong can pha vo cau truc cot hien tai tren Supabase.
 */
object DonGhepHelper {
    private val REGEX_NHOM = Regex("""^\[GHEP:([A-Za-z0-9_-]+)]\s*""")

    const val PHI_GIAO_TIEU_CHUAN = 15_000
    const val PHI_GIAO_HOA_TOC = 20_000
    const val PHI_GHEP_THEM_MOI_QUAN = 3_000
    const val PHI_UU_TIEN_GHEP = 5_000

    fun taoMaNhomGhep(): String {
        val duoi = (System.currentTimeMillis() % 1_000_000L).toString().padStart(6, '0')
        return "GM$duoi"
    }

    fun ganMaNhomVaoGhiChu(maNhom: String?, ghiChuGoc: String): String {
        val sach = loaiBoTheNhom(ghiChuGoc)
        if (maNhom.isNullOrBlank()) return sach
        return if (sach.isBlank()) "[GHEP:$maNhom]" else "[GHEP:$maNhom] $sach"
    }

    fun tachMaNhomTuGhiChu(ghiChu: String?): String? {
        if (ghiChu.isNullOrBlank()) return null
        return REGEX_NHOM.find(ghiChu.trim())?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
    }

    fun loaiBoTheNhom(ghiChu: String?): String {
        if (ghiChu.isNullOrBlank()) return ""
        return REGEX_NHOM.replace(ghiChu.trim(), "").trim()
    }

    fun laDonGhepDaQuan(ghiChu: String?): Boolean = tachMaNhomTuGhiChu(ghiChu) != null

    /**
     * Tinh phi giao hop ly:
     * - 1 quan: 15.000d (tieu chuan) hoac 20.000d (hoa toc)
     * - >= 2 quan (GrabMore): 15.000d + 3.000d x (soQuan - 1); uu tien +5.000d
     *   (VD: 2 quan = 18.000d thay vi 30.000d -> tiet kiem 12.000d)
     */
    fun tinhPhiGiao(soQuan: Int, hoaToc: Boolean): Int {
        val n = soQuan.coerceAtLeast(1)
        if (n == 1) return if (hoaToc) PHI_GIAO_HOA_TOC else PHI_GIAO_TIEU_CHUAN
        val coBan = PHI_GIAO_TIEU_CHUAN + (n - 1) * PHI_GHEP_THEM_MOI_QUAN
        return if (hoaToc) coBan + PHI_UU_TIEN_GHEP else coBan
    }

    fun tinhTietKiemKhiGhep(soQuan: Int): Int {
        if (soQuan <= 1) return 0
        val phiDatRieng = soQuan * PHI_GIAO_TIEU_CHUAN
        return (phiDatRieng - tinhPhiGiao(soQuan, hoaToc = false)).coerceAtLeast(0)
    }

    fun chiaPhiGiaoChoTungDon(tongPhi: Int, soDon: Int): List<Int> {
        val n = soDon.coerceAtLeast(1)
        val moiDon = tongPhi / n
        val du = tongPhi - moiDon * n
        return List(n) { index -> if (index == 0) moiDon + du else moiDon }
    }

    fun dinhDangTien(soTien: Long): String {
        val formatter = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"))
        return "${formatter.format(soTien)}đ"
    }

    fun dinhDangTien(soTien: Int): String = dinhDangTien(soTien.toLong())
}
