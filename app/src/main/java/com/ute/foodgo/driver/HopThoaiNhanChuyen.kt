package com.ute.foodgo.driver

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import com.ute.foodgo.R
import com.ute.foodgo.databinding.DialogTaiXeHetHanBinding
import com.ute.foodgo.databinding.DialogTaiXeNhanChuyenBinding
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil

/** A child of Home. Back dismisses the preview without refusing the offer. */
class HopThoaiNhanChuyen : DialogFragment() {
    private var giaoDien: DialogTaiXeNhanChuyenBinding? = null
    private var daGui = false

    private fun layDeNghi(): DeNghiChuyen {
        val ma = requireArguments().getString("ma").orEmpty()
        val ghep = requireArguments().getBoolean("ghep")
        val han = requireArguments().getLong("han")
        if (PhienTaiXe.laCheDoSupabase(requireContext())) {
            KhoDuLieuDriverSupabase.layDeNghiTrongCache(ma)?.let { return it }
        }
        return DeNghiChuyen(ma, ghep, han)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val hopThoai = Dialog(requireContext())
        hopThoai.requestWindowFeature(Window.FEATURE_NO_TITLE)
        hopThoai.setCanceledOnTouchOutside(false)
        if (requireArguments().getBoolean("khong_con")) {
            hienKhongConKhaDung(hopThoai)
        } else {
            val gd = DialogTaiXeNhanChuyenBinding.inflate(layoutInflater)
            giaoDien = gd
            gd.quayLai.setOnClickListener { dismiss() }
            val chuyen = layDeNghi()
            val nhanLoai = when {
                chuyen.laGhepDaQuan -> "Chuyến ghép đa quán (${chuyen.cacDon.size} quán)"
                chuyen.ghep -> getString(R.string.tai_xe_ghep)
                else -> getString(R.string.tai_xe_hoa_toc)
            }
            gd.loaiChuyen.text = if (chuyen.duocAdminDieuPhoi) {
                getString(R.string.tai_xe_dieu_phoi_nhan, nhanLoai)
            } else nhanLoai
            gd.quan.text = if (chuyen.laGhepDaQuan) {
                chuyen.cacDon.mapIndexed { idx, d ->
                    "Quán ${idx + 1}: ${d.tenQuan.ifBlank { chuyen.tenQuan }} (${d.diaChiQuan})"
                }.joinToString("\n")
            } else {
                getString(R.string.tai_xe_quan_nhan, chuyen.tenQuan, chuyen.diaChiQuan)
            }
            gd.loTrinh.text = when {
                chuyen.laGhepDaQuan -> "Lộ trình: Lấy lần lượt ${chuyen.cacDon.size} quán → Giao cùng lúc cho 1 khách"
                chuyen.ghep -> getString(R.string.tai_xe_tuyen_ghep)
                else -> getString(R.string.tai_xe_tuyen_don)
            }
            gd.chiTietDon.text = if (chuyen.laGhepDaQuan) {
                val khach = chuyen.cacDon.first()
                val danhSachQuanMon = chuyen.cacDon.mapIndexed { viTri, don ->
                    "Quán ${viTri + 1}: ${don.tenQuan} (#${don.ma})\n• Món: ${don.monAn.ifBlank { "Theo đơn" }}\n• Tiền món: ${tien(don.tienMon)} · Phí giao: ${tien(don.phiGiao)}"
                }.joinToString("\n\n")
                "$danhSachQuanMon\n\nGiao tới khách: ${khach.tenKhach}\nĐịa chỉ: ${khach.diaChi}\nThanh toán: ${
                    getString(if (khach.daThanhToan) R.string.tai_xe_da_tra_truoc else R.string.tai_xe_tien_mat)
                } · Cần thu: ${tien(chuyen.cacDon.sumOf { it.canThu })}"
            } else {
                chuyen.cacDon.mapIndexed { viTri, don ->
                    getString(
                        R.string.tai_xe_chi_tiet_de_nghi, viTri + 1, don.ma, don.tenKhach, don.diaChi,
                        tien(don.tienMon), tien(don.phiGiao),
                        getString(if (don.daThanhToan) R.string.tai_xe_da_tra_truoc else R.string.tai_xe_tien_mat),
                        tien(don.canThu),
                    )
                }.joinToString("\n\n")
            }
            if (PhienTaiXe.laCheDoSupabase(requireContext())) {
                gd.quangDuong.text = getString(
                    R.string.tai_xe_khoang_cach_thuc_te_card,
                    QuanLyGpsTaiXe.dinhDangKhoangCach(chuyen.khoangCachDenQuanKm),
                    QuanLyGpsTaiXe.dinhDangKhoangCach(chuyen.khoangCachGiaoKm),
                )
            } else {
                gd.quangDuong.setText(if (chuyen.ghep) R.string.tai_xe_khoang_cach_ghep else R.string.tai_xe_khoang_cach_don)
            }
            gd.thuNhap.text = getString(R.string.tai_xe_du_kien_nhan, tien(chuyen.thuNhapDuKien))
            gd.tongCanThu.text = getString(R.string.tai_xe_tong_can_thu, tien(chuyen.cacDon.sumOf { it.canThu }))
            gd.nhanChuyen.setText(if (chuyen.ghep) R.string.tai_xe_nhan_ca_chuyen else R.string.tai_xe_nhan_chuyen)
            gd.nhanChuyen.setOnClickListener { guiKetQua("nhan") }
            gd.tuChoi.setOnClickListener { guiKetQua("tu_choi") }
            hopThoai.setContentView(gd.root)
        }
        return hopThoai
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        capNhatThoiGian()
        chinhKichThuoc()
    }

    fun capNhatThoiGian() {
        val gd = giaoDien ?: return
        if (daGui || !isAdded) return
        val chuyen = layDeNghi()
        val conHopLe = if (PhienTaiXe.laCheDoSupabase(requireContext())) {
            KhoDuLieuDriverSupabase.layDeNghiTrongCache(chuyen.ma) != null &&
                KhoDuLieuDriverSupabase.chuyenHienTaiCache == null
        } else {
            val kho = KhoDuLieuTrangChuMau(requireContext())
            kho.nhanDon && !kho.coChuyen && kho.deNghi().any {
                it.ma == chuyen.ma && it.hetHanLuc == chuyen.hetHanLuc
            }
        }
        if (!conHopLe || chuyen.hetHanLuc <= System.currentTimeMillis()) {
            dialog?.let { hienKhongConKhaDung(it) }
            chinhKichThuoc()
            return
        }
        val giay = ceil((chuyen.hetHanLuc - System.currentTimeMillis()) / 1000.0).toLong().coerceAtLeast(0)
        val chu = String.format(Locale.ROOT, "%02d:%02d", giay / 60, giay % 60)
        if (gd.demNguoc.text.toString() != chu) gd.demNguoc.text = chu
    }

    private fun guiKetQua(hanhDong: String) {
        if (daGui) return
        capNhatThoiGian()
        val gd = giaoDien ?: return
        daGui = true
        gd.nhanChuyen.isEnabled = false
        gd.tuChoi.isEnabled = false
        val chuyen = layDeNghi()
        dismiss()
        parentFragmentManager.setFragmentResult(
            KET_QUA,
            bundleOf("ma" to chuyen.ma, "han" to chuyen.hetHanLuc, "hanh_dong" to hanhDong),
        )
    }

    private fun hienKhongConKhaDung(hopThoai: Dialog) {
        giaoDien = null
        requireArguments().putBoolean("khong_con", true)
        val gd = DialogTaiXeHetHanBinding.inflate(layoutInflater)
        gd.veTrangChu.setOnClickListener { dismiss() }
        hopThoai.setContentView(gd.root)
    }

    private fun chinhKichThuoc() {
        val matDo = resources.displayMetrics.density
        val rong = (resources.displayMetrics.widthPixels * .86).toInt().coerceAtMost((560 * matDo).toInt())
        val cao = if (giaoDien == null) android.view.ViewGroup.LayoutParams.WRAP_CONTENT else {
            val mucTieu = if (requireArguments().getBoolean("ghep")) 640 else 510
            (mucTieu * matDo).toInt().coerceAtMost((resources.configuration.screenHeightDp * matDo * .84).toInt())
        }
        dialog?.window?.setLayout(rong, cao)
    }

    override fun onDestroyView() {
        giaoDien = null
        super.onDestroyView()
    }

    private fun tien(soTien: Int) = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(soTien) + "đ"

    companion object {
        const val THE = "tai_xe_nhan_chuyen"
        const val KET_QUA = "tai_xe_ket_qua_nhan_chuyen"
        fun tao(chuyen: DeNghiChuyen) = HopThoaiNhanChuyen().apply {
            arguments = bundleOf("ma" to chuyen.ma, "ghep" to chuyen.ghep, "han" to chuyen.hetHanLuc)
        }
        fun khongConKhaDung() = HopThoaiNhanChuyen().apply {
            arguments = bundleOf("khong_con" to true)
        }
    }
}
