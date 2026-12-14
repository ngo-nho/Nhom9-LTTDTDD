package com.ute.foodgo.driver

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import com.ute.foodgo.R
import com.ute.foodgo.databinding.DialogTaiXeTongKetChuyenBinding
import com.ute.foodgo.databinding.ItemTaiXeDiemGiaoBinding
import java.text.NumberFormat
import java.util.Locale

/** Read-only summary: income is recorded at delivery, never when this dialog opens. */
class HopThoaiTongKetChuyen : DialogFragment() {
    private var giaoDien: DialogTaiXeTongKetChuyenBinding? = null
    private var chieuCaoDp = 280

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val gd = DialogTaiXeTongKetChuyenBinding.inflate(layoutInflater)
        giaoDien = gd
        val hopThoai = Dialog(requireContext()).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(gd.root)
            setCanceledOnTouchOutside(false)
        }
        gd.dongPopup.setOnClickListener { dismiss() }
        gd.veTrangChu.setOnClickListener {
            val quanLy = parentFragmentManager
            dismiss()
            quanLy.setFragmentResult(VE_TRANG_CHU, Bundle())
        }
        val maCanXem = requireArguments().getString("ma_chuyen")
        val dungSupabase = PhienTaiXe.laCheDoSupabase(requireContext())
        val sb = if (dungSupabase) KhoDuLieuDriverSupabase.chuyenVuaHoanThanhCache else null
        val kho = KhoDuLieuTrangChuMau(requireContext())

        val chuyen = if (dungSupabase) sb?.deNghi else kho.chuyenVuaNhan
        val hopLe = if (dungSupabase) {
            sb != null && sb.maLuot == maCanXem && sb.buocGiao == BuocGiaoHang.HOAN_THANH
        } else {
            chuyen != null && chuyen.ma == maCanXem && !kho.coChuyen &&
                kho.buocGiao == BuocGiaoHang.HOAN_THANH && chuyen.cacDon.indices.all { kho.daGiao(it) }
        }
        if (!hopLe || chuyen == null) {
            gd.hinhThanhCong.isVisible = false
            gd.tieuDe.setText(R.string.tai_xe_khong_co_tong_ket)
            gd.maChuyen.setText(R.string.tai_xe_du_lieu_khong_hop_le)
            gd.tienDo.isVisible = false
            gd.tongTien.isVisible = false
            return hopThoai
        }

        chieuCaoDp = if (chuyen.ghep) 660 else 560
        gd.tieuDe.setText(if (chuyen.ghep) R.string.tai_xe_hoan_tat_chuyen_ghep else R.string.tai_xe_giao_hang_thanh_cong)
        gd.maChuyen.text = if (chuyen.ghep) getString(R.string.tai_xe_ma_chuyen, chuyen.maHienThi)
            else getString(R.string.tai_xe_ma_don, chuyen.cacDon.first().ma)
        gd.tienDo.text = getString(R.string.tai_xe_tong_ket_tien_do, chuyen.cacDon.size, 1)
        chuyen.cacDon.forEachIndexed { i, don ->
            val hang = ItemTaiXeDiemGiaoBinding.inflate(layoutInflater, gd.cacDon, false)
            hang.tenKhach.text = getString(R.string.tai_xe_diem_va_khach, i + 1, don.tenKhach)
            hang.maDon.text = getString(R.string.tai_xe_ma_don, don.ma)
            hang.trangThai.setText(R.string.tai_xe_da_giao)
            hang.diaChi.isVisible = false
            hang.tienThu.text = if (don.daThanhToan) getString(R.string.tai_xe_da_tra_truoc)
                else getString(R.string.tai_xe_da_thu_tien, tien(don.canThu))
            gd.cacDon.addView(hang.root)
        }
        val daThu = if (dungSupabase) {
            chuyen.cacDon.sumOf { if (!it.daThanhToan && it.daThuTienMat) it.canThu else 0 }
        } else {
            chuyen.cacDon.indices.sumOf { if (kho.daThu(it)) chuyen.cacDon[it].canThu else 0 }
        }
        val thuNhap = if (dungSupabase) {
            chuyen.cacDon.sumOf { if (it.daGiao) it.thuNhapTaiXe else 0 }
        } else {
            chuyen.cacDon.indices.sumOf { if (kho.daGiao(it)) { if (chuyen.ghep) 6000 else 15000 } else 0 }
        }
        gd.tienDaThu.text = getString(R.string.tai_xe_tong_tien_mat_da_thu, tien(daThu))
        gd.thuNhap.text = getString(R.string.tai_xe_tong_thu_nhap_chuyen, tien(thuNhap))
        gd.baoCaoChoXuLy.isVisible = if (dungSupabase) sb?.coBaoCaoChoXuLy == true else kho.coBaoCaoChoXuLy
        return hopThoai
    }

    override fun onStart() {
        super.onStart()
        if (giaoDien == null) return
        val matDo = resources.displayMetrics.density
        val rong = (resources.displayMetrics.widthPixels * .86).toInt().coerceAtMost((560 * matDo).toInt())
        val caoToiDa = (resources.configuration.screenHeightDp * matDo * .85).toInt()
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(rong, (chieuCaoDp * matDo).toInt().coerceAtMost(caoToiDa))
    }

    override fun onDestroyView() {
        giaoDien = null
        super.onDestroyView()
    }

    private fun tien(so: Int) = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(so) + "đ"

    companion object {
        const val THE = "tai_xe_tong_ket_chuyen"
        const val VE_TRANG_CHU = "tai_xe_tong_ket_ve_trang_chu"
        fun tao(maChuyen: String) = HopThoaiTongKetChuyen().apply {
            arguments = Bundle().apply { putString("ma_chuyen", maChuyen) }
        }
    }
}
