package com.ute.foodgo.chuquan

import android.content.Context
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.model.MonAn as MonAnDb
import com.ute.foodgo.data.repository.MonAnRepository as MonAnSupabaseRepository
import com.ute.foodgo.data.repository.QuanAnRepository
import java.util.UUID

/** Adapter giữ nguyên model giao diện cũ, toàn bộ dữ liệu được đọc/ghi Supabase. */
object MonAnRepository {

    private suspend fun quanDangChonId(context: Context): String {
        val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(context)
            ?: error("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.")
        check(taiKhoan.vaiTro == "CHU_QUAN") { "Tài khoản không có quyền chủ quán." }
        val quanId = context.getSharedPreferences("FoodGo_Quan", Context.MODE_PRIVATE)
            .getString("quan_dang_chon", null)
            ?: error("Vui lòng chọn quán trước khi quản lý món ăn.")
        val soHuu = QuanAnRepository.getByChuQuanId(taiKhoan.id).any { it.id == quanId }
        check(soHuu) { "Quán đang chọn không thuộc tài khoản hiện tại." }
        return quanId
    }

    suspend fun layDanhSach(context: Context): MutableList<MonAn> {
        val quanId = quanDangChonId(context)
        return MonAnSupabaseRepository.getByQuanId(quanId).map { it.toUi() }.toMutableList()
    }

    suspend fun themMon(context: Context, mon: MonAn): Boolean {
        val quanId = quanDangChonId(context)
        MonAnSupabaseRepository.insert(
            MonAnDb(
                id = UUID.randomUUID().toString(),
                quanId = quanId,
                tenMon = mon.tenMon.trim(),
                gia = mon.gia.toInt(),
                danhMuc = mon.danhMuc,
                moTa = mon.moTa,
                anhUrl = mon.anhUri,
                conMon = mon.conMon
            )
        )
        return true
    }

    suspend fun capNhatMon(context: Context, monMoi: MonAn): Boolean {
        val quanId = quanDangChonId(context)
        val monDb = MonAnSupabaseRepository.getById(monMoi.maMon)
            ?: return false
        check(monDb.quanId == quanId) { "Món ăn không thuộc quán đang chọn." }
        MonAnSupabaseRepository.update(
            monDb.copy(
                tenMon = monMoi.tenMon.trim(),
                gia = monMoi.gia.toInt(),
                danhMuc = monMoi.danhMuc,
                moTa = monMoi.moTa,
                anhUrl = monMoi.anhUri,
                conMon = monMoi.conMon
            )
        )
        return true
    }

    suspend fun xoaMon(context: Context, maMon: String): Boolean {
        val quanId = quanDangChonId(context)
        val mon = MonAnSupabaseRepository.getById(maMon) ?: return false
        check(mon.quanId == quanId) { "Món ăn không thuộc quán đang chọn." }
        MonAnSupabaseRepository.delete(maMon)
        return true
    }

    suspend fun capNhatTrangThai(context: Context, maMon: String, conMon: Boolean): Boolean {
        val quanId = quanDangChonId(context)
        val mon = MonAnSupabaseRepository.getById(maMon) ?: return false
        check(mon.quanId == quanId) { "Món ăn không thuộc quán đang chọn." }
        MonAnSupabaseRepository.update(mon.copy(conMon = conMon))
        return true
    }

    private fun MonAnDb.toUi() = MonAn(
        maMon = id,
        tenMon = tenMon,
        gia = gia.toLong(),
        danhMuc = danhMuc,
        moTa = moTa,
        anhUri = anhUrl,
        conMon = conMon
    )
}
