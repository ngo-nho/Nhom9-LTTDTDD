package com.ute.foodgo.driver

import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.ute.foodgo.R
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Real Activity tests: no network, no fake acceptance, no UIAutomator idle dependency. */
@RunWith(AndroidJUnit4::class)
class TrangChuKiemTraTest {
    private val thietBi = InstrumentationRegistry.getInstrumentation()
    private val nguCanh get() = thietBi.targetContext

    private fun mo(kichBan: String): ActivityScenario<TrangChuActivity> = ActivityScenario.launch(
        Intent(nguCanh, TrangChuActivity::class.java).putExtra("kich_ban", kichBan)
    )
    private fun luu() = nguCanh.getSharedPreferences("tai_xe_trang_chu_mau", 0)
    private fun chup(ten: String) {
        val hinh = thietBi.uiAutomation.takeScreenshot() ?: error("Không chụp được màn hình")
        val tep = File(nguCanh.cacheDir, "kiem_tra_trang_chu/$ten.png")
        tep.parentFile!!.mkdirs()
        tep.outputStream().use { hinh.compress(Bitmap.CompressFormat.PNG, 100, it) }
        hinh.recycle()
    }

    @Test fun batTatBoQuaVaKhongNhanChuyenGia() {
        mo("dang_nghi").use { man ->
            man.onActivity {
                assertEquals("Bạn đang nghỉ", it.findViewById<TextView>(R.id.tieuDeTrangThai).text.toString())
                assertFalse(it.findViewById<SwitchMaterial>(R.id.nhanDon).isChecked)
            }
            chup("dang_nghi")
            man.onActivity { it.findViewById<SwitchMaterial>(R.id.nhanDon).performClick() }
            SystemClock.sleep(1300)
            man.onActivity {
                val danhSach = it.findViewById<LinearLayout>(R.id.danhSach)
                assertEquals(2, danhSach.childCount)
                assertEquals("Hỏa tốc · 1 đơn", danhSach.getChildAt(0).findViewById<TextView>(R.id.loaiChuyen).text.toString())
                assertEquals("Cuốc xe ghép (2 đơn)", danhSach.getChildAt(1).findViewById<TextView>(R.id.loaiChuyen).text.toString())
                assertEquals("Dự kiến nhận 15.000đ", danhSach.getChildAt(0).findViewById<TextView>(R.id.thuNhap).text.toString())
                assertEquals("Dự kiến nhận 12.000đ", danhSach.getChildAt(1).findViewById<TextView>(R.id.thuNhap).text.toString())
                danhSach.getChildAt(0).findViewById<View>(R.id.xemChuyen).performClick()
                assertFalse(luu().getBoolean("co_chuyen", false))
                it.supportFragmentManager.executePendingTransactions()
                val hopThoai = it.supportFragmentManager.findFragmentByTag(HopThoaiNhanChuyen.THE) as HopThoaiNhanChuyen
                assertTrue(hopThoai.dialog?.isShowing == true)
                hopThoai.dismissNow()
                it.findViewById<BottomNavigationView>(R.id.dieuHuong).selectedItemId = R.id.tab_don_giao
                assertEquals(R.id.tab_trang_chu, it.findViewById<BottomNavigationView>(R.id.dieuHuong).selectedItemId)
            }
            SystemClock.sleep(2200) // Let the placeholder Toast disappear before visual QA.
            chup("co_de_nghi")
            man.onActivity {
                it.findViewById<LinearLayout>(R.id.danhSach).getChildAt(0).findViewById<View>(R.id.boQua).performClick()
                assertEquals(1, it.findViewById<LinearLayout>(R.id.danhSach).childCount)
            }
            SystemClock.sleep(2200)
            chup("mot_de_nghi")
            man.onActivity {
                it.findViewById<LinearLayout>(R.id.danhSach).getChildAt(0).findViewById<View>(R.id.boQua).performClick()
                assertEquals(0, it.findViewById<LinearLayout>(R.id.danhSach).childCount)
                assertEquals("Chưa có chuyến phù hợp", it.findViewById<TextView>(R.id.tieuDeTrangThai).text.toString())
            }
        }
    }

    @Test fun dongHoKhongResetKhiTaiLaiXoayVaMoLai() {
        mo("co_don").use { man ->
            SystemClock.sleep(1300)
            val hanDon = luu().getLong("het_han_don", 0)
            val hanGhep = luu().getLong("het_han_ghep", 0)
            var lucDau = ""
            man.onActivity {
                lucDau = it.findViewById<TextView>(R.id.demNguoc).text.toString()
                it.findViewById<SwitchMaterial>(R.id.nhanDon).performClick()
                it.findViewById<SwitchMaterial>(R.id.nhanDon).performClick()
            }
            SystemClock.sleep(2300)
            man.recreate()
            SystemClock.sleep(300)
            man.onActivity {
                assertTrue(it.findViewById<SwitchMaterial>(R.id.nhanDon).isChecked)
                assertNotEquals(lucDau, it.findViewById<TextView>(R.id.demNguoc).text.toString())
            }
            assertEquals(hanDon, luu().getLong("het_han_don", 0))
            assertEquals(hanGhep, luu().getLong("het_han_ghep", 0))
            // Simulate deadlines reaching their end; the Activity's clock removes both offers.
            SystemClock.sleep((hanGhep - System.currentTimeMillis() + 1500).coerceAtLeast(0))
            man.onActivity {
                assertEquals(0, it.findViewById<LinearLayout>(R.id.danhSach).childCount)
                assertEquals(View.VISIBLE, it.findViewById<View>(R.id.trangThaiNoiDung).visibility)
            }
        }
        ActivityScenario.launch<TrangChuActivity>(Intent(nguCanh, TrangChuActivity::class.java)).use { man ->
            SystemClock.sleep(1300)
            man.onActivity { assertEquals(0, it.findViewById<LinearLayout>(R.id.danhSach).childCount) }
        }
    }

    @Test fun trongTaiVaLoiCoTheThuLai() {
        mo("trong").use { man ->
            SystemClock.sleep(1300)
            man.onActivity {
                assertEquals("Chưa có chuyến phù hợp", it.findViewById<TextView>(R.id.tieuDeTrangThai).text.toString())
            }
            chup("trong")
        }
        mo("dang_tai").use { man ->
            man.onActivity {
                assertEquals(View.VISIBLE, it.findViewById<View>(R.id.dangTai).visibility)
                assertEquals(0, it.findViewById<LinearLayout>(R.id.danhSach).childCount)
            }
            chup("dang_tai")
        }
        mo("loi").use { man ->
            SystemClock.sleep(1300)
            man.onActivity {
                assertEquals("Chưa tải được chuyến mới", it.findViewById<TextView>(R.id.tieuDeTrangThai).text.toString())
                assertEquals(View.VISIBLE, it.findViewById<View>(R.id.thuLai).visibility)
            }
            chup("loi")
            man.onActivity { it.findViewById<View>(R.id.thuLai).performClick() }
            SystemClock.sleep(1300)
            man.onActivity {
                assertEquals(View.GONE, it.findViewById<View>(R.id.thuLai).visibility)
                assertEquals(2, it.findViewById<LinearLayout>(R.id.danhSach).childCount)
            }
        }
    }

    @Test fun dangGiaoKhongNhanThemVaTatToggleKhongMatChuyen() {
        mo("dang_giao").use { man ->
            man.onActivity {
                assertEquals(View.VISIBLE, it.findViewById<View>(R.id.chuyenDangThucHien).visibility)
                assertEquals(0, it.findViewById<LinearLayout>(R.id.danhSach).childCount)
                it.findViewById<SwitchMaterial>(R.id.nhanDon).performClick()
                assertFalse(luu().getBoolean("nhan_don", true))
                assertTrue(luu().getBoolean("co_chuyen", false))
                assertEquals(View.VISIBLE, it.findViewById<View>(R.id.chuyenDangThucHien).visibility)
                it.findViewById<View>(R.id.tiepTuc).performClick()
                assertTrue(luu().getBoolean("co_chuyen", false))
            }
            SystemClock.sleep(2200)
            chup("dang_giao")
        }
    }
}
