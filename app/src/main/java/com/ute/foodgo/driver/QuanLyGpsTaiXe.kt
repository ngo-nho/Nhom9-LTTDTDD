package com.ute.foodgo.driver

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class ViTriTaiXe(
    val viDo: Double,
    val kinhDo: Double,
    val laGpsThat: Boolean,
)

/**
 * Quan ly GPS that bang LocationManager (0 dong, khong phu thuoc Google Play Services).
 * Hoat dong tren ca dien thoai that lan Android Emulator (Extended Controls -> Location).
 */
class QuanLyGpsTaiXe(private val context: Context) {
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private var langNghe: LocationListener? = null
    private var viTriCuoi: ViTriTaiXe = VI_TRI_MAC_DINH

    fun coQuyenViTri(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun layViTriHienTai(): ViTriTaiXe {
        val lm = locationManager ?: return viTriCuoi
        if (!coQuyenViTri()) return viTriCuoi
        val cacNguon = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        val totNhat = cacNguon.mapNotNull { nguon ->
            runCatching { lm.getLastKnownLocation(nguon) }.getOrNull()
        }.maxByOrNull { it.time }

        if (totNhat != null && hopLeToaDo(totNhat.latitude, totNhat.longitude)) {
            viTriCuoi = ViTriTaiXe(totNhat.latitude, totNhat.longitude, true)
        }
        return viTriCuoi
    }

    @SuppressLint("MissingPermission")
    fun batDauTheoDoi(khiCoViTri: (ViTriTaiXe) -> Unit) {
        dungTheoDoi()
        val hienTai = layViTriHienTai()
        khiCoViTri(hienTai)
        val lm = locationManager ?: return
        if (!coQuyenViTri()) return

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (hopLeToaDo(location.latitude, location.longitude)) {
                    viTriCuoi = ViTriTaiXe(location.latitude, location.longitude, true)
                    khiCoViTri(viTriCuoi)
                }
            }

            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }
        langNghe = listener

        listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).forEach { nguon ->
            runCatching {
                if (lm.isProviderEnabled(nguon)) {
                    lm.requestLocationUpdates(nguon, 3000L, 5f, listener, Looper.getMainLooper())
                }
            }
        }
    }

    fun dungTheoDoi() {
        val listener = langNghe ?: return
        runCatching { locationManager?.removeUpdates(listener) }
        langNghe = null
    }

    companion object {
        // Trung tam Hai Chau, Da Nang (chi dung khi chua cap quyen GPS hoac emulator chua phat tin hieu)
        val VI_TRI_MAC_DINH = ViTriTaiXe(16.0715, 108.2155, false)

        fun hopLeToaDo(viDo: Double, kinhDo: Double): Boolean =
            viDo in -90.0..90.0 && kinhDo in -180.0..180.0 && (viDo != 0.0 || kinhDo != 0.0)

        fun tinhKhoangCachKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val banKinhTraiDatKm = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            return banKinhTraiDatKm * c
        }

        fun dinhDangKhoangCach(km: Double): String {
            return if (km < 1.0) {
                val met = (km * 1000).toInt().coerceAtLeast(50)
                "$met m"
            } else {
                String.format(Locale.forLanguageTag("vi-VN"), "%.1f km", km)
            }
        }
    }
}
