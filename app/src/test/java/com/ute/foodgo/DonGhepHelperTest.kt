package com.ute.foodgo

import com.ute.foodgo.common.DonGhepHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DonGhepHelperTest {

    @Test
    fun ganVaTachMaNhomGhepChinhXac() {
        val ghiChu = DonGhepHelper.ganMaNhomVaoGhiChu("GM123456", "Ít cay, không hành")
        assertEquals("[GHEP:GM123456] Ít cay, không hành", ghiChu)
        assertTrue(DonGhepHelper.laDonGhepDaQuan(ghiChu))
        assertEquals("GM123456", DonGhepHelper.tachMaNhomTuGhiChu(ghiChu))
        assertEquals("Ít cay, không hành", DonGhepHelper.loaiBoTheNhom(ghiChu))
    }

    @Test
    fun donLeKhongCoTheGhep() {
        assertFalse(DonGhepHelper.laDonGhepDaQuan("Giao giờ trưa"))
        assertNull(DonGhepHelper.tachMaNhomTuGhiChu("Giao giờ trưa"))
        assertEquals("Giao giờ trưa", DonGhepHelper.loaiBoTheNhom("Giao giờ trưa"))
    }

    @Test
    fun tinhPhiGiaoVaChiaPhiChoTungDonKhongLech() {
        assertEquals(15_000, DonGhepHelper.tinhPhiGiao(1, hoaToc = false))
        assertEquals(20_000, DonGhepHelper.tinhPhiGiao(1, hoaToc = true))
        assertEquals(18_000, DonGhepHelper.tinhPhiGiao(2, hoaToc = false))
        assertEquals(23_000, DonGhepHelper.tinhPhiGiao(2, hoaToc = true))
        assertEquals(12_000, DonGhepHelper.tinhTietKiemKhiGhep(2))

        val chia2 = DonGhepHelper.chiaPhiGiaoChoTungDon(18_000, 2)
        assertEquals(listOf(9_000, 9_000), chia2)
        assertEquals(18_000, chia2.sum())

        val chia3 = DonGhepHelper.chiaPhiGiaoChoTungDon(21_000, 3)
        assertEquals(21_000, chia3.sum())
    }
}
