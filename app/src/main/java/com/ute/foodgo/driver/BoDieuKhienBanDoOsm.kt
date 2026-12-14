package com.ute.foodgo.driver

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.view.MotionEvent
import androidx.core.content.ContextCompat
import com.ute.foodgo.BuildConfig
import com.ute.foodgo.R
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File

/**
 * Dieu khien ban do OpenStreetMap (osmdroid) 0 dong cho man Don giao cua Tai xe.
 */
class BoDieuKhienBanDoOsm(
    private val context: Context,
    private val mapView: MapView,
) {
    private var khoaKhungHinhDaCan = ""
    private var viTriTaiXeHienTai: GeoPoint = GeoPoint(
        QuanLyGpsTaiXe.VI_TRI_MAC_DINH.viDo,
        QuanLyGpsTaiXe.VI_TRI_MAC_DINH.kinhDo,
    )

    @SuppressLint("ClickableViewAccessibility")
    fun khoiTao() {
        val baseDir = File(context.cacheDir, "osmdroid").apply { mkdirs() }
        val tileCache = File(baseDir, "tiles").apply { mkdirs() }
        Configuration.getInstance().apply {
            userAgentValue = BuildConfig.APPLICATION_ID
            osmdroidBasePath = baseDir
            osmdroidTileCache = tileCache
        }
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.setBuiltInZoomControls(false)
        mapView.controller.setZoom(15.2)
        mapView.controller.setCenter(viTriTaiXeHienTai)
        // Giu thao tac keo/phong ban do muot ma ben trong NestedScrollView
        mapView.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                    view.parent?.requestDisallowInterceptTouchEvent(true)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    view.parent?.requestDisallowInterceptTouchEvent(false)
            }
            false
        }
    }

    fun hienThiTuyen(
        viTriTaiXe: ViTriTaiXe,
        chuyen: DeNghiChuyen,
        buoc: BuocGiaoHang,
        diemDangGiao: Int,
        tuyenDuong: List<GeoPoint>,
    ) {
        val diemTaiXe = GeoPoint(viTriTaiXe.viDo, viTriTaiXe.kinhDo)
        viTriTaiXeHienTai = diemTaiXe
        val diemQuan = GeoPoint(chuyen.viDoQuan, chuyen.kinhDoQuan)

        mapView.overlays.clear()

        // 1. Ve duong di thuc te (OSRM)
        if (tuyenDuong.size >= 2) {
            val vienTrang = Polyline(mapView).apply {
                setPoints(tuyenDuong)
                outlinePaint.color = Color.WHITE
                outlinePaint.strokeWidth = 14f
                outlinePaint.strokeCap = Paint.Cap.ROUND
                outlinePaint.strokeJoin = Paint.Join.ROUND
            }
            val netXanh = Polyline(mapView).apply {
                setPoints(tuyenDuong)
                outlinePaint.color = ContextCompat.getColor(context, R.color.tai_xe_xanh)
                outlinePaint.strokeWidth = 9f
                outlinePaint.strokeCap = Paint.Cap.ROUND
                outlinePaint.strokeJoin = Paint.Join.ROUND
            }
            mapView.overlays.add(vienTrang)
            mapView.overlays.add(netXanh)
        }

        // 2. Moc cac Quan an (ho tro ca 1 quan va ghep da quan GrabMore)
        val cacDiemQuan = mutableListOf<GeoPoint>()
        if (chuyen.laGhepDaQuan) {
            chuyen.cacDon.forEachIndexed { idx, don ->
                val diemQ = GeoPoint(don.viDoQuan, don.kinhDoQuan)
                cacDiemQuan += diemQ
                val mauQuan = if (don.daLayHang) ContextCompat.getColor(context, R.color.tai_xe_xanh) else Color.rgb(245, 158, 11)
                val nhanLay = if (don.daLayHang) " ✓ Đã lấy" else ""
                mapView.overlays.add(taoMarker(
                    diem = diemQ,
                    tieuDe = "Quán ${idx + 1}: ${don.tenQuan.ifBlank { chuyen.tenQuan }}$nhanLay",
                    moTa = don.diaChiQuan.ifBlank { chuyen.diaChiQuan },
                    mauNen = mauQuan,
                    iconRes = R.drawable.tai_xe_ic_don,
                    mauIcon = Color.WHITE,
                ))
            }
        } else {
            cacDiemQuan += diemQuan
            mapView.overlays.add(taoMarker(
                diem = diemQuan,
                tieuDe = chuyen.tenQuan,
                moTa = chuyen.diaChiQuan,
                mauNen = Color.rgb(245, 158, 11),
                iconRes = R.drawable.tai_xe_ic_don,
                mauIcon = Color.WHITE,
            ))
        }

        // 3. Moc Khach hang (gop 1 moc neu ghep da quan cung 1 khach)
        val cacDiemKhach = mutableListOf<GeoPoint>()
        val cacDonHienMarkerKhach = if (chuyen.cungMotKhach || chuyen.laGhepDaQuan) {
            listOf(chuyen.cacDon.first())
        } else {
            chuyen.cacDon
        }
        cacDonHienMarkerKhach.forEachIndexed { idx, don ->
            val diemKhach = GeoPoint(don.viDo, don.kinhDo)
            cacDiemKhach += diemKhach
            val laDiemHienTai = buoc == BuocGiaoHang.GIAO_HANG && (cacDonHienMarkerKhach.size == 1 || idx == diemDangGiao)
            mapView.overlays.add(taoMarker(
                diem = diemKhach,
                tieuDe = if (cacDonHienMarkerKhach.size == 1) "Khách: ${don.tenKhach}"
                else context.getString(R.string.tai_xe_diem_va_khach, idx + 1, don.tenKhach),
                moTa = don.diaChi,
                mauNen = if (laDiemHienTai) ContextCompat.getColor(context, R.color.tai_xe_xanh) else Color.rgb(59, 130, 246),
                iconRes = R.drawable.tai_xe_ic_nha,
                mauIcon = Color.WHITE,
            ))
        }

        // 4. Moc Tai xe (GPS hien tai)
        mapView.overlays.add(taoMarker(
            diem = diemTaiXe,
            tieuDe = if (viTriTaiXe.laGpsThat) "Vị trí GPS của bạn" else "Vị trí tài xế",
            moTa = "",
            mauNen = Color.WHITE,
            iconRes = R.drawable.tai_xe_ic_xe,
            mauIcon = ContextCompat.getColor(context, R.color.tai_xe_xanh),
        ))

        val khoaMoi = "${chuyen.ma}_${buoc.name}_${diemDangGiao}_${chuyen.cacDon.count { it.daLayHang }}"
        if (khoaKhungHinhDaCan != khoaMoi) {
            khoaKhungHinhDaCan = khoaMoi
            val cacMocCanKhung = buildList {
                add(diemTaiXe)
                if (buoc == BuocGiaoHang.DEN_QUAN || buoc == BuocGiaoHang.LAY_HANG) {
                    addAll(cacDiemQuan)
                } else {
                    addAll(cacDiemKhach)
                }
            }
            canKhungHinh(cacMocCanKhung)
        }
        mapView.invalidate()
    }

    fun canGiuaTaiXe() {
        mapView.controller.animateTo(viTriTaiXeHienTai, 16.2, 450L)
    }

    private fun canKhungHinh(cacDiem: List<GeoPoint>) {
        if (cacDiem.isEmpty()) return
        if (cacDiem.size == 1) {
            mapView.controller.setZoom(15.5)
            mapView.controller.setCenter(cacDiem.first())
            return
        }
        var minLat = Double.MAX_VALUE
        var maxLat = -Double.MAX_VALUE
        var minLon = Double.MAX_VALUE
        var maxLon = -Double.MAX_VALUE
        cacDiem.forEach {
            if (it.latitude < minLat) minLat = it.latitude
            if (it.latitude > maxLat) maxLat = it.latitude
            if (it.longitude < minLon) minLon = it.longitude
            if (it.longitude > maxLon) maxLon = it.longitude
        }
        val demLat = ((maxLat - minLat) * 0.28).coerceAtLeast(0.0025)
        val demLon = ((maxLon - minLon) * 0.28).coerceAtLeast(0.0025)
        val hop = BoundingBox(maxLat + demLat, maxLon + demLon, minLat - demLat, minLon - demLon)
        mapView.post {
            runCatching { mapView.zoomToBoundingBox(hop, false, 36) }
                .onFailure { mapView.controller.setCenter(cacDiem.first()) }
        }
    }

    private fun taoMarker(
        diem: GeoPoint,
        tieuDe: String,
        moTa: String,
        mauNen: Int,
        iconRes: Int,
        mauIcon: Int,
    ): Marker = Marker(mapView).apply {
        position = diem
        title = tieuDe
        snippet = moTa
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        icon = veBieuTuongTron(mauNen, iconRes, mauIcon)
    }

    private fun veBieuTuongTron(mauNen: Int, iconRes: Int, mauIcon: Int): BitmapDrawable {
        val matDo = context.resources.displayMetrics.density
        val kichThuoc = (38 * matDo).toInt()
        val bitmap = Bitmap.createBitmap(kichThuoc, kichThuoc, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val tam = kichThuoc / 2f
        val but = Paint(Paint.ANTI_ALIAS_FLAG)
        but.color = Color.argb(45, 0, 0, 0)
        canvas.drawCircle(tam, tam + matDo, tam - matDo, but)
        but.color = mauNen
        canvas.drawCircle(tam, tam, tam - 2.5f * matDo, but)
        if (mauNen == Color.WHITE) {
            but.style = Paint.Style.STROKE
            but.strokeWidth = 2f * matDo
            but.color = mauIcon
            canvas.drawCircle(tam, tam, tam - 3f * matDo, but)
        }
        ContextCompat.getDrawable(context, iconRes)?.mutate()?.apply {
            setTint(mauIcon)
            val le = (kichThuoc * 0.25f).toInt()
            setBounds(le, le, kichThuoc - le, kichThuoc - le)
            draw(canvas)
        }
        return BitmapDrawable(context.resources, bitmap)
    }
}
