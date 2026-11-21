
package com.ute.foodgo.chuquan

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object DonHangRepository {

    private const val TEN_PREF = "foodgo_don_hang"
    private const val KHOA_DANH_SACH = "danh_sach"

    fun layDanhSach(context: Context): MutableList<DonHang> {
        val prefs = context.getSharedPreferences(
            TEN_PREF,
            Context.MODE_PRIVATE
        )

        val json = prefs.getString(KHOA_DANH_SACH, null)

        // Chưa có dữ liệu thì khởi tạo dữ liệu mẫu
        if (json.isNullOrEmpty()) {
            val duLieuMau = taoDuLieuMau()
            luuDanhSach(context, duLieuMau)
            return duLieuMau
        }

        val danhSach = try {
            val mang = JSONArray(json)

            MutableList(mang.length()) { i ->
                val item = mang.getJSONObject(i)
                val mangMon = item.getJSONArray("danhSachMon")

                val mon = MutableList(mangMon.length()) { j ->
                    val m = mangMon.getJSONObject(j)

                    MonDat(
                        tenMon = m.getString("tenMon"),
                        soLuong = m.getInt("soLuong"),
                        donGia = m.getLong("donGia")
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
                    lyDoTuChoi = item.optString("lyDoTuChoi"),
                    ngayDat = item.optLong(
                        "ngayDat",
                        System.currentTimeMillis()
                    )
                )
            }
        } catch (e: Exception) {
            val duLieuMau = taoDuLieuMau()
            luuDanhSach(context, duLieuMau)
            return duLieuMau
        }

        // Bổ sung các đơn hoàn thành còn thiếu
        val donHoanThanhMau = taoDuLieuMau().filter {
            it.trangThai == DonHang.HOAN_THANH
        }

        donHoanThanhMau.forEach { donMau ->
            if (danhSach.none { it.maDon == donMau.maDon }) {
                danhSach.add(donMau)
            }
        }

        luuDanhSach(context, danhSach)

        return danhSach
    }

    fun luuDanhSach(
        context: Context,
        danhSach: List<DonHang>
    ) {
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
                    put("ngayDat", don.ngayDat)
                }
            )
        }

        context.getSharedPreferences(
            TEN_PREF,
            Context.MODE_PRIVATE
        ).edit()
            .putString(KHOA_DANH_SACH, mang.toString())
            .apply()
    }
    // RESET LẠI DANH SÁCH ĐƠN HÀNG MẪU
    fun resetDonHangMau(context: Context): MutableList<DonHang> {
        val danhSach = taoDuLieuMau()

        // Lưu lại danh sách đơn hàng mẫu
        luuDanhSach(context, danhSach)

        // Đọc lại để bổ sung các đơn hoàn thành mẫu
        return layDanhSach(context)
    }

    fun capNhatTrangThai(
        context: Context,
        maDon: String,
        trangThaiMoi: String
    ): Boolean {
        val danhSach = layDanhSach(context)

        val donHang = danhSach.find { it.maDon == maDon }
            ?: return false

        donHang.trangThai = trangThaiMoi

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

        fun taoMon(
            ten: String,
            gia: Long,
            soLuong: Int = 1
        ) = MonDat(ten, soLuong, gia)

        val ngayHienTai = System.currentTimeMillis()

        return mutableListOf(
            DonHang(
                "FG1024",
                "Nguyễn Văn An",
                "0905 123 456",
                "12 Phan Bội Châu, Hội An",
                listOf(
                    taoMon("Phở Bò Tái", 45000, 2),
                    taoMon("Cơm Tấm Sườn", 25000)
                ),
                "Ít cay",
                "Tiền mặt",
                "12:30",
                DonHang.CHO_XAC_NHAN,
                ngayDat = ngayHienTai
            ),
            DonHang(
                "FG1023",
                "Trần Thị Bích",
                "0912 345 789",
                "Đường Bà Triệu, Hội An",
                listOf(
                    taoMon("Bún Bò Huế", 55000),
                    taoMon("Chả Giò", 25000)
                ),
                "Không hành, để riêng đá",
                "Tiền mặt",
                "12:28",
                DonHang.CHO_XAC_NHAN,
                ngayDat = ngayHienTai
            ),
            DonHang(
                "FG1022",
                "Lê Minh Hoàng",
                "0988 111 222",
                "Cẩm Phô, Hội An",
                listOf(
                    taoMon("Mì Quảng", 45000),
                    taoMon("Trà Đào", 20000)
                ),
                "Ít dầu",
                "Chuyển khoản",
                "12:25",
                DonHang.CHO_XAC_NHAN,
                ngayDat = ngayHienTai
            ),
            DonHang(
                "FG1021",
                "Phạm Thu Hà",
                "0901 222 333",
                "Cẩm Châu, Hội An",
                listOf(taoMon("Cơm Gà", 50000, 2)),
                "Không rau thơm",
                "Tiền mặt",
                "12:20",
                DonHang.DANG_CHUAN_BI,
                ngayDat = ngayHienTai
            ),
            DonHang(
                "FG1020",
                "Nguyễn Đức Long",
                "0902 333 444",
                "Thanh Hà, Hội An",
                listOf(
                    taoMon("Bánh Mì", 30000),
                    taoMon("Cà Phê", 25000)
                ),
                "Nóng",
                "Tiền mặt",
                "12:15",
                DonHang.DANG_CHUAN_BI,
                ngayDat = ngayHienTai
            ),
            DonHang(
                "FG1019",
                "Lê Thị Mai",
                "0903 444 555",
                "Sơn Phong, Hội An",
                listOf(taoMon("Cơm Gà", 50000)),
                "Không ghi chú",
                "Tiền mặt",
                "12:10",
                DonHang.SAN_SANG,
                ngayDat = ngayHienTai
            ),
            DonHang(
                "FG1017",
                "Hoàng Thị Thu",
                "0904 555 111",
                "25 Lê Duẩn, Đà Nẵng",
                listOf(taoMon("Cơm Tấm Sườn", 45000, 2)),
                "Ít cay",
                "Tiền mặt",
                "11:52",
                DonHang.HOAN_THANH,
                ngayDat = ngayHienTai
            ),
            DonHang(
                "FG1016",
                "Nguyễn Văn Bình",
                "0905 666 222",
                "Hải Châu, Đà Nẵng",
                listOf(taoMon("Bún Chả", 75000)),
                "Không hành",
                "Tiền mặt",
                "11:35",
                DonHang.HOAN_THANH,
                ngayDat = ngayHienTai
            ),
            DonHang(
                "FG1015",
                "Trần Thị Cúc",
                "0906 777 333",
                "Thanh Khê, Đà Nẵng",
                listOf(taoMon("Lẩu Thái", 120000)),
                "Không cay",
                "Chuyển khoản",
                "11:10",
                DonHang.HOAN_THANH,
                ngayDat = ngayHienTai
            ),
            DonHang(
                "FG1014",
                "Lý Văn Dũng",
                "0907 888 444",
                "Sơn Trà, Đà Nẵng",
                listOf(taoMon("Cơm Gà", 115000)),
                "Thêm nước mắm",
                "Tiền mặt",
                "10:45",
                DonHang.HOAN_THANH,
                ngayDat = ngayHienTai
            )
        )
    }
}
