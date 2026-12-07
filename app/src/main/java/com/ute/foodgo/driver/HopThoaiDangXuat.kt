package com.ute.foodgo.driver

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import com.ute.foodgo.databinding.DialogTaiXeDangXuatBinding

class HopThoaiDangXuat : DialogFragment() {
    private var giaoDien: DialogTaiXeDangXuatBinding? = null
    private var daXacNhan = false

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val gd = DialogTaiXeDangXuatBinding.inflate(layoutInflater)
        giaoDien = gd
        gd.oLai.setOnClickListener { dismiss() }
        gd.xacNhanDangXuat.setOnClickListener {
            if (!daXacNhan) {
                val kho = KhoDuLieuTrangChuMau(requireContext())
                if (!kho.moPhongDangXuat()) {
                    gd.thongBaoLoi.isVisible = true
                    gd.xacNhanDangXuat.isEnabled = false
                } else {
                    daXacNhan = true
                    gd.xacNhanDangXuat.isEnabled = false
                    val quanLy = parentFragmentManager
                    dismiss()
                    quanLy.setFragmentResult(KET_QUA, Bundle())
                }
            }
        }
        return Dialog(requireContext()).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(gd.root)
            setCanceledOnTouchOutside(false)
        }
    }

    override fun onStart() {
        super.onStart()
        val coChuyen = KhoDuLieuTrangChuMau(requireContext()).coChuyen
        giaoDien?.thongBaoLoi?.isVisible = coChuyen
        giaoDien?.xacNhanDangXuat?.isEnabled = !coChuyen
        val matDo = resources.displayMetrics.density
        val rong = (resources.displayMetrics.widthPixels * .86).toInt().coerceAtMost((560 * matDo).toInt())
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(rong, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onDestroyView() {
        giaoDien = null
        super.onDestroyView()
    }

    companion object {
        const val THE = "tai_xe_dang_xuat"
        const val KET_QUA = "tai_xe_da_dang_xuat_mau"
    }
}
