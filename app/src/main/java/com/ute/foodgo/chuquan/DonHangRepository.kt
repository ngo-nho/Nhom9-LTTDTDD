package com.ute.foodgo.chuquan

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object DonHangRepository {

    private const val TEN_PREF = "foodgo_don_hang"
    private const val KHOA_DANH_SACH = "danh_sach"

    fun layDanhSach(context: Context): MutableList<DonHang> {
        val prefs = context.getSharedPreferences(TEN_PREF, Context.MODE_PRIVATE)
        val json = prefs.getString(KHOA_DANH_SACH, null)

        if (json.isNullOrEmpty()) {
            val duLieuMau = taoDuLieuMau()
            luuDanhSach(context, duLieuMau)
            return duLieuMau
        }

        return try {
            val mang = JSONArray(json)
            MutableList(mang.length()) { i ->
                val item = mang.getJSONObject(i)
                val mangMon = item.getJSONArray("danhSachMon")

                val mon = MutableList(mangMon.length()) { j ->
                    val m = mangMon.getJSONObject(j)
                    MonDat(
                        m.getString("tenMon"),
                        m.getInt("soLuong"),
                        m.getLong("donGia")
                    )
                }

                DonHang(
                    maDon = item.getString("maDon"),
                    tenKhach = item.getString("tenKhach"),
                    soDienThoai = item.getString("soDienThoai"),
                    diaChi = item.getString("diaChi"),
                    danhSachMon = mon,
                    ghiChu = item.optString("ghiChu"),
                    phuongThuc = item.optString("phuongThuc"),
                    thoiGian = item.optString("thoiGian"),
                    trangThai = item.getString("trangThai"),
                    lyDoTuChoi = item.optString("lyDoTuChoi")
                )
            }
        } catch (e: Exception) {
            taoDuLieuMau().also { luuDanhSach(context, it) }
        }
    }

    fun luuDanhSach(context: Context, danhSach: List<DonHang>) {
        val mang = JSONArray()

        danhSach.forEach { don ->
            val mangMon = JSONArray()

            don.danhSachMon.forEach { mon ->
                mangMon.put(
                    JSONObject().apply {
                        put("tenMon", mon.tenMon)
                        put("soLuong", mon.soLuong)
                        put("donGia", mon.donGia)
                    }
                )
            }

            mang.put(
                JSONObject().apply {
                    put("maDon", don.maDon)
                    put("tenKhach", don.tenKhach)
                    put("soDienThoai", don.soDienThoai)
                    put("diaChi", don.diaChi)
                    put("danhSachMon", mangMon)
                    put("ghiChu", don.ghiChu)
                    put("phuongThuc", don.phuongThuc)
                    put("thoiGian", don.thoiGian)
                    put("trangThai", don.trangThai)
                    put("lyDoTuChoi", don.lyDoTuChoi)
                }
            )
        }

        context.getSharedPreferences(TEN_PREF, Context.MODE_PRIVATE)
            .edit()
            .putString(KHOA_DANH_SACH, mang.toString())
            .apply()
    }

    fun capNhatTrangThai(
        context: Context,
        maDon: String,
        trangThaiMoi: String
    ): Boolean {
        val danhSach = layDanhSach(context)
        val don = danhSach.find { it.maDon == maDon } ?: return false

        don.trangThai = trangThaiMoi
        luuDanhSach(context, danhSach)
        return true
    }

    fun tuChoiDon(
        context: Context,
        maDon: String,
        lyDo: String
    ): Boolean {
        val danhSach = layDanhSach(context)
        val don = danhSach.find { it.maDon == maDon } ?: return false

        don.trangThai = DonHang.DA_HUY
        don.lyDoTuChoi = lyDo
        luuDanhSach(context, danhSach)
        return true
    }

    private fun taoDuLieuMau(): MutableList<DonHang> {
        fun taoMon(ten: String, gia: Long, soLuong: Int = 1) =
            MonDat(ten, soLuong, gia)

        return mutableListOf(
            DonHang(
                "FG1024", "Nguyễn Văn An", "0905 123 456",
                "12 Phan Bội Châu, Hội An",
                listOf(taoMon("2x Phở Bò Tái", 45000), taoMon("1x Cơm Tấm Sườn", 25000)),
                "Ít cay", "Tiền mặt", "12:30", DonHang.CHO_XAC_NHAN
            ),
            DonHang(
                "FG1023", "Trần Thị Bích", "0912 345 789",
                "Đường Bà Triệu, Hội An",
                listOf(taoMon("1x Bún Bò Huế", 55000), taoMon("1x Chả Giò", 25000)),
                "Không hành, để riêng đá", "Tiền mặt", "12:28", DonHang.CHO_XAC_NHAN
            ),
            DonHang(
                "FG1022", "Lê Minh Hoàng", "0988 111 222",
                "Cẩm Phô, Hội An",
                listOf(taoMon("1x Mì Quảng", 45000), taoMon("1x Trà Đào", 20000)),
                "Ít dầu", "Chuyển khoản", "12:25", DonHang.CHO_XAC_NHAN
            ),
            DonHang(
                "FG1021", "Phạm Thu Hà", "0901 222 333",
                "Cẩm Châu, Hội An",
                listOf(taoMon("2x Cơm Gà", 50000)),
                "Không rau thơm", "Tiền mặt", "12:20", DonHang.DANG_CHUAN_BI
            ),
            DonHang(
                "FG1020", "Nguyễn Đức Long", "0902 333 444",
                "Thanh Hà, Hội An",
                listOf(taoMon("1x Bánh Mì", 30000), taoMon("1x Cà Phê", 25000)),
                "Nóng", "Tiền mặt", "12:15", DonHang.DANG_CHUAN_BI
            ),
            DonHang(
                "FG1019", "Lê Thị Mai", "0903 444 555",
                "Sơn Phong, Hội An",
                listOf(taoMon("1x Cơm Gà", 50000)),
                "Không ghi chú", "Tiền mặt", "12:10", DonHang.SAN_SANG
            )
        )
    }
}