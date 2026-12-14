package com.ute.foodgo

import android.app.Activity
import android.app.Application
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Collections
import java.util.WeakHashMap

/**
 * Tu dong ap dung safe-area (tranh thanh trang thai, camera tai tho, thanh dieu huong va ban phim)
 * cho toan bo man hinh Auth, Khach hang, Chu quan, Admin tren Android 15+ (edge-to-edge).
 * Module Tai xe (com.ute.foodgo.driver) da tu xu ly WindowInsets rieng nen giu nguyen.
 */
class FoodGoApp : Application() {
    private val daGanInsets = Collections.newSetFromMap(WeakHashMap<Activity, Boolean>())

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

            override fun onActivityStarted(activity: Activity) {
                apDungSafeAreaNeuCan(activity)
            }

            override fun onActivityResumed(activity: Activity) {
                apDungSafeAreaNeuCan(activity)
            }

            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) {
                daGanInsets.remove(activity)
            }
        })
    }

    private fun apDungSafeAreaNeuCan(activity: Activity) {
        if (activity.javaClass.name.startsWith("com.ute.foodgo.driver.")) return
        if (!daGanInsets.add(activity)) return

        val window = activity.window ?: return
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        val content = activity.findViewById<ViewGroup>(android.R.id.content) ?: return
        val mauNen = chonMauNenThanhTrangThai(content)
        content.setBackgroundColor(mauNen)

        val demThemTrenPx = (6 * activity.resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
            val vienHeThong = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val banPhim = insets.getInsets(WindowInsetsCompat.Type.ime())
            val demDuoi = maxOf(vienHeThong.bottom, banPhim.bottom)
            val demTren = if (vienHeThong.top > 0) vienHeThong.top + demThemTrenPx else 0
            view.setPadding(vienHeThong.left, demTren, vienHeThong.right, demDuoi)
            insets
        }
        ViewCompat.requestApplyInsets(content)
    }

    private fun chonMauNenThanhTrangThai(content: ViewGroup): Int {
        val goc = content.getChildAt(0)
        // Neu thanh header dau tien la mau trang (vd: Dashboard/QuanLyTaiKhoan Admin), dung nen trang lien mach
        if (goc is ViewGroup) {
            val headerBg = (goc.getChildAt(0)?.background as? ColorDrawable)?.color
            if (headerBg == Color.WHITE) return Color.WHITE
        }
        return (goc?.background as? ColorDrawable)?.color ?: Color.WHITE
    }
}
