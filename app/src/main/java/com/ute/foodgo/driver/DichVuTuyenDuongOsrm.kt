package com.ute.foodgo.driver

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.osmdroid.util.GeoPoint
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

data class KetQuaTuyenDuong(
    val cacDiem: List<GeoPoint>,
    val khoangCachKm: Double,
    val thoiGianPhut: Int,
    val tuOsrm: Boolean,
)

/**
 * Dich vu tim duong di thuc te mien phi 0 dong bang OSRM public API (OpenStreetMap).
 * Neu mat mang hoac timeout se tu dong fallback sang duong thang + tinh Haversine.
 */
object DichVuTuyenDuongOsrm {
    private val boNhoDem = ConcurrentHashMap<String, KetQuaTuyenDuong>()

    suspend fun layTuyenDuong(cacDiemMoc: List<GeoPoint>): KetQuaTuyenDuong = withContext(Dispatchers.IO) {
        if (cacDiemMoc.size < 2) {
            return@withContext KetQuaTuyenDuong(cacDiemMoc, 0.0, 1, false)
        }
        val khoa = cacDiemMoc.joinToString("|") {
            String.format(Locale.ROOT, "%.4f,%.4f", it.latitude, it.longitude)
        }
        boNhoDem[khoa]?.let { return@withContext it }

        val ketQua = runCatching {
            val toaDoChuoi = cacDiemMoc.joinToString(";") {
                String.format(Locale.ROOT, "%.6f,%.6f", it.longitude, it.latitude)
            }
            val url = URL("https://router.project-osrm.org/route/v1/driving/$toaDoChuoi?overview=full&geometries=geojson")
            val ketNoi = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4500
                readTimeout = 4500
                requestMethod = "GET"
                setRequestProperty("User-Agent", "FoodGoDriver/1.0")
            }
            try {
                if (ketNoi.responseCode != HttpURLConnection.HTTP_OK) error("OSRM HTTP ${ketNoi.responseCode}")
                val noiDung = ketNoi.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(noiDung)
                val routes = json.optJSONArray("routes") ?: error("Khong co tuyen duong")
                if (routes.length() == 0) error("Danh sach tuyen rong")
                val route = routes.getJSONObject(0)
                val khoangCachKm = route.optDouble("distance", 0.0) / 1000.0
                val thoiGianPhut = (route.optDouble("duration", 60.0) / 60.0).roundToInt().coerceAtLeast(1)
                val coords = route.getJSONObject("geometry").getJSONArray("coordinates")
                val diemDuong = buildList(coords.length()) {
                    for (i in 0 until coords.length()) {
                        val pt = coords.getJSONArray(i)
                        add(GeoPoint(pt.getDouble(1), pt.getDouble(0)))
                    }
                }
                KetQuaTuyenDuong(
                    cacDiem = if (diemDuong.size >= 2) diemDuong else cacDiemMoc,
                    khoangCachKm = khoangCachKm,
                    thoiGianPhut = thoiGianPhut,
                    tuOsrm = true,
                )
            } finally {
                ketNoi.disconnect()
            }
        }.getOrElse {
            var tongKm = 0.0
            for (i in 0 until cacDiemMoc.lastIndex) {
                tongKm += QuanLyGpsTaiXe.tinhKhoangCachKm(
                    cacDiemMoc[i].latitude, cacDiemMoc[i].longitude,
                    cacDiemMoc[i + 1].latitude, cacDiemMoc[i + 1].longitude,
                )
            }
            KetQuaTuyenDuong(
                cacDiem = cacDiemMoc,
                khoangCachKm = tongKm,
                thoiGianPhut = (tongKm * 3.0).roundToInt().coerceAtLeast(2),
                tuOsrm = false,
            )
        }

        if (boNhoDem.size > 40) boNhoDem.clear()
        boNhoDem[khoa] = ketQua
        ketQua
    }
}
