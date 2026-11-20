package com.ute.foodgo.driver

import android.content.Context
import com.ute.foodgo.R
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

class KhoThongBaoMau(private val context: Context) {
    private val luu = context.getSharedPreferences("tai_xe_thong_bao_mau", Context.MODE_PRIVATE)
    private val khoChuyen = KhoDuLieuTrangChuMau(context)

    fun danhSach(): List<ThongBaoTaiXe> {
        if (luu.getBoolean("danh_sach_trong", false)) return emptyList()
        val moc = if (luu.contains("moc_thong_bao")) luu.getLong("moc_thong_bao", 0) else
            System.currentTimeMillis().also { luu.edit().putLong("moc_thong_bao", it).apply() }
        val cacDeNghi = docDeNghi().toMutableList()
        if (khoChuyen.nhanDon && !khoChuyen.coChuyen) {
            khoChuyen.deNghi().forEach { chuyen ->
                val ma = "de_nghi_${chuyen.ma}_${chuyen.hetHanLuc}"
                if (cacDeNghi.none { it.ma == ma }) {
                    cacDeNghi += ThongBaoTaiXe(ma,
                        context.getString(if (chuyen.ghep) R.string.tai_xe_tb_chuyen_ghep else R.string.tai_xe_tb_don_moi, chuyen.tenQuan),
                        chuyen.hetHanLuc - if (chuyen.ghep) 45000L else 25000L, LoaiThongBao.DE_NGHI, chuyen.ma, chuyen.hetHanLuc)
                }
            }
        }
        val ganDay = cacDeNghi.sortedByDescending { it.thoiDiem }.take(20)
        luu.edit().putString("de_nghi_da_thong_bao", JSONArray().apply {
            ganDay.forEach { put(JSONObject().put("ma", it.ma).put("noi_dung", it.noiDung)
                .put("luc", it.thoiDiem).put("ma_dich", it.maDich).put("het_han", it.hetHanLuc)) }
        }.toString()).apply()
        val tatCa = ganDay.toMutableList()
        khoChuyen.lichSuGiaoHang().firstOrNull {
            it.maLuot.startsWith("mau_") && it.trangThai == TrangThaiLichSu.HOAN_THANH
        }?.let { chuyen ->
            val tien = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(chuyen.thuNhap) + "đ"
            tatCa += ThongBaoTaiXe("mau_hoan_thanh_${chuyen.maLuot}",
                context.getString(R.string.tai_xe_tb_chuyen_hoan_thanh,
                    chuyen.cacMaDon.joinToString(" + ") { "#$it" }, tien),
                chuyen.thoiDiem, LoaiThongBao.HOAN_THANH, chuyen.maLuot)
        }
        tatCa += ThongBaoTaiXe("mau_khach_huy", context.getString(R.string.tai_xe_tb_khach_huy_mau), moc - 60 * 60000, LoaiThongBao.HUY)
        if (khoChuyen.coChuyen) {
            tatCa += ThongBaoTaiXe("dang_giao_${khoChuyen.maLuotHienTai}", context.getString(R.string.tai_xe_tb_tiep_tuc_chuyen),
                khoChuyen.nhanChuyenLuc.takeIf { it > 0 } ?: moc, LoaiThongBao.DANG_GIAO, khoChuyen.maLuotHienTai)
        }
        khoChuyen.cacKhoanThuNhap.filter { !it.maLuot.startsWith("mau_") }.groupBy { it.maLuot }.values
            .filter { cacDon -> cacDon.all { it.hoanThanhLuc > 0 } }
            .sortedByDescending { cacDon -> cacDon.maxOf { it.hoanThanhLuc } }.take(10).forEach { cacDon ->
                val tien = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(cacDon.sumOf { it.thuNhap }) + "đ"
                tatCa += ThongBaoTaiXe("hoan_thanh_${cacDon.first().maLuot}",
                    context.getString(R.string.tai_xe_tb_chuyen_hoan_thanh, cacDon.joinToString(" + ") { "#${it.maDon}" }, tien),
                    cacDon.maxOf { it.hoanThanhLuc }, LoaiThongBao.HOAN_THANH, cacDon.first().maLuot)
            }
        return tatCa.sortedByDescending { it.thoiDiem }
    }

    fun daDoc(ma: String) = luu.getStringSet("da_doc", emptySet()).orEmpty().contains(ma)
    fun danhDauDoc(ma: String) {
        val daDoc = luu.getStringSet("da_doc", emptySet()).orEmpty().toMutableSet()
        daDoc.add(ma)
        luu.edit().putStringSet("da_doc", daDoc).apply()
    }
    fun docTatCa(cacThongBao: List<ThongBaoTaiXe>) {
        val daDoc = luu.getStringSet("da_doc", emptySet()).orEmpty().toMutableSet()
        daDoc.addAll(cacThongBao.map { it.ma })
        luu.edit().putStringSet("da_doc", daDoc).apply()
    }
    fun datCheDoTrong(trong: Boolean) { luu.edit().putBoolean("danh_sach_trong", trong).apply() }

    private fun docDeNghi(): List<ThongBaoTaiXe> = runCatching {
        val mang = JSONArray(luu.getString("de_nghi_da_thong_bao", "[]"))
        (0 until mang.length()).map { i ->
            val muc = mang.getJSONObject(i)
            ThongBaoTaiXe(muc.getString("ma"), muc.getString("noi_dung"), muc.getLong("luc"),
                LoaiThongBao.DE_NGHI, muc.getString("ma_dich"), muc.getLong("het_han"))
        }
    }.getOrDefault(emptyList())
}
