package com.ute.foodgo

import android.content.Context
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ute.foodgo.common.*
import com.ute.foodgo.data.model.DonHang
import com.ute.foodgo.data.model.ChiTietDonHang
import com.ute.foodgo.data.repository.DonHangRepository as Orders
import com.ute.foodgo.data.repository.ChiTietDonHangRepository as Items
import com.ute.foodgo.data.repository.ThongBaoRepository as Notices
import com.ute.foodgo.chuquan.DonHangRepository as Owner
import com.ute.foodgo.chuquan.DonHang as OwnerOrder
import com.ute.foodgo.driver.*
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.util.UUID

/** Opt-in live tests: creates labelled test orders in the configured Supabase project. */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class LiveActorCasesTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val driver = KhoDuLieuDriverSupabase
    private val position = ViTriTaiXe(16.0609, 108.2188, false)
    private var previousSession: String? = null
    private var previousShop: String? = null
    private var enabled = false

    @Before fun setup() {
        Assume.assumeTrue(InstrumentationRegistry.getArguments().getString("runLiveCases") == "true")
        enabled = true
        previousSession = context.getSharedPreferences("foodgo_phien", 0).getString("tai_khoan", null)
        previousShop = context.getSharedPreferences("FoodGo_Quan", 0).getString("quan_dang_chon", null)
        PhienDangNhap.luu(context, TaiKhoan(id="cq_01", vaiTro="CHU_QUAN"))
    }
    @After fun restore() {
        if (!enabled) return
        context.getSharedPreferences("foodgo_phien", 0).edit().putString("tai_khoan", previousSession).commit()
        context.getSharedPreferences("FoodGo_Quan", 0).edit().putString("quan_dang_chon", previousShop).commit()
    }
    private fun shop(id: String) {
        context.getSharedPreferences("FoodGo_Quan", 0).edit().putString("quan_dang_chon", id).commit()
    }
    private suspend fun fixture(count: Int = 2, prepaid: Boolean = false): List<DonHang> {
        val suffix = UUID.randomUUID().toString().replace("-", "").take(12)
        val group = if(count > 1) "GMTEST$suffix" else null
        val fees = DonGhepHelper.chiaPhiGiaoChoTungDon(DonGhepHelper.tinhPhiGiao(count, false), count)
        return (0 until count).map { i ->
            val order = DonHang(id="TEST${suffix}_$i", khachHangId="kh_01", quanId="quan_0${i+1}",
                tenKhach="Võ Thị Lan", soDienThoaiKhach="0903555777", diaChiGiao="45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng",
                tienMon=if(i==0) 45000 else 80000, phiGiao=fees[i], thuNhapTaiXe=fees[i],
                phuongThucGiao="TIET_KIEM_GHEP", phuongThucThanhToan=if(prepaid) "CHUYEN_KHOAN" else "TIEN_MAT",
                daThanhToan=prepaid, khongLayNhua=true, diemEcoCong=50,
                ghiChu=DonGhepHelper.ganMaNhomVaoGhiChu(group, "Codex live integration test"),
                chiTietMonTomTat=if(i==0) "1x Cơm Tấm Sườn Nướng" else "1x Pizza Hải Sản")
            Orders.insert(order)
            Items.insert(ChiTietDonHang(donHangId=order.id, tenMon=if(i==0) "Cơm Tấm Sườn Nướng" else "Pizza Hải Sản", donGia=order.tienMon))
            Log.i("LIVE_CASE", "fixture ${order.id}")
            order
        }
    }
    private suspend fun ready(order: DonHang) {
        shop(order.quanId)
        assertTrue(Owner.capNhatTrangThai(context, order.id, OwnerOrder.DANG_CHUAN_BI))
        assertTrue(Owner.capNhatTrangThai(context, order.id, OwnerOrder.SAN_SANG))
    }
    private suspend fun proposals(): List<DeNghiChuyen> {
        driver.capNhatTrucTuyen("tx_01", true)
        driver.xoaBoQuaVaHanDeNghi()
        return driver.taiTrangChu("tx_01", position).cacDeNghi
    }
    private suspend fun deliver(orders: List<DonHang>, prepaid: Boolean, expectedIncome: Int = orders.sumOf { it.phiGiao }) {
        assertNull("Existing driver trip must finish before running live tests", driver.taiChuyenHienTai("tx_01"))
        val offer = proposals().single { p -> p.cacDon.map { it.ma }.toSet() == orders.map { it.id }.toSet() }
        assertEquals(expectedIncome, offer.thuNhapDuKien)
        assertEquals(if(prepaid) 0 else orders.sumOf { it.tienMon+it.phiGiao }, offer.cacDon.sumOf { it.canThu })
        val tripId=driver.nhanChuyen("tx_01", offer)
        var trip=driver.taiChuyenTheoMa(tripId)!!
        trip=driver.xacNhanDenQuan(trip)
        trip.deNghi.cacDon.forEach { driver.capNhatDaLayDon(it.ma, true, it) }
        trip=driver.taiChuyenTheoMa(tripId)!!
        assertTrue(trip.deNghi.cacDon.all { it.daLayHang })
        trip=driver.xacNhanBatDauGiao(trip, "tx_01")
        val result=driver.xacNhanGiaoTatCaChoMotKhach("tx_01", trip, !prepaid)
        assertTrue("Trip must complete", result.second)
        orders.forEach { original ->
            val saved=Orders.getById(original.id)!!
            assertEquals("HOAN_THANH", saved.trangThai)
            assertEquals(!prepaid, saved.daThuTienMat)
        }
        val income=driver.taiKhoanThuNhap("tx_01").filter { it.maLuot==tripId }.sumOf { it.thuNhap }
        assertEquals(expectedIncome, income)
        Log.i("LIVE_CASE", "delivered $tripId income=$income prepaid=$prepaid")
    }
    @Test fun tc1_codBatch() = runBlocking {
        val orders=fixture(); orders.forEach { ready(it) }; deliver(orders, false)
    }
    @Test fun tc2_prepaidBatch() = runBlocking {
        val orders=fixture(prepaid=true); orders.forEach { ready(it) }; deliver(orders, true)
    }
    @Test fun tc3_singleDoesNotWaitForPair() = runBlocking {
        val orders=fixture(count=1); ready(orders.single()); deliver(orders, false)
    }
    @Test fun tc4_rejectOneShopReleasesRemainingOrder() = runBlocking {
        val orders=fixture()
        shop(orders[0].quanId); assertTrue(Owner.tuChoiDon(context, orders[0].id, "Codex test: món tạm hết"))
        ready(orders[1])
        val offer=proposals().single { it.cacDon.any { d -> d.ma==orders[1].id } }
        assertFalse(offer.ghep)
        assertEquals(1, offer.cacDon.size)
        assertTrue(Notices.getByTaiKhoanId("kh_01").any { it.maDich==orders[0].id && it.loai=="HUY" })
        assertEquals(15_000, Orders.getById(orders[1].id)?.thuNhapTaiXe)
        assertEquals(9_000, Orders.getById(orders[1].id)?.phiGiao)
        deliver(listOf(orders[1]), false, expectedIncome=15_000)
    }
    @Test fun tc5_customerCannotCancelAcceptedOrder() = runBlocking {
        val orders=fixture()
        orders.forEach { Orders.huyDonHang(it.id, "Codex test: đổi ý", "KHACH_HANG") }
        assertTrue(orders.all { Orders.getById(it.id)?.trangThai=="DA_HUY" })
        val accepted=fixture(count=1).single()
        shop(accepted.quanId); Owner.capNhatTrangThai(context, accepted.id, OwnerOrder.DANG_CHUAN_BI)
        try {
            val rejected=runCatching { Orders.huyDonHang(accepted.id, "Codex test: không được hủy", "KHACH_HANG") }.isFailure
            assertTrue("Customer cancellation must be rejected after shop accepts", rejected)
            assertEquals("DANG_CHUAN_BI", Orders.getById(accepted.id)?.trangThai)
        } finally {
            if (Orders.getById(accepted.id)?.trangThai == "DANG_CHUAN_BI") {
                shop(accepted.quanId); Owner.tuChoiDon(context, accepted.id, "Codex test cleanup")
            }
        }
    }
    @Test fun tc6_notificationsAndGroupReadiness() = runBlocking {
        val orders=fixture()
        ready(orders[0])
        assertFalse(proposals().any { p -> p.cacDon.any { it.ma==orders[0].id } })
        ready(orders[1])
        assertTrue(proposals().any { p -> p.cacDon.map { it.ma }.toSet()==orders.map { it.id }.toSet() })
        val notices=Notices.getByTaiKhoanId("kh_01")
        orders.forEach { order -> assertTrue(notices.any { it.maDich==order.id && it.tieuDe.contains("sẵn sàng") }) }
        deliver(orders, false)
        val ownerNotices=Notices.getByTaiKhoanId("cq_01")
        orders.forEach { order -> assertTrue(ownerNotices.any { it.maDich==order.id && it.loai=="HOAN_THANH" }) }
    }
}
