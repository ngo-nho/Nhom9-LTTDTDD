package com.ute.foodgo.driver

import com.ute.foodgo.common.DonGhepHelper
import com.ute.foodgo.common.SupabaseClientProvider
import com.ute.foodgo.common.ThongBaoRealtimeHelper
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

@Serializable
private data class TaiKhoanRow(
    val id: String,
    @SerialName("ho_ten") val hoTen: String = "Tài xế",
    @SerialName("so_dien_thoai") val soDienThoai: String = "",
    val email: String? = null,
    @SerialName("mat_khau") val matKhau: String = "",
    @SerialName("dang_truc_tuyen") val dangTrucTuyen: Boolean = false,
    @SerialName("danh_gia") val danhGia: Double = 4.9,
    @SerialName("da_xac_minh") val daXacMinh: Boolean = true,
    @SerialName("loai_phuong_tien") val loaiPhuongTien: String = "Xe máy",
    @SerialName("hang_xe") val hangXe: String = "Honda",
    @SerialName("dong_xe") val dongXe: String = "Wave Alpha",
    @SerialName("bien_so") val bienSo: String = "",
)

@Serializable
private data class QuanAnRow(
    val id: String,
    @SerialName("chu_quan_id") val chuQuanId: String? = null,
    @SerialName("ten_quan") val tenQuan: String = "",
    @SerialName("dia_chi") val diaChi: String = "",
    @SerialName("so_dien_thoai") val soDienThoai: String = "",
    @SerialName("vi_do") val viDo: Double = 16.0718,
    @SerialName("kinh_do") val kinhDo: Double = 108.2215,
)

@Serializable
private data class InsertChuyenGiaoFallback(
    val id: String,
    @SerialName("ma_hien_thi") val maHienThi: String,
    @SerialName("tai_xe_id") val taiXeId: String,
    @SerialName("quan_id") val quanId: String,
    @SerialName("la_chuyen_ghep") val laChuyenGhep: Boolean,
    @SerialName("duoc_admin_dieu_phoi") val duocAdminDieuPhoi: Boolean,
    @SerialName("buoc_giao") val buocGiao: String,
    @SerialName("tong_thu_nhap_tai_xe") val tongThuNhapTaiXe: Int,
    @SerialName("nhan_luc") val nhanLuc: String,
)

@Serializable
private data class ChuyenGiaoRow(
    val id: String,
    @SerialName("ma_hien_thi") val maHienThi: String = "",
    @SerialName("tai_xe_id") val taiXeId: String? = null,
    @SerialName("quan_id") val quanId: String = "",
    @SerialName("la_chuyen_ghep") val laChuyenGhep: Boolean = false,
    @SerialName("duoc_admin_dieu_phoi") val duocAdminDieuPhoi: Boolean = false,
    @SerialName("buoc_giao") val buocGiao: String = "DEN_QUAN",
    @SerialName("tong_thu_nhap_tai_xe") val tongThuNhapTaiXe: Int = 0,
    @SerialName("tong_tien_thu_ho") val tongTienThuHo: Int = 0,
    @SerialName("nhan_luc") val nhanLuc: String? = null,
    @SerialName("hoan_thanh_luc") val hoanThanhLuc: String? = null,
    @SerialName("tao_luc") val taoLuc: String? = null,
)

@Serializable
private data class DonHangRow(
    val id: String,
    @SerialName("khach_hang_id") val khachHangId: String? = null,
    @SerialName("quan_id") val quanId: String = "",
    @SerialName("tai_xe_id") val taiXeId: String? = null,
    @SerialName("chuyen_giao_id") val chuyenGiaoId: String? = null,
    @SerialName("thu_tu_giao") val thuTuGiao: Int = 1,
    @SerialName("ten_khach") val tenKhach: String = "",
    @SerialName("so_dien_thoai_khach") val soDienThoaiKhach: String = "",
    @SerialName("dia_chi_giao") val diaChiGiao: String = "",
    @SerialName("vi_do_giao") val viDoGiao: Double = 16.0609,
    @SerialName("kinh_do_giao") val kinhDoGiao: Double = 108.2188,
    @SerialName("tien_mon") val tienMon: Int = 0,
    @SerialName("phi_giao") val phiGiao: Int = 15000,
    @SerialName("giam_gia") val giamGia: Int = 0,
    @SerialName("thu_nhap_tai_xe") val thuNhapTaiXe: Int = 15000,
    @SerialName("phuong_thuc_giao") val phuongThucGiao: String = "HOA_TOC",
    @SerialName("da_thanh_toan") val daThanhToan: Boolean = false,
    @SerialName("da_thu_tien_mat") val daThuTienMat: Boolean = false,
    @SerialName("khong_lay_nhua") val khongLayNhua: Boolean = false,
    @SerialName("ghi_chu") val ghiChu: String = "",
    @SerialName("chi_tiet_mon_tom_tat") val chiTietMonTomTat: String = "",
    @SerialName("trang_thai") val trangThai: String = "CHO_XAC_NHAN",
    @SerialName("da_lay_hang") val daLayHang: Boolean = false,
    @SerialName("giao_luc") val giaoLuc: String? = null,
    @SerialName("tao_luc") val taoLuc: String? = null,
)

@Serializable
private data class BaoCaoSuCoRow(
    val id: Long = 0,
    @SerialName("chuyen_giao_id") val chuyenGiaoId: String? = null,
    @SerialName("tai_xe_id") val taiXeId: String = "",
    @SerialName("pham_vi") val phamVi: String = "",
    @SerialName("ly_do") val lyDo: String = "",
    @SerialName("ghi_chu") val ghiChu: String = "",
    @SerialName("trang_thai") val trangThai: String = "CHO_XU_LY",
    @SerialName("tao_luc") val taoLuc: String? = null,
)

@Serializable
private data class InsertBaoCaoSuCo(
    @SerialName("chuyen_giao_id") val chuyenGiaoId: String,
    @SerialName("tai_xe_id") val taiXeId: String,
    @SerialName("pham_vi") val phamVi: String,
    @SerialName("cac_don_anh_huong") val cacDonAnhHuong: List<String>,
    @SerialName("buoc_giao") val buocGiao: String,
    @SerialName("ly_do") val lyDo: String,
    @SerialName("ghi_chu") val ghiChu: String,
    @SerialName("trang_thai") val trangThai: String = "CHO_XU_LY",
)

@Serializable
private data class ThongBaoRow(
    val id: String,
    @SerialName("tai_khoan_id") val taiKhoanId: String = "",
    val loai: String = "HE_THONG",
    @SerialName("noi_dung") val noiDung: String = "",
    @SerialName("ma_dich") val maDich: String = "",
    @SerialName("da_doc") val daDoc: Boolean = false,
    @SerialName("tao_luc") val taoLuc: String? = null,
)

data class DuLieuTrangChuSupabase(
    val hoSo: HoSoTaiXe,
    val chuyenHienTai: ChuyenDangChay?,
    val cacDeNghi: List<DeNghiChuyen>,
    val chuyenHomNay: Int,
    val thuNhapHomNay: Int,
)

data class ChiTietLichSuSupabase(
    val chuyen: ChuyenLichSu,
    val cacDon: List<DonTrongDeNghi>,
    val cacKhoanThuNhap: List<MucThuNhap>,
    val buocGiao: BuocGiaoHang,
    val nhanChuyenLuc: Long,
    val laChuyenDangChay: Boolean,
)

data class ThongBaoSupabaseItem(
    val thongBao: ThongBaoTaiXe,
    val daDoc: Boolean,
)

enum class KetQuaDoiMatKhau {
    THANH_CONG,
    SAI_MAT_KHAU_CU,
    LOI_HE_THONG,
}

data class ThongTinLienHeQuanTri(
    val soDienThoai: String,
    val email: String,
)

data class BaoCaoSuCoHienThi(
    val phamVi: String,
    val lyDo: String,
    val ghiChu: String,
    val trangThai: String,
    val taoLuc: Long,
)

/**
 * Kho du lieu Supabase chinh thuc cho Actor Tai xe.
 * Tat ca thao tac doc/ghi dong bo truc tiep voi DB chung cua nhom 4 actor.
 */
object KhoDuLieuDriverSupabase {
    private val muiGio = ZoneId.of("Asia/Ho_Chi_Minh")
    private val postgrest get() = SupabaseClientProvider.client.postgrest

    // Cache nhe trong phien de popup/man con doc nhanh va giu thoi han dem nguoc on dinh
    private val deNghiGanNhat = ConcurrentHashMap<String, DeNghiChuyen>()
    private val hanDeNghi = ConcurrentHashMap<String, Long>()
    private val deNghiDaBoQua = ConcurrentHashMap.newKeySet<String>()
    @Volatile var hoSoCache: HoSoTaiXe? = null
        private set
    @Volatile var chuyenHienTaiCache: ChuyenDangChay? = null
        private set
    @Volatile var chuyenVuaHoanThanhCache: ChuyenDangChay? = null
        private set
    @Volatile private var lanCapNhatGpsCuoi = 0L

    fun layDeNghiTrongCache(ma: String): DeNghiChuyen? = deNghiGanNhat[ma]

    fun boQuaDeNghi(ma: String) {
        deNghiDaBoQua.add(ma)
        deNghiGanNhat.remove(ma)
    }

    fun xoaBoQuaVaHanDeNghi() {
        deNghiDaBoQua.clear()
        hanDeNghi.clear()
    }

    suspend fun taiHoSo(taiXeId: String): HoSoTaiXe = withContext(Dispatchers.IO) {
        val row = postgrest["tai_khoan"].select {
            filter { eq("id", taiXeId) }
        }.decodeSingleOrNull<TaiKhoanRow>() ?: TaiKhoanRow(id = taiXeId)

        val soChuyenHoanThanh = postgrest["chuyen_giao"].select {
            filter {
                eq("tai_xe_id", taiXeId)
                eq("buoc_giao", "HOAN_THANH")
            }
        }.decodeList<ChuyenGiaoRow>().size

        HoSoTaiXe(
            id = row.id,
            hoTen = row.hoTen,
            soDienThoai = row.soDienThoai,
            email = row.email.orEmpty(),
            danhGia = row.danhGia,
            daXacMinh = row.daXacMinh,
            dangTrucTuyen = row.dangTrucTuyen,
            loaiPhuongTien = row.loaiPhuongTien,
            hangXe = row.hangXe,
            dongXe = row.dongXe,
            bienSo = row.bienSo,
            tongChuyenHoanThanh = soChuyenHoanThanh,
        ).also { hoSoCache = it }
    }

    suspend fun capNhatTrucTuyen(taiXeId: String, trucTuyen: Boolean) = withContext(Dispatchers.IO) {
        val trangThaiMoi = if (chuyenHienTaiCache != null) {
            if (chuyenHienTaiCache?.buocGiao == BuocGiaoHang.GIAO_HANG) "DANG_GIAO" else "DANG_LAY_HANG"
        } else if (trucTuyen) "ONLINE" else "OFFLINE"
        postgrest["tai_khoan"].update({
            set("dang_truc_tuyen", trucTuyen)
            set("trang_thai_hoat_dong", trangThaiMoi)
        }) {
            filter { eq("id", taiXeId) }
        }
        hoSoCache = hoSoCache?.copy(dangTrucTuyen = trucTuyen)
        if (trucTuyen) xoaBoQuaVaHanDeNghi()
    }

    suspend fun capNhatViTriGps(taiXeId: String, viDo: Double, kinhDo: Double, epBuoc: Boolean = false) {
        val bayGio = System.currentTimeMillis()
        if (!epBuoc && bayGio - lanCapNhatGpsCuoi < 10_000L) return
        lanCapNhatGpsCuoi = bayGio
        runCatching {
            withContext(Dispatchers.IO) {
                postgrest["tai_khoan"].update({
                    set("vi_do", viDo)
                    set("kinh_do", kinhDo)
                    set("cap_nhat_vi_tri_luc", Instant.now().toString())
                }) {
                    filter { eq("id", taiXeId) }
                }
            }
        }
    }

    suspend fun taiTrangChu(taiXeId: String, viTriTaiXe: ViTriTaiXe): DuLieuTrangChuSupabase = withContext(Dispatchers.IO) {
        val hoSo = taiHoSo(taiXeId)
        val chuyenHienTai = taiChuyenHienTai(taiXeId)

        val cacKhoan = taiKhoanThuNhap(taiXeId)
        val homNay = LocalDate.now(muiGio)
        val thuNhapHomNay = cacKhoan.filter { laNgay(it.giaoLuc, homNay) }.sumOf { it.thuNhap }
        val chuyenHomNay = cacKhoan.filter { laNgay(it.hoanThanhLuc, homNay) }.distinctBy { it.maLuot }.size

        val cacDeNghi = if (hoSo.dangTrucTuyen && chuyenHienTai == null) {
            taiCacDeNghiChoNhan(taiXeId, viTriTaiXe)
        } else {
            emptyList()
        }

        DuLieuTrangChuSupabase(
            hoSo = hoSo,
            chuyenHienTai = chuyenHienTai,
            cacDeNghi = cacDeNghi,
            chuyenHomNay = chuyenHomNay,
            thuNhapHomNay = thuNhapHomNay,
        )
    }

    private suspend fun taiCacDeNghiChoNhan(taiXeId: String, viTriTaiXe: ViTriTaiXe): List<DeNghiChuyen> {
        val donCho = postgrest["don_hang"].select {
            filter {
                eq("trang_thai", "CHO_TAI_XE")
            }
            order("tao_luc", Order.ASCENDING)
        }.decodeList<DonHangRow>().filter {
            it.chuyenGiaoId == null && (it.taiXeId == null || it.taiXeId == taiXeId)
        }
        if (donCho.isEmpty()) return emptyList()

        val quanTheoId = taiQuanTheoIds(donCho.map { it.quanId }.distinct())
        val bayGio = System.currentTimeMillis()
        val ketQua = mutableListOf<DeNghiChuyen>()

        // Nghiep vu GrabMore (Chuyen ghep da quan):
        // - Don le (khong co [GHEP:GM...]): hien ngay cho tai xe nhan, khong bat khach doi nguoi la.
        // - Don ghep da quan (co cung [GHEP:GM...]): chi hien thanh 1 chuyen ghep khi tat ca quan chua huy
        //   trong nhom da chuyen sang CHO_TAI_XE de 1 tai xe lay tron bo cac quan roi giao 1 khach.
        val donLe = mutableListOf<DonHangRow>()
        val donTheoNhom = linkedMapOf<String, MutableList<DonHangRow>>()
        donCho.forEach { don ->
            val maNhom = DonGhepHelper.tachMaNhomTuGhiChu(don.ghiChu)
            if (maNhom == null) {
                donLe += don
            } else {
                donTheoNhom.getOrPut(maNhom) { mutableListOf() }.add(don)
            }
        }

        donLe.sortedByDescending { it.taiXeId == taiXeId }.forEach { don ->
            val ma = "don_${don.id}"
            if (ma !in deNghiDaBoQua) {
                val han = hanDeNghi.getOrPut(ma) { bayGio + 120_000L }
                if (han > bayGio) {
                    ketQua += taoDeNghiTuRows(ma, false, han, listOf(don), quanTheoId, taiXeId, viTriTaiXe, null)
                }
            }
        }

        if (donTheoNhom.isNotEmpty()) {
            val donDangHoatDongKhac = postgrest["don_hang"].select {
                filter {
                    isIn("trang_thai", listOf("CHO_XAC_NHAN", "DANG_CHUAN_BI", "CHO_TAI_XE"))
                }
            }.decodeList<DonHangRow>()

            donTheoNhom.forEach { (maNhom, cacDonSanSang) ->
                val tatCaTrongNhom = donDangHoatDongKhac.filter {
                    DonGhepHelper.tachMaNhomTuGhiChu(it.ghiChu) == maNhom
                }
                val conQuanChuaXong = tatCaTrongNhom.any { it.trangThai != "CHO_TAI_XE" }
                if (conQuanChuaXong) return@forEach

                val nhomSapXep = cacDonSanSang.sortedBy { it.thuTuGiao }
                val laGhep = nhomSapXep.size > 1
                val ma = if (laGhep) "ghep_$maNhom" else "don_${nhomSapXep.first().id}"
                if (ma !in deNghiDaBoQua) {
                    val han = hanDeNghi.getOrPut(ma) { bayGio + 150_000L }
                    if (han > bayGio) {
                        ketQua += taoDeNghiTuRows(ma, laGhep, han, nhomSapXep, quanTheoId, taiXeId, viTriTaiXe, maNhom)
                    }
                }
            }
        }

        val daSapXep = ketQua.sortedWith(
            compareByDescending<DeNghiChuyen> { it.duocAdminDieuPhoi }
                .thenByDescending { it.laGhepDaQuan }
        )
        deNghiGanNhat.clear()
        daSapXep.forEach { deNghiGanNhat[it.ma] = it }
        return daSapXep
    }

    private fun taoDeNghiTuRows(
        ma: String,
        ghep: Boolean,
        han: Long,
        rows: List<DonHangRow>,
        quanTheoId: Map<String, QuanAnRow>,
        taiXeId: String,
        viTriTaiXe: ViTriTaiXe,
        maNhomGhep: String?,
    ): DeNghiChuyen {
        val cacDon = rows.map { row ->
            val quan = quanTheoId[row.quanId] ?: QuanAnRow(id = row.quanId, tenQuan = "Quán FoodGo")
            val thuNhap = row.thuNhapTaiXe.takeIf { it > 0 } ?: if (ghep) 9000 else 15000
            row.toModel(quan = quan, thuNhapOverride = thuNhap)
        }
        val quanDau = quanTheoId[rows.first().quanId] ?: QuanAnRow(id = rows.first().quanId, tenQuan = "Quán FoodGo")
        val cacQuanRieng = cacDon.map { it.quanId }.distinct().mapNotNull { quanTheoId[it] }
        val duocDieuPhoi = rows.any { it.taiXeId == taiXeId }

        // Quang duong lay hang: Tai xe -> Quan 1 -> Quan 2 ...
        var kcLay = 0.0
        var latHienTai = viTriTaiXe.viDo
        var lonHienTai = viTriTaiXe.kinhDo
        val cacQuanDuyet = cacQuanRieng.ifEmpty { listOf(quanDau) }
        cacQuanDuyet.forEach { q ->
            kcLay += QuanLyGpsTaiXe.tinhKhoangCachKm(latHienTai, lonHienTai, q.viDo, q.kinhDo)
            latHienTai = q.viDo
            lonHienTai = q.kinhDo
        }

        // Quang duong giao: Quan cuoi -> Khach (1 khach neu ghep da quan)
        var kcGiao = 0.0
        val donDau = cacDon.first()
        if (cacDon.map { it.tenKhach.trim() to it.diaChi.trim() }.distinct().size == 1) {
            kcGiao = QuanLyGpsTaiXe.tinhKhoangCachKm(latHienTai, lonHienTai, donDau.viDo, donDau.kinhDo)
        } else {
            cacDon.forEach { don ->
                kcGiao += QuanLyGpsTaiXe.tinhKhoangCachKm(latHienTai, lonHienTai, don.viDo, don.kinhDo)
                latHienTai = don.viDo
                lonHienTai = don.kinhDo
            }
        }

        val maHienThi = if (ghep) {
            maNhomGhep?.takeIf { it.isNotBlank() } ?: "GHEP${rows.first().id.takeLast(4)}"
        } else rows.first().id

        val tenQuanHienThi = cacQuanDuyet.joinToString(" + ") { it.tenQuan.ifBlank { "Quán FoodGo" } }
        val diaChiQuanHienThi = cacQuanDuyet.joinToString(" → ") { it.diaChi }

        return DeNghiChuyen(
            ma = ma,
            ghep = ghep,
            hetHanLuc = han,
            maHienThi = maHienThi,
            tenQuan = tenQuanHienThi,
            diaChiQuan = diaChiQuanHienThi,
            soDienThoaiQuan = quanDau.soDienThoai.ifBlank { "0236000000" },
            viDoQuan = quanDau.viDo,
            kinhDoQuan = quanDau.kinhDo,
            thuNhapDuKien = cacDon.sumOf { it.thuNhapTaiXe },
            cacDon = cacDon,
            duocAdminDieuPhoi = duocDieuPhoi,
            khoangCachDenQuanKm = kcLay,
            khoangCachGiaoKm = kcGiao,
        )
    }

    suspend fun nhanChuyen(taiXeId: String, deNghi: DeNghiChuyen): String = withContext(Dispatchers.IO) {
        val params = buildJsonObject {
            put("p_tai_xe_id", taiXeId)
            putJsonArray("p_don_ids") {
                deNghi.cacDon.forEach { add(it.ma) }
            }
        }
        val chuyenId = runCatching {
            postgrest.rpc(
                function = "tai_xe_nhan_chuyen",
                parameters = params,
            ).decodeAs<String>()
        }.getOrElse { err ->
            // Fallback an toan cho don ghep da quan neu DB live chua chay ban SQL RPC moi nhat
            if (deNghi.laGhepDaQuan || (err.message?.contains("DON_GHEP_PHAI_CUNG_QUAN", ignoreCase = true) == true)) {
                nhanChuyenDaQuanFallback(taiXeId, deNghi)
            } else {
                throw err
            }
        }

        deNghiGanNhat.remove(deNghi.ma)
        hanDeNghi.remove(deNghi.ma)
        val chuyenMoi = taiChuyenHienTai(taiXeId)

        // Gui thong bao realtime cho Khach hang & tat ca Chu quan trong chuyen
        val tenTaiXe = hoSoCache?.hoTen?.takeIf { it.isNotBlank() } ?: "Tài xế FoodGo"
        val khachIds = deNghi.cacDon.mapNotNull { it.khachHangId }.distinct()
        khachIds.forEach { khId ->
            ThongBaoRealtimeHelper.gui(
                taiKhoanId = khId,
                loai = "DANG_GIAO",
                tieuDe = if (deNghi.laGhepDaQuan) "Tài xế đã nhận đơn ghép ${deNghi.cacDon.size} quán" else "Tài xế đã nhận đơn #${deNghi.maHienThi}",
                noiDung = if (deNghi.laGhepDaQuan) {
                    "$tenTaiXe đang đi lấy món lần lượt tại ${deNghi.tenCacQuanTomTat} cho bạn."
                } else {
                    "$tenTaiXe đang đến ${deNghi.tenQuan} lấy món cho bạn."
                },
                maDich = deNghi.cacDon.first().ma,
            )
        }
        deNghi.cacDon.forEach { don ->
            ThongBaoRealtimeHelper.gui(
                taiKhoanId = don.chuQuanId,
                loai = "DANG_GIAO",
                tieuDe = "Tài xế đang đến lấy đơn #${don.ma}",
                noiDung = "$tenTaiXe đã nhận đơn #${don.ma} tại ${don.tenQuan.ifBlank { deNghi.tenQuan }} và đang tới quán.",
                maDich = don.ma,
            )
        }

        chuyenMoi?.maLuot ?: chuyenId
    }

    private suspend fun nhanChuyenDaQuanFallback(taiXeId: String, deNghi: DeNghiChuyen): String {
        val dangCo = postgrest["chuyen_giao"].select {
            filter {
                eq("tai_xe_id", taiXeId)
                isIn("buoc_giao", listOf("DEN_QUAN", "LAY_HANG", "GIAO_HANG"))
            }
            limit(1)
        }.decodeList<ChuyenGiaoRow>().isNotEmpty()
        check(!dangCo) { "TAI_XE_DANG_CO_CHUYEN" }

        val donIds = deNghi.cacDon.map { it.ma }
        val donKhaDung = postgrest["don_hang"].select {
            filter {
                isIn("id", donIds)
                eq("trang_thai", "CHO_TAI_XE")
            }
        }.decodeList<DonHangRow>().filter { it.chuyenGiaoId == null && (it.taiXeId == null || it.taiXeId == taiXeId) }
        check(donKhaDung.size == donIds.size) { "DON_KHONG_CON_KHA_DUNG" }

        val bayGio = Instant.now().toString()
        val chuyenId = "CH_${System.currentTimeMillis()}"
        val quanDauId = deNghi.cacDon.first().quanId.ifBlank { donKhaDung.first().quanId }
        val tongThuNhap = deNghi.cacDon.sumOf { it.thuNhapTaiXe }

        postgrest["chuyen_giao"].insert(
            InsertChuyenGiaoFallback(
                id = chuyenId,
                maHienThi = deNghi.maHienThi,
                taiXeId = taiXeId,
                quanId = quanDauId,
                laChuyenGhep = deNghi.cacDon.size > 1,
                duocAdminDieuPhoi = deNghi.duocAdminDieuPhoi,
                buocGiao = "DEN_QUAN",
                tongThuNhapTaiXe = tongThuNhap,
                nhanLuc = bayGio,
            )
        )

        deNghi.cacDon.forEachIndexed { idx, don ->
            postgrest["don_hang"].update({
                set("tai_xe_id", taiXeId)
                set("chuyen_giao_id", chuyenId)
                set("thu_tu_giao", idx + 1)
                set("thu_nhap_tai_xe", don.thuNhapTaiXe)
                set("trang_thai", "DA_NHAN_CHUYEN")
                set("da_lay_hang", false)
                set("da_thu_tien_mat", false)
                set("cap_nhat_luc", bayGio)
            }) {
                filter { eq("id", don.ma) }
            }
        }

        postgrest["tai_khoan"].update({
            set("trang_thai_hoat_dong", "DANG_LAY_HANG")
            set("dang_truc_tuyen", true)
        }) {
            filter { eq("id", taiXeId) }
        }

        ThongBaoRealtimeHelper.gui(
            taiKhoanId = taiXeId,
            loai = "DANG_GIAO",
            tieuDe = "Đã nhận chuyến ghép #${deNghi.maHienThi}",
            noiDung = "Bạn đã nhận chuyến ghép ${deNghi.tenCacQuanTomTat}. Hãy đến lần lượt các quán lấy món.",
            maDich = chuyenId,
        )
        return chuyenId
    }

    suspend fun taiChuyenHienTai(taiXeId: String): ChuyenDangChay? = withContext(Dispatchers.IO) {
        val row = postgrest["chuyen_giao"].select {
            filter {
                eq("tai_xe_id", taiXeId)
                isIn("buoc_giao", listOf("DEN_QUAN", "LAY_HANG", "GIAO_HANG"))
            }
            order("tao_luc", Order.DESCENDING)
            limit(1)
        }.decodeList<ChuyenGiaoRow>().firstOrNull()

        if (row == null) {
            chuyenHienTaiCache = null
            return@withContext null
        }
        chuyenTheoRow(row).also { chuyenHienTaiCache = it }
    }

    suspend fun taiChuyenTheoMa(chuyenId: String): ChuyenDangChay? = withContext(Dispatchers.IO) {
        val row = postgrest["chuyen_giao"].select {
            filter { eq("id", chuyenId) }
        }.decodeSingleOrNull<ChuyenGiaoRow>() ?: return@withContext null
        chuyenTheoRow(row)
    }

    private suspend fun chuyenTheoRow(row: ChuyenGiaoRow): ChuyenDangChay {
        val cacDonRow = postgrest["don_hang"].select {
            filter { eq("chuyen_giao_id", row.id) }
            order("thu_tu_giao", Order.ASCENDING)
        }.decodeList<DonHangRow>()

        val tatCaQuanIds = (cacDonRow.map { it.quanId } + row.quanId).filter { it.isNotBlank() }.distinct()
        val quanTheoId = taiQuanTheoIds(tatCaQuanIds)
        val quanDau = quanTheoId[row.quanId] ?: quanTheoId.values.firstOrNull()
            ?: QuanAnRow(id = row.quanId, tenQuan = "Quán FoodGo")

        val coBaoCao = postgrest["bao_cao_su_co"].select {
            filter {
                eq("chuyen_giao_id", row.id)
                eq("trang_thai", "CHO_XU_LY")
            }
            limit(1)
        }.decodeList<BaoCaoSuCoRow>().isNotEmpty()

        val buoc = BuocGiaoHang.entries.firstOrNull { it.name == row.buocGiao } ?: BuocGiaoHang.DEN_QUAN
        val cacDon = cacDonRow.map { donRow ->
            val quan = quanTheoId[donRow.quanId] ?: quanDau
            donRow.toModel(quan = quan)
        }
        val cacQuanCuaChuyen = cacDon.map { it.quanId }.distinct().mapNotNull { quanTheoId[it] }
            .ifEmpty { listOf(quanDau) }
        val tenQuanGop = cacQuanCuaChuyen.joinToString(" + ") { it.tenQuan.ifBlank { "Quán FoodGo" } }
        val diaChiQuanGop = cacQuanCuaChuyen.joinToString(" → ") { it.diaChi }

        val deNghi = DeNghiChuyen(
            ma = row.id,
            ghep = row.laChuyenGhep || cacDon.size > 1,
            hetHanLuc = 0L,
            maHienThi = row.maHienThi.ifBlank { cacDon.firstOrNull()?.ma ?: row.id },
            tenQuan = tenQuanGop,
            diaChiQuan = diaChiQuanGop,
            soDienThoaiQuan = quanDau.soDienThoai.ifBlank { "0236000000" },
            viDoQuan = quanDau.viDo,
            kinhDoQuan = quanDau.kinhDo,
            thuNhapDuKien = row.tongThuNhapTaiXe.takeIf { it > 0 } ?: cacDon.sumOf { it.thuNhapTaiXe },
            cacDon = cacDon,
            duocAdminDieuPhoi = row.duocAdminDieuPhoi,
        )
        return ChuyenDangChay(
            maLuot = row.id,
            deNghi = deNghi,
            buocGiao = buoc,
            nhanChuyenLuc = parseIsoMillis(row.nhanLuc ?: row.taoLuc),
            coBaoCaoChoXuLy = coBaoCao,
        )
    }

    suspend fun xacNhanDenQuan(chuyen: ChuyenDangChay): ChuyenDangChay = withContext(Dispatchers.IO) {
        val bayGio = Instant.now().toString()
        postgrest["chuyen_giao"].update({
            set("buoc_giao", BuocGiaoHang.LAY_HANG.name)
            set("den_quan_luc", bayGio)
        }) {
            filter { eq("id", chuyen.maLuot) }
        }
        postgrest["don_hang"].update({
            set("trang_thai", "DANG_LAY_HANG")
            set("cap_nhat_luc", bayGio)
        }) {
            filter { eq("chuyen_giao_id", chuyen.maLuot) }
        }
        taiChuyenTheoMa(chuyen.maLuot)?.also { chuyenHienTaiCache = it } ?: chuyen.copy(buocGiao = BuocGiaoHang.LAY_HANG)
    }

    suspend fun capNhatDaLayDon(donId: String, daLay: Boolean, don: DonTrongDeNghi? = null) = withContext(Dispatchers.IO) {
        postgrest["don_hang"].update({
            set("da_lay_hang", daLay)
            set("cap_nhat_luc", Instant.now().toString())
        }) {
            filter { eq("id", donId) }
        }
        if (daLay && don != null) {
            val tenQuan = don.tenQuan.ifBlank { "Quán FoodGo" }
            ThongBaoRealtimeHelper.gui(
                taiKhoanId = don.khachHangId,
                loai = "DANG_GIAO",
                tieuDe = "Tài xế đã lấy món tại $tenQuan",
                noiDung = "Đơn #${don.ma} tại $tenQuan đã được tài xế nhận đủ món.",
                maDich = don.ma,
            )
            ThongBaoRealtimeHelper.gui(
                taiKhoanId = don.chuQuanId,
                loai = "DANG_GIAO",
                tieuDe = "Tài xế đã lấy đơn #${don.ma}",
                noiDung = "Tài xế đã xác nhận nhận đủ món của đơn #${don.ma} tại $tenQuan.",
                maDich = don.ma,
            )
        }
    }

    suspend fun xacNhanBatDauGiao(chuyen: ChuyenDangChay, taiXeId: String): ChuyenDangChay = withContext(Dispatchers.IO) {
        val bayGio = Instant.now().toString()
        postgrest["chuyen_giao"].update({
            set("buoc_giao", BuocGiaoHang.GIAO_HANG.name)
            set("lay_hang_luc", bayGio)
        }) {
            filter { eq("id", chuyen.maLuot) }
        }
        postgrest["don_hang"].update({
            set("trang_thai", "DANG_GIAO")
            set("da_lay_hang", true)
            set("cap_nhat_luc", bayGio)
        }) {
            filter { eq("chuyen_giao_id", chuyen.maLuot) }
        }
        postgrest["tai_khoan"].update({
            set("trang_thai_hoat_dong", "DANG_GIAO")
        }) {
            filter { eq("id", taiXeId) }
        }
        val tenTaiXe = hoSoCache?.hoTen?.takeIf { it.isNotBlank() } ?: "Tài xế FoodGo"
        chuyen.deNghi.cacDon.mapNotNull { it.khachHangId }.distinct().forEach { khId ->
            ThongBaoRealtimeHelper.gui(
                taiKhoanId = khId,
                loai = "DANG_GIAO",
                tieuDe = "Tài xế đang giao hàng tới bạn!",
                noiDung = if (chuyen.deNghi.laGhepDaQuan) {
                    "$tenTaiXe đã lấy đủ món tại ${chuyen.deNghi.tenCacQuanTomTat} và đang trên đường giao tới bạn."
                } else {
                    "$tenTaiXe đã lấy xong món và đang giao tới bạn."
                },
                maDich = chuyen.deNghi.cacDon.first().ma,
            )
        }
        taiChuyenTheoMa(chuyen.maLuot)?.also { chuyenHienTaiCache = it } ?: chuyen.copy(buocGiao = BuocGiaoHang.GIAO_HANG)
    }

    suspend fun capNhatDaThuTien(donId: String, daThu: Boolean) = withContext(Dispatchers.IO) {
        postgrest["don_hang"].update({
            set("da_thu_tien_mat", daThu)
            set("cap_nhat_luc", Instant.now().toString())
        }) {
            filter { eq("id", donId) }
        }
    }

    /** Tra ve Pair(chuyenMoiNhat, daHoanThanhCaChuyen) */
    suspend fun xacNhanGiaoDon(
        taiXeId: String,
        chuyen: ChuyenDangChay,
        don: DonTrongDeNghi,
        daThuTienMat: Boolean,
    ): Pair<ChuyenDangChay, Boolean> = withContext(Dispatchers.IO) {
        val params = buildJsonObject {
            put("p_tai_xe_id", taiXeId)
            put("p_chuyen_giao_id", chuyen.maLuot)
            put("p_don_hang_id", don.ma)
            put("p_da_thu_tien_mat", if (don.daThanhToan) false else daThuTienMat)
        }
        val xongCaChuyen = postgrest.rpc(
            function = "tai_xe_giao_don",
            parameters = params,
        ).decodeAs<Boolean>()

        ThongBaoRealtimeHelper.gui(
            taiKhoanId = don.chuQuanId,
            loai = "HOAN_THANH",
            tieuDe = "Đơn #${don.ma} đã giao thành công",
            noiDung = "Tài xế đã giao đơn #${don.ma} cho khách ${don.tenKhach}.",
            maDich = don.ma,
        )

        val capNhat = taiChuyenTheoMa(chuyen.maLuot) ?: chuyen
        if (xongCaChuyen) {
            chuyenHienTaiCache = null
            chuyenVuaHoanThanhCache = capNhat
        } else {
            chuyenHienTaiCache = capNhat
        }
        capNhat to xongCaChuyen
    }

    /** Giao 1 lan toan bo cac don trong chuyen ghep da quan (cung 1 khach hang). */
    suspend fun xacNhanGiaoTatCaChoMotKhach(
        taiXeId: String,
        chuyen: ChuyenDangChay,
        daThuTienMat: Boolean,
    ): Pair<ChuyenDangChay, Boolean> = withContext(Dispatchers.IO) {
        val donChuaGiao = chuyen.deNghi.cacDon.filter { !it.daGiao }
        var xongCaChuyen = false
        donChuaGiao.forEach { don ->
            val params = buildJsonObject {
                put("p_tai_xe_id", taiXeId)
                put("p_chuyen_giao_id", chuyen.maLuot)
                put("p_don_hang_id", don.ma)
                put("p_da_thu_tien_mat", if (don.daThanhToan) false else daThuTienMat)
            }
            xongCaChuyen = postgrest.rpc(
                function = "tai_xe_giao_don",
                parameters = params,
            ).decodeAs<Boolean>()

            ThongBaoRealtimeHelper.gui(
                taiKhoanId = don.chuQuanId,
                loai = "HOAN_THANH",
                tieuDe = "Đơn ghép #${don.ma} đã giao thành công",
                noiDung = "Tài xế đã giao đơn #${don.ma} (${don.tenQuan}) cho khách ${don.tenKhach}.",
                maDich = don.ma,
            )
        }

        val capNhat = taiChuyenTheoMa(chuyen.maLuot) ?: chuyen
        if (xongCaChuyen) {
            chuyenHienTaiCache = null
            chuyenVuaHoanThanhCache = capNhat
        } else {
            chuyenHienTaiCache = capNhat
        }
        capNhat to xongCaChuyen
    }

    suspend fun guiBaoCaoSuCo(
        taiXeId: String,
        chuyen: ChuyenDangChay,
        buocLucMo: String,
        phamVi: String,
        lyDo: String,
        ghiChu: String,
    ): Boolean = withContext(Dispatchers.IO) {
        if (chuyen.buocGiao.name != buocLucMo) return@withContext false
        val cacDonChuaGiao = chuyen.deNghi.cacDon.filter { !it.daGiao }
        val biAnhHuong = if (phamVi == "ca_chuyen") cacDonChuaGiao else cacDonChuaGiao.filter { it.ma == phamVi }
        if (biAnhHuong.isEmpty()) return@withContext false

        val trungLap = postgrest["bao_cao_su_co"].select {
            filter {
                eq("chuyen_giao_id", chuyen.maLuot)
                eq("tai_xe_id", taiXeId)
                eq("pham_vi", phamVi)
                eq("ly_do", lyDo)
                eq("ghi_chu", ghiChu)
                eq("trang_thai", "CHO_XU_LY")
            }
            limit(1)
        }.decodeList<BaoCaoSuCoRow>().isNotEmpty()
        if (trungLap) return@withContext false

        postgrest["bao_cao_su_co"].insert(
            InsertBaoCaoSuCo(
                chuyenGiaoId = chuyen.maLuot,
                taiXeId = taiXeId,
                phamVi = phamVi,
                cacDonAnhHuong = biAnhHuong.map { it.ma },
                buocGiao = buocLucMo,
                lyDo = lyDo,
                ghiChu = ghiChu,
            )
        )
        chuyenHienTaiCache = chuyen.copy(coBaoCaoChoXuLy = true)
        true
    }

    suspend fun taiKhoanThuNhap(taiXeId: String): List<MucThuNhap> = withContext(Dispatchers.IO) {
        val cacDon = postgrest["don_hang"].select {
            filter {
                eq("tai_xe_id", taiXeId)
                eq("trang_thai", "HOAN_THANH")
            }
            order("giao_luc", Order.DESCENDING)
        }.decodeList<DonHangRow>()
        if (cacDon.isEmpty()) return@withContext emptyList()

        val chuyenIds = cacDon.mapNotNull { it.chuyenGiaoId }.distinct()
        val chuyenTheoId = if (chuyenIds.isNotEmpty()) {
            postgrest["chuyen_giao"].select {
                filter { isIn("id", chuyenIds) }
            }.decodeList<ChuyenGiaoRow>().associateBy { it.id }
        } else emptyMap()

        val quanTheoId = taiQuanTheoIds(cacDon.map { it.quanId }.distinct())

        cacDon.map { don ->
            val chuyen = don.chuyenGiaoId?.let { chuyenTheoId[it] }
            val quan = quanTheoId[don.quanId]
            val giaoLuc = parseIsoMillis(don.giaoLuc ?: don.taoLuc)
            val hoanThanhLuc = if (chuyen?.buocGiao == "HOAN_THANH") {
                parseIsoMillis(chuyen.hoanThanhLuc).takeIf { it > 0 } ?: giaoLuc
            } else 0L
            MucThuNhap(
                maLuot = don.chuyenGiaoId ?: "don_${don.id}",
                maDon = don.id,
                tenQuan = quan?.tenQuan?.ifBlank { "Quán FoodGo" } ?: "Quán FoodGo",
                soDonTrongChuyen = if (chuyen?.laChuyenGhep == true) 2 else 1,
                giaoLuc = giaoLuc,
                thuNhap = don.thuNhapTaiXe,
                tienThuHo = if (!don.daThanhToan && don.daThuTienMat) (don.tienMon + don.phiGiao - don.giamGia).coerceAtLeast(0) else 0,
                hoanThanhLuc = hoanThanhLuc,
            )
        }
    }

    suspend fun taiLichSuGiaoHang(taiXeId: String): List<ChuyenLichSu> = withContext(Dispatchers.IO) {
        val cacChuyen = postgrest["chuyen_giao"].select {
            filter { eq("tai_xe_id", taiXeId) }
            order("tao_luc", Order.DESCENDING)
        }.decodeList<ChuyenGiaoRow>()
        if (cacChuyen.isEmpty()) return@withContext emptyList()

        val chuyenIds = cacChuyen.map { it.id }
        val cacDon = postgrest["don_hang"].select {
            filter { isIn("chuyen_giao_id", chuyenIds) }
            order("thu_tu_giao", Order.ASCENDING)
        }.decodeList<DonHangRow>().groupBy { it.chuyenGiaoId.orEmpty() }

        val allQuanIds = (cacChuyen.map { it.quanId } + cacDon.values.flatten().map { it.quanId }).distinct()
        val quanTheoId = taiQuanTheoIds(allQuanIds)

        cacChuyen.map { chuyen ->
            val donCuaChuyen = cacDon[chuyen.id].orEmpty()
            val tenCacQuan = donCuaChuyen.mapNotNull { quanTheoId[it.quanId]?.tenQuan }
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(" + ")
                .ifBlank { quanTheoId[chuyen.quanId]?.tenQuan?.ifBlank { "Quán FoodGo" } ?: "Quán FoodGo" }
            val soDonDaGiao = donCuaChuyen.count { it.trangThai == "HOAN_THANH" }
            val trangThai = when (chuyen.buocGiao) {
                "HOAN_THANH" -> TrangThaiLichSu.HOAN_THANH
                "DEN_QUAN", "LAY_HANG", "GIAO_HANG" -> TrangThaiLichSu.DANG_GIAO
                else -> TrangThaiLichSu.CHUA_HOAN_TAT
            }
            val thoiDiem = listOfNotNull(
                parseIsoMillis(chuyen.hoanThanhLuc).takeIf { it > 0 },
                donCuaChuyen.mapNotNull { parseIsoMillis(it.giaoLuc).takeIf { t -> t > 0 } }.maxOrNull(),
                parseIsoMillis(chuyen.nhanLuc).takeIf { it > 0 },
                parseIsoMillis(chuyen.taoLuc).takeIf { it > 0 },
            ).firstOrNull() ?: System.currentTimeMillis()
            val thuNhap = donCuaChuyen.filter { it.trangThai == "HOAN_THANH" }.sumOf { it.thuNhapTaiXe }
            val tienThuHo = donCuaChuyen.sumOf {
                if (!it.daThanhToan && it.daThuTienMat) (it.tienMon + it.phiGiao - it.giamGia).coerceAtLeast(0) else 0
            }
            ChuyenLichSu(
                maLuot = chuyen.id,
                cacMaDon = donCuaChuyen.map { it.id },
                tenQuan = tenCacQuan,
                soDon = donCuaChuyen.size.coerceAtLeast(if (chuyen.laChuyenGhep) 2 else 1),
                soDonDaGiao = soDonDaGiao,
                thoiDiem = thoiDiem,
                thuNhap = thuNhap,
                tienDaThu = tienThuHo,
                trangThai = trangThai,
            )
        }.sortedWith(
            compareByDescending<ChuyenLichSu> { it.trangThai == TrangThaiLichSu.DANG_GIAO }
                .thenByDescending { it.thoiDiem }
        )
    }

    suspend fun taiChiTietLichSu(maLuot: String): ChiTietLichSuSupabase? = withContext(Dispatchers.IO) {
        val row = postgrest["chuyen_giao"].select {
            filter { eq("id", maLuot) }
        }.decodeSingleOrNull<ChuyenGiaoRow>() ?: return@withContext null

        val chiTietChuyen = chuyenTheoRow(row)
        val cacDon = chiTietChuyen.deNghi.cacDon
        val hoanThanhLuc = parseIsoMillis(row.hoanThanhLuc)
        val cacKhoan = cacDon.filter { it.daGiao }.map { don ->
            MucThuNhap(
                maLuot = row.id,
                maDon = don.ma,
                tenQuan = chiTietChuyen.deNghi.tenQuan,
                soDonTrongChuyen = cacDon.size,
                giaoLuc = don.giaoLuc.takeIf { it > 0 } ?: hoanThanhLuc.takeIf { it > 0 } ?: chiTietChuyen.nhanChuyenLuc,
                thuNhap = don.thuNhapTaiXe,
                tienThuHo = if (!don.daThanhToan && don.daThuTienMat) don.canThu else 0,
                hoanThanhLuc = if (row.buocGiao == "HOAN_THANH") hoanThanhLuc else 0L,
            )
        }
        val trangThai = when (row.buocGiao) {
            "HOAN_THANH" -> TrangThaiLichSu.HOAN_THANH
            "DEN_QUAN", "LAY_HANG", "GIAO_HANG" -> TrangThaiLichSu.DANG_GIAO
            else -> TrangThaiLichSu.CHUA_HOAN_TAT
        }
        val lichSu = ChuyenLichSu(
            maLuot = row.id,
            cacMaDon = cacDon.map { it.ma },
            tenQuan = chiTietChuyen.deNghi.tenQuan,
            soDon = cacDon.size.coerceAtLeast(if (row.laChuyenGhep) 2 else 1),
            soDonDaGiao = cacDon.count { it.daGiao },
            thoiDiem = hoanThanhLuc.takeIf { it > 0 } ?: cacKhoan.maxOfOrNull { it.giaoLuc } ?: chiTietChuyen.nhanChuyenLuc,
            thuNhap = cacKhoan.sumOf { it.thuNhap },
            tienDaThu = cacDon.sumOf { if (!it.daThanhToan && it.daThuTienMat) it.canThu else 0 },
            trangThai = trangThai,
        )
        ChiTietLichSuSupabase(
            chuyen = lichSu,
            cacDon = cacDon,
            cacKhoanThuNhap = cacKhoan,
            buocGiao = chiTietChuyen.buocGiao,
            nhanChuyenLuc = chiTietChuyen.nhanChuyenLuc,
            laChuyenDangChay = trangThai == TrangThaiLichSu.DANG_GIAO,
        )
    }

    suspend fun taiThongBao(taiXeId: String): List<ThongBaoSupabaseItem> = withContext(Dispatchers.IO) {
        val rows = postgrest["thong_bao"].select {
            filter { eq("tai_khoan_id", taiXeId) }
            order("tao_luc", Order.DESCENDING)
            limit(40)
        }.decodeList<ThongBaoRow>()

        rows.map { row ->
            val loai = when (row.loai) {
                "DE_NGHI" -> LoaiThongBao.DE_NGHI
                "DANG_GIAO" -> LoaiThongBao.DANG_GIAO
                "HOAN_THANH" -> LoaiThongBao.HOAN_THANH
                else -> LoaiThongBao.HUY
            }
            ThongBaoSupabaseItem(
                thongBao = ThongBaoTaiXe(
                    ma = row.id,
                    noiDung = row.noiDung,
                    thoiDiem = parseIsoMillis(row.taoLuc).takeIf { it > 0 } ?: System.currentTimeMillis(),
                    loai = loai,
                    maDich = row.maDich,
                ),
                daDoc = row.daDoc,
            )
        }
    }

    suspend fun danhDauDaDocThongBao(id: String) = withContext(Dispatchers.IO) {
        postgrest["thong_bao"].update({ set("da_doc", true) }) {
            filter { eq("id", id) }
        }
    }

    suspend fun danhDauDocTatCaThongBao(taiXeId: String) = withContext(Dispatchers.IO) {
        postgrest["thong_bao"].update({ set("da_doc", true) }) {
            filter {
                eq("tai_khoan_id", taiXeId)
                eq("da_doc", false)
            }
        }
    }

    suspend fun doiMatKhau(
        taiXeId: String,
        matKhauCu: String,
        matKhauMoi: String,
    ): KetQuaDoiMatKhau = withContext(Dispatchers.IO) {
        runCatching {
            val row = postgrest["tai_khoan"].select {
                filter { eq("id", taiXeId) }
            }.decodeSingleOrNull<TaiKhoanRow>() ?: return@withContext KetQuaDoiMatKhau.LOI_HE_THONG

            if (row.matKhau != matKhauCu) {
                return@withContext KetQuaDoiMatKhau.SAI_MAT_KHAU_CU
            }
            postgrest["tai_khoan"].update({
                set("mat_khau", matKhauMoi)
            }) {
                filter { eq("id", taiXeId) }
            }
            KetQuaDoiMatKhau.THANH_CONG
        }.getOrDefault(KetQuaDoiMatKhau.LOI_HE_THONG)
    }

    suspend fun taiLienHeQuanTri(): ThongTinLienHeQuanTri? = withContext(Dispatchers.IO) {
        runCatching {
            val admin = postgrest["tai_khoan"].select {
                filter { eq("vai_tro", "ADMIN") }
                limit(1)
            }.decodeList<TaiKhoanRow>().firstOrNull() ?: return@withContext null
            ThongTinLienHeQuanTri(
                soDienThoai = admin.soDienThoai.trim(),
                email = admin.email.orEmpty().trim(),
            )
        }.getOrNull()
    }

    suspend fun taiBaoCaoSuCoTheoChuyen(chuyenId: String): List<BaoCaoSuCoHienThi> = withContext(Dispatchers.IO) {
        postgrest["bao_cao_su_co"].select {
            filter { eq("chuyen_giao_id", chuyenId) }
            order("tao_luc", Order.DESCENDING)
        }.decodeList<BaoCaoSuCoRow>().map {
            BaoCaoSuCoHienThi(
                phamVi = it.phamVi,
                lyDo = it.lyDo,
                ghiChu = it.ghiChu,
                trangThai = it.trangThai,
                taoLuc = parseIsoMillis(it.taoLuc),
            )
        }
    }

    private suspend fun taiQuanTheoIds(ids: List<String>): Map<String, QuanAnRow> {
        if (ids.isEmpty()) return emptyMap()
        return postgrest["quan_an"].select {
            filter { isIn("id", ids) }
        }.decodeList<QuanAnRow>().associateBy { it.id }
    }

    private fun DonHangRow.toModel(quan: QuanAnRow? = null, thuNhapOverride: Int? = null): DonTrongDeNghi = DonTrongDeNghi(
        ma = id,
        tenKhach = tenKhach,
        diaChi = diaChiGiao,
        tienMon = tienMon,
        phiGiao = phiGiao,
        daThanhToan = daThanhToan,
        khongLayNhua = khongLayNhua,
        chiTietMon = chiTietMonTomTat,
        soDienThoai = soDienThoaiKhach.ifBlank { "0903 555 777" },
        viDo = viDoGiao,
        kinhDo = kinhDoGiao,
        ghiChu = DonGhepHelper.loaiBoTheNhom(ghiChu),
        daLayHang = daLayHang,
        daGiao = trangThai == "HOAN_THANH",
        daThuTienMat = daThuTienMat,
        thuNhapTaiXe = thuNhapOverride ?: thuNhapTaiXe,
        giaoLuc = parseIsoMillis(giaoLuc),
        giamGia = giamGia,
        quanId = quanId,
        tenQuan = quan?.tenQuan?.ifBlank { "Quán FoodGo" }.orEmpty(),
        diaChiQuan = quan?.diaChi.orEmpty(),
        soDienThoaiQuan = quan?.soDienThoai?.ifBlank { "0236000000" } ?: "0236000000",
        viDoQuan = quan?.viDo ?: 16.0718,
        kinhDoQuan = quan?.kinhDo ?: 108.2215,
        khachHangId = khachHangId,
        chuQuanId = quan?.chuQuanId,
    )

    private fun laNgay(luc: Long, ngay: LocalDate): Boolean =
        luc > 0 && Instant.ofEpochMilli(luc).atZone(muiGio).toLocalDate() == ngay

    private fun parseIsoMillis(iso: String?): Long {
        if (iso.isNullOrBlank()) return 0L
        return runCatching { OffsetDateTime.parse(iso).toInstant().toEpochMilli() }
            .recoverCatching { Instant.parse(iso).toEpochMilli() }
            .getOrDefault(0L)
    }
}
