package com.ute.foodgo.driver

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.ute.foodgo.R
import com.ute.foodgo.databinding.SheetTaiXeLienHeQuanTriBinding
import kotlinx.coroutines.launch

class HopThoaiLienHeQuanTri : BottomSheetDialogFragment() {
    private var giaoDien: SheetTaiXeLienHeQuanTriBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val gd = SheetTaiXeLienHeQuanTriBinding.inflate(inflater, container, false)
        giaoDien = gd
        apDungThongTin(CauHinhLienHeQuanTri.SO_DIEN_THOAI, CauHinhLienHeQuanTri.EMAIL)
        gd.dong.setOnClickListener { dismiss() }
        return gd.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (PhienTaiXe.laCheDoSupabase(requireContext())) {
            viewLifecycleOwner.lifecycleScope.launch {
                val lienHe = KhoDuLieuDriverSupabase.taiLienHeQuanTri()
                if (lienHe != null && isAdded) {
                    apDungThongTin(lienHe.soDienThoai, lienHe.email)
                }
            }
        }
    }

    private fun apDungThongTin(soGoc: String, emailGoc: String) {
        val gd = giaoDien ?: return
        val so = soGoc.replace(" ", "").trim()
        val email = emailGoc.trim()
        val coSo = so.matches(Regex("\\+?[0-9]{9,15}"))
        val coEmail = email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
        gd.soDienThoai.text = if (coSo) soGoc.trim() else getString(R.string.tai_xe_lien_he_chua_cap_nhat)
        gd.diaChiEmail.text = if (coEmail) email else getString(R.string.tai_xe_lien_he_chua_cap_nhat)
        gd.chuaCauHinh.isVisible = !coSo || !coEmail
        gd.goiQuanTri.isEnabled = coSo
        gd.guiEmail.isEnabled = coEmail
        gd.goiQuanTri.alpha = if (coSo) 1f else .45f
        gd.guiEmail.alpha = if (coEmail) 1f else .45f
        gd.goiQuanTri.setOnClickListener { if (coSo) moUngDung(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", so, null))) }
        gd.guiEmail.setOnClickListener { if (coEmail) moUngDung(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null))) }
    }

    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.apply {
            maxHeight = (resources.configuration.screenHeightDp * resources.displayMetrics.density * .85).toInt()
            skipCollapsed = true
            state = BottomSheetBehavior.STATE_EXPANDED
        }
        (dialog as? BottomSheetDialog)?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            ?.setBackgroundColor(android.graphics.Color.TRANSPARENT)
    }

    override fun onDestroyView() {
        giaoDien = null
        super.onDestroyView()
    }

    private fun moUngDung(intent: Intent) {
        try { startActivity(intent) }
        catch (_: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.tai_xe_khong_co_ung_dung, Toast.LENGTH_SHORT).show()
        }
    }

    companion object { const val THE = "tai_xe_lien_he_quan_tri" }
}
