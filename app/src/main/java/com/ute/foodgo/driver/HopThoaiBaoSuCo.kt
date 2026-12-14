package com.ute.foodgo.driver

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.RadioGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.radiobutton.MaterialRadioButton
import com.ute.foodgo.R
import com.ute.foodgo.databinding.SheetTaiXeBaoSuCoBinding
import kotlinx.coroutines.launch

class HopThoaiBaoSuCo : BottomSheetDialogFragment() {
    private var giaoDien: SheetTaiXeBaoSuCoBinding? = null
    private lateinit var kho: KhoDuLieuTrangChuMau
    private var phamViDaChon = ""
    private var lyDoDaChon = "xe"
    private var daGui = false
    private var dangGui = false
    private val phamViTheoNut = mutableMapOf<Int, String>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val gd = SheetTaiXeBaoSuCoBinding.inflate(inflater, container, false)
        giaoDien = gd
        return gd.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val gd = giaoDien ?: return
        kho = KhoDuLieuTrangChuMau(requireContext())
        val dungSupabase = PhienTaiXe.laCheDoSupabase(requireContext())
        val sb = if (dungSupabase) KhoDuLieuDriverSupabase.chuyenHienTaiCache else null
        val chuyen = if (dungSupabase) sb?.deNghi else kho.chuyenVuaNhan
        val buocHienTai = if (dungSupabase) (sb?.buocGiao ?: BuocGiaoHang.DEN_QUAN) else kho.buocGiao
        val diemHienTai = if (dungSupabase) (sb?.diemDangGiao ?: 0) else kho.diemDangGiao

        phamViDaChon = savedInstanceState?.getString("pham_vi")
            ?: chuyen?.cacDon?.getOrNull(diemHienTai)?.ma.orEmpty()
        lyDoDaChon = savedInstanceState?.getString("ly_do") ?: "xe"
        daGui = savedInstanceState?.getBoolean("da_gui") ?: false
        gd.thongTinChuyen.text = getString(
            R.string.tai_xe_pham_vi_su_co,
            if (chuyen?.ghep == true) getString(R.string.tai_xe_ghep)
            else chuyen?.cacDon?.firstOrNull()?.let { getString(R.string.tai_xe_ma_don, it.ma) }.orEmpty(),
        )

        gd.phamVi.isSaveEnabled = false
        phamViTheoNut.clear()
        if (chuyen?.ghep == true) themPhamVi("ca_chuyen", getString(R.string.tai_xe_ca_chuyen), true)
        chuyen?.cacDon?.forEachIndexed { i, don ->
            val daGiao = if (dungSupabase) don.daGiao else kho.daGiao(i)
            val tieuDe = if (daGiao) getString(R.string.tai_xe_don_da_giao_su_co, don.ma)
                else getString(R.string.tai_xe_pham_vi_don, don.ma, don.tenKhach)
            themPhamVi(don.ma, tieuDe, !daGiao)
        }
        gd.phamVi.setOnCheckedChangeListener { _, id -> phamViDaChon = phamViTheoNut[id].orEmpty() }
        val dangGiao = buocHienTai == BuocGiaoHang.GIAO_HANG
        gd.lyDoKhach.isVisible = dangGiao
        gd.lyDoQuan.isVisible = !dangGiao
        if ((lyDoDaChon == "khach" && !dangGiao) || (lyDoDaChon == "quan" && dangGiao)) lyDoDaChon = "xe"
        gd.lyDo.check(when (lyDoDaChon) {
            "khach" -> R.id.lyDoKhach
            "quan" -> R.id.lyDoQuan
            "khac" -> R.id.lyDoKhac
            else -> R.id.lyDoXe
        })
        gd.lyDo.setOnCheckedChangeListener { _, id ->
            lyDoDaChon = when (id) {
                R.id.lyDoXe -> "xe"
                R.id.lyDoKhach -> "khach"
                R.id.lyDoQuan -> "quan"
                R.id.lyDoKhac -> "khac"
                else -> ""
            }
            gd.khungGhiChu.error = null
        }
        gd.ghiChu.setText(savedInstanceState?.getString("ghi_chu").orEmpty())
        gd.ghiChu.doAfterTextChanged { gd.khungGhiChu.error = null }
        gd.quayLai.setOnClickListener { dismiss() }
        gd.guiBaoCao.setOnClickListener { if (daGui) dismiss() else guiBaoCao() }
        hienKetQuaNeuCo()
    }

    private fun themPhamVi(ma: String, tieuDe: String, choChon: Boolean) {
        val gd = giaoDien ?: return
        val nut = MaterialRadioButton(requireContext()).apply {
            id = View.generateViewId()
            layoutParams = RadioGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            minHeight = (48 * resources.displayMetrics.density).toInt()
            text = tieuDe
            textSize = 14f
            isEnabled = choChon
            isSaveEnabled = false
        }
        phamViTheoNut[nut.id] = ma
        gd.phamVi.addView(nut)
        if (choChon && ma == phamViDaChon) gd.phamVi.check(nut.id)
    }

    private fun guiBaoCao() {
        val gd = giaoDien ?: return
        if (dangGui || daGui) return
        if (phamViDaChon.isBlank() || lyDoDaChon.isBlank()) {
            thongBao(R.string.tai_xe_chon_pham_vi_ly_do)
            return
        }
        val ghiChu = gd.ghiChu.text?.toString()?.trim().orEmpty()
        if (lyDoDaChon == "khac" && ghiChu.isBlank()) {
            gd.khungGhiChu.error = getString(R.string.tai_xe_nhap_ly_do_khac)
            gd.ghiChu.requestFocus()
            return
        }
        dangGui = true
        gd.guiBaoCao.isEnabled = false
        val maChuyen = requireArguments().getString("ma_chuyen").orEmpty()
        val buocLucMo = requireArguments().getString("buoc_luc_mo").orEmpty()

        if (PhienTaiXe.laCheDoSupabase(requireContext())) {
            val sb = KhoDuLieuDriverSupabase.chuyenHienTaiCache
            if (sb == null || sb.maLuot != maChuyen) {
                dangGui = false
                gd.guiBaoCao.isEnabled = true
                thongBao(R.string.tai_xe_loi_gui_bao_cao)
                return
            }
            val taiXeId = PhienTaiXe.layTaiXeId(requireContext())
            viewLifecycleOwner.lifecycleScope.launch {
                val thanhCong = runCatching {
                    KhoDuLieuDriverSupabase.guiBaoCaoSuCo(taiXeId, sb, buocLucMo, phamViDaChon, lyDoDaChon, ghiChu)
                }.getOrDefault(false)
                ketThucGui(thanhCong)
            }
        } else {
            val thanhCong = kho.guiBaoCaoSuCo(maChuyen, buocLucMo, phamViDaChon, lyDoDaChon, ghiChu)
            ketThucGui(thanhCong)
        }
    }

    private fun ketThucGui(thanhCong: Boolean) {
        val gd = giaoDien ?: return
        dangGui = false
        gd.guiBaoCao.isEnabled = true
        if (!thanhCong) {
            thongBao(R.string.tai_xe_loi_gui_bao_cao)
            return
        }
        daGui = true
        (requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager)
            ?.hideSoftInputFromWindow(gd.root.windowToken, 0)
        parentFragmentManager.setFragmentResult(KET_QUA, Bundle())
        hienKetQuaNeuCo()
    }

    private fun hienKetQuaNeuCo() {
        val gd = giaoDien ?: return
        gd.noiDung.isVisible = !daGui
        gd.ketQua.isVisible = daGui
        gd.quayLai.isVisible = !daGui
        gd.tieuDe.setText(if (daGui) R.string.tai_xe_su_co_cho_xu_ly else R.string.tai_xe_tieu_de_bao_su_co)
        gd.guiBaoCao.setText(if (daGui) R.string.tai_xe_dong_bao_cao else R.string.tai_xe_gui_bao_cao)
        chinhKichThuoc()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        chinhKichThuoc()
    }

    private fun chinhKichThuoc() {
        val gd = giaoDien ?: return
        val hopThoai = dialog as? BottomSheetDialog ?: return
        val khung = hopThoai.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) ?: return
        val cao = (resources.configuration.screenHeightDp * resources.displayMetrics.density * .88).toInt()
        khung.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        khung.layoutParams = khung.layoutParams.apply {
            height = if (daGui) ViewGroup.LayoutParams.WRAP_CONTENT else cao.coerceAtMost((680 * resources.displayMetrics.density).toInt())
        }
        gd.root.layoutParams?.let { kichThuoc ->
            kichThuoc.height = if (daGui) ViewGroup.LayoutParams.WRAP_CONTENT else ViewGroup.LayoutParams.MATCH_PARENT
            gd.root.layoutParams = kichThuoc
        }
        hopThoai.behavior.skipCollapsed = true
        hopThoai.behavior.state = BottomSheetBehavior.STATE_EXPANDED
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("pham_vi", phamViDaChon)
        outState.putString("ly_do", lyDoDaChon)
        outState.putString("ghi_chu", giaoDien?.ghiChu?.text?.toString().orEmpty())
        outState.putBoolean("da_gui", daGui)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        giaoDien = null
        super.onDestroyView()
    }
    private fun thongBao(id: Int) = Toast.makeText(requireContext(), id, Toast.LENGTH_SHORT).show()

    companion object {
        const val THE = "tai_xe_bao_su_co"
        const val KET_QUA = "tai_xe_da_bao_su_co"
        fun tao(maChuyen: String, buoc: BuocGiaoHang) = HopThoaiBaoSuCo().apply {
            arguments = Bundle().apply {
                putString("ma_chuyen", maChuyen)
                putString("buoc_luc_mo", buoc.name)
            }
        }
    }
}
