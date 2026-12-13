package com.ute.foodgo.driver

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.databinding.DialogTaiXeDoiMatKhauBinding
import kotlinx.coroutines.launch

class HopThoaiDoiMatKhau : DialogFragment() {
    private var giaoDien: DialogTaiXeDoiMatKhauBinding? = null
    private var dangGui = false

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val gd = DialogTaiXeDoiMatKhauBinding.inflate(layoutInflater)
        giaoDien = gd

        gd.matKhauCu.doAfterTextChanged { gd.khungMatKhauCu.error = null }
        gd.matKhauMoi.doAfterTextChanged { gd.khungMatKhauMoi.error = null }
        gd.xacNhanMatKhau.doAfterTextChanged { gd.khungXacNhanMatKhau.error = null }

        gd.huy.setOnClickListener { if (!dangGui) dismiss() }
        gd.xacNhan.setOnClickListener { xuLyDoiMatKhau() }

        return Dialog(requireContext()).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(gd.root)
            setCanceledOnTouchOutside(false)
        }
    }

    override fun onStart() {
        super.onStart()
        val matDo = resources.displayMetrics.density
        val rong = (resources.displayMetrics.widthPixels * .88).toInt().coerceAtMost((540 * matDo).toInt())
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(rong, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    private fun xuLyDoiMatKhau() {
        val gd = giaoDien ?: return
        if (dangGui) return

        val cu = gd.matKhauCu.text?.toString().orEmpty()
        val moi = gd.matKhauMoi.text?.toString().orEmpty()
        val xacNhan = gd.xacNhanMatKhau.text?.toString().orEmpty()

        if (cu.isBlank()) {
            gd.khungMatKhauCu.error = getString(R.string.tai_xe_loi_nhap_mat_khau_cu)
            gd.matKhauCu.requestFocus()
            return
        }
        if (moi.length < 6) {
            gd.khungMatKhauMoi.error = getString(R.string.tai_xe_loi_mat_khau_ngan)
            gd.matKhauMoi.requestFocus()
            return
        }
        if (moi == cu) {
            gd.khungMatKhauMoi.error = getString(R.string.tai_xe_loi_mat_khau_trung)
            gd.matKhauMoi.requestFocus()
            return
        }
        if (xacNhan != moi) {
            gd.khungXacNhanMatKhau.error = getString(R.string.tai_xe_loi_mat_khau_khong_khop)
            gd.xacNhanMatKhau.requestFocus()
            return
        }

        dangGui = true
        gd.xacNhan.isEnabled = false
        gd.huy.isEnabled = false

        val taiXeId = PhienTaiXe.layTaiXeId(requireContext())
        lifecycleScope.launch {
            val ketQua = KhoDuLieuDriverSupabase.doiMatKhau(taiXeId, cu, moi)
            if (!isAdded) return@launch
            dangGui = false
            gd.xacNhan.isEnabled = true
            gd.huy.isEnabled = true

            when (ketQua) {
                KetQuaDoiMatKhau.THANH_CONG -> {
                    Toast.makeText(requireContext(), R.string.tai_xe_doi_mat_khau_thanh_cong, Toast.LENGTH_SHORT).show()
                    dismiss()
                }
                KetQuaDoiMatKhau.SAI_MAT_KHAU_CU -> {
                    gd.khungMatKhauCu.error = getString(R.string.tai_xe_loi_sai_mat_khau_cu)
                    gd.matKhauCu.requestFocus()
                }
                KetQuaDoiMatKhau.LOI_HE_THONG -> {
                    Toast.makeText(requireContext(), R.string.tai_xe_doi_mat_khau_that_bai, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        giaoDien = null
        super.onDestroyView()
    }

    companion object {
        const val THE = "tai_xe_doi_mat_khau"
    }
}
