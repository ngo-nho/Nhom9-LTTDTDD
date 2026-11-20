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
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.ute.foodgo.R
import com.ute.foodgo.databinding.SheetTaiXeLienHeQuanTriBinding

class HopThoaiLienHeQuanTri : BottomSheetDialogFragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val gd = SheetTaiXeLienHeQuanTriBinding.inflate(inflater, container, false)
        val so = CauHinhLienHeQuanTri.SO_DIEN_THOAI.replace(" ", "").trim()
        val email = CauHinhLienHeQuanTri.EMAIL.trim()
        val coSo = so.matches(Regex("\\+?[0-9]{9,15}"))
        val coEmail = email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
        gd.soDienThoai.text = if (coSo) CauHinhLienHeQuanTri.SO_DIEN_THOAI else getString(R.string.tai_xe_lien_he_chua_cap_nhat)
        gd.diaChiEmail.text = if (coEmail) email else getString(R.string.tai_xe_lien_he_chua_cap_nhat)
        gd.chuaCauHinh.isVisible = !coSo || !coEmail
        gd.goiQuanTri.isEnabled = coSo
        gd.guiEmail.isEnabled = coEmail
        gd.goiQuanTri.alpha = if (coSo) 1f else .45f
        gd.guiEmail.alpha = if (coEmail) 1f else .45f
        gd.goiQuanTri.setOnClickListener { if (coSo) moUngDung(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", so, null))) }
        gd.guiEmail.setOnClickListener { if (coEmail) moUngDung(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null))) }
        gd.dong.setOnClickListener { dismiss() }
        return gd.root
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

    private fun moUngDung(intent: Intent) {
        try { startActivity(intent) }
        catch (_: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.tai_xe_khong_co_ung_dung, Toast.LENGTH_SHORT).show()
        }
    }

    companion object { const val THE = "tai_xe_lien_he_quan_tri" }
}
