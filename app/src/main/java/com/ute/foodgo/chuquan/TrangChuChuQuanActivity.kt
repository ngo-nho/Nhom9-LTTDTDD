
package com.ute.foodgo.chuquan

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.R
import com.ute.foodgo.common.PhienDangNhap
import com.ute.foodgo.data.model.QuanAn
import com.ute.foodgo.data.repository.QuanAnRepository
import com.ute.foodgo.data.repository.ThongBaoRepository
import com.ute.foodgo.databinding.ActivityTrangChuChuQuanBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import android.widget.RadioGroup

class TrangChuChuQuanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrangChuChuQuanBinding

    private var dangMoCua = true
    private var quanAnHienTai: QuanAn? = null
    private var danhSachQuan: List<QuanAn> = emptyList()
    private var danhSachDonCho: List<DonHang> = emptyList()
    private var dangCapNhatTrangThai = false

    private val prefs by lazy {
        getSharedPreferences("FoodGo_Quan", MODE_PRIVATE)
    }

    companion object {
        private const val KEY_QUAN_DANG_CHON = "quan_dang_chon"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTrangChuChuQuanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        xuLyDieuHuong()

        binding.tvTenQuan.setOnClickListener {
            hienThiDanhSachChonQuan()
        }
    }

    override fun onResume() {
        super.onResume()

        if (::binding.isInitialized) {
            taiDuLieuQuan()
        }
    }

    // TẢI DỮ LIỆU QUÁN CỦA CHỦ QUÁN
    private fun taiDuLieuQuan() {

        val taiKhoan = PhienDangNhap.layTaiKhoanHienTai(this)

        if (taiKhoan == null) {
            thongBao("Không tìm thấy phiên đăng nhập")
            return
        }

        binding.tvLoiChaoChuQuan.text =
            "Xin chào, ${taiKhoan.hoTen} 👋"

        capNhatSoThongBao(taiKhoan.id)

        lifecycleScope.launch {
            try {
                danhSachQuan =
                    QuanAnRepository.getByChuQuanId(taiKhoan.id)

                if (danhSachQuan.isEmpty()) {
                    quanAnHienTai = null
                    thongBao("Tài khoản chưa có quán ăn")
                    return@launch
                }

                val idQuanDaLuu =
                    prefs.getString(KEY_QUAN_DANG_CHON, null)

                quanAnHienTai = danhSachQuan.firstOrNull {
                    it.id == idQuanDaLuu
                } ?: danhSachQuan.first()

                prefs.edit()
                    .putString(KEY_QUAN_DANG_CHON, quanAnHienTai!!.id)
                    .putString("tenQuan", quanAnHienTai!!.tenQuan)
                    .putString("soDienThoai", quanAnHienTai!!.soDienThoai)
                    .putString("diaChi", quanAnHienTai!!.diaChi)
                    .apply()

                dangMoCua = quanAnHienTai!!.dangMoCua

                hienThiThongTinQuan()
                hienThiTongDoanhThu()
                taiDonChoTrangChu()
                hienThiTrangThaiQuan()

            } catch (e: Exception) {
                thongBao("Không thể tải danh sách quán: ${e.message}")
            }
        }
    }

    // CHỌN QUÁN ĂN
    private fun hienThiDanhSachChonQuan() {

        if (danhSachQuan.isEmpty()) {
            thongBao("Chưa có danh sách quán")
            return
        }

        val tenCacQuan = danhSachQuan.map {
            it.tenQuan
        }.toTypedArray()

        val viTriDangChon = danhSachQuan.indexOfFirst {
            it.id == quanAnHienTai?.id
        }

        AlertDialog.Builder(this)
            .setTitle("Chọn quán ăn")
            .setSingleChoiceItems(
                tenCacQuan,
                viTriDangChon
            ) { dialog, viTri ->

                val quanDuocChon = danhSachQuan[viTri]

                quanAnHienTai = quanDuocChon
                dangMoCua = quanDuocChon.dangMoCua

                prefs.edit()
                    .putString(KEY_QUAN_DANG_CHON, quanDuocChon.id)
                    .putString("tenQuan", quanDuocChon.tenQuan)
                    .putString("soDienThoai", quanDuocChon.soDienThoai)
                    .putString("diaChi", quanDuocChon.diaChi)
                    .apply()

                hienThiThongTinQuan()
                hienThiTongDoanhThu()
                taiDonChoTrangChu()
                hienThiTrangThaiQuan()

                dialog.dismiss()

                thongBao("Đã chuyển sang ${quanDuocChon.tenQuan}")
            }
            .setNegativeButton("Đóng", null)
            .show()
    }

    // HIỂN THỊ THÔNG TIN QUÁN
    private fun hienThiThongTinQuan() {

        val quanAn = quanAnHienTai ?: return

        binding.tvTenQuan.text = "${quanAn.tenQuan}  ▾"

        binding.tvDiaChiQuan.text =
            "●  Địa chỉ: ${quanAn.diaChi}"

        binding.tvGioHoatDong.text =
            "●  Giờ hoạt động: ${quanAn.gioMo} – ${quanAn.gioDong}"
    }

    // HIỂN THỊ TRẠNG THÁI QUÁN
    private fun hienThiTrangThaiQuan() {

        binding.swTrangThai.setOnCheckedChangeListener(null)

        binding.swTrangThai.isChecked = dangMoCua

        binding.tvTrangThaiQuan.text =
            if (dangMoCua) "Đang mở cửa" else "Đang đóng cửa"

        binding.tvMoTaTrangThai.text =
            if (dangMoCua) {
                "Khách có thể đặt món khi quán đang mở cửa"
            } else {
                "Khách không thể đặt món khi quán đang đóng cửa"
            }

        binding.tvTrangThaiKetNoi.text =
            if (dangMoCua) "● Trực tuyến" else "● Đang offline"

        binding.tvTrangThaiKetNoi.setTextColor(
            getColor(
                if (dangMoCua) R.color.green_foodgo
                else R.color.red_foodgo
            )
        )

        binding.swTrangThai.thumbTintList =
            ColorStateList.valueOf(
                getColor(android.R.color.white)
            )

        binding.swTrangThai.trackTintList =
            ColorStateList.valueOf(
                getColor(
                    if (dangMoCua) R.color.green_foodgo
                    else R.color.gray_foodgo
                )
            )

        binding.tvXemTatCa.text =
            if (danhSachDonCho.isNotEmpty()) "Xem tất cả"
            else "Chưa có đơn mới"

        binding.tvXemTatCa.isEnabled =
            danhSachDonCho.isNotEmpty()

        xuLyTrangThaiQuan()
    }

    // CẬP NHẬT SỐ LƯỢNG THÔNG BÁO CHƯA ĐỌC
    private fun capNhatSoThongBao(taiKhoanId: String) {

        lifecycleScope.launch {
            try {
                val soLuong =
                    ThongBaoRepository.getChuaDoc(taiKhoanId).size

                binding.tvSoThongBao.text =
                    if (soLuong > 9) "9+" else soLuong.toString()

                binding.tvSoThongBao.visibility =
                    if (soLuong > 0) View.VISIBLE else View.GONE

            } catch (e: Exception) {
                binding.tvSoThongBao.visibility = View.GONE
            }
        }
    }

    // TẢI TẤT CẢ ĐƠN HÀNG CHỜ XÁC NHẬN
    private fun taiDonChoTrangChu() {
        lifecycleScope.launch {
            try {
                danhSachDonCho = DonHangRepository
                    .layDanhSach(this@TrangChuChuQuanActivity)
                    .filter {
                        it.trangThai == DonHang.CHO_XAC_NHAN
                    }
                    .sortedByDescending { it.ngayDat }

                hienThiDonChoTrangChu()

            } catch (e: Exception) {
                danhSachDonCho = emptyList()

                binding.tvDonMoi.text = "0"
                binding.cardDonHang1.visibility = View.GONE
                binding.cardDonHang2.visibility = View.GONE

                thongBao("Không tải được đơn hàng: ${e.message}")
            }
        }
    }

    // HIỂN THỊ ĐƠN HÀNG TRÊN TRANG CHỦ
    private fun hienThiDonChoTrangChu() {

        // Tổng số đơn chờ xác nhận
        binding.tvDonMoi.text = danhSachDonCho.size.toString()

        // Chỉ hiển thị tối đa 2 đơn trên trang chủ
        val don1 = danhSachDonCho.getOrNull(0)
        val don2 = danhSachDonCho.getOrNull(1)

        binding.cardDonHang1.visibility =
            if (don1 == null) View.GONE else View.VISIBLE

        binding.cardDonHang2.visibility =
            if (don2 == null) View.GONE else View.VISIBLE

        binding.tvXemTatCa.text =
            if (danhSachDonCho.isEmpty()) "Chưa có đơn mới"
            else "Xem tất cả"

        binding.tvXemTatCa.isEnabled =
            danhSachDonCho.isNotEmpty()

        don1?.let {
            binding.tvMaDon1.text = "#${it.maDon}"
            binding.tvThoiGianDon1.text = "◷ ${it.thoiGian}"
            binding.tvTenKhachDon1.text = "♙  ${it.tenKhach}"

            binding.tvMonDon1.text =
                "▣  ${it.danhSachMon.joinToString(", ") { mon ->
                    "${mon.tenMon} ×${mon.soLuong}"
                }}"

            binding.tvTongTienDon1.text =
                "▤  ${NumberFormat.getNumberInstance(Locale("vi", "VN")).format(it.tongTien)}đ"
        }

        don2?.let {
            binding.tvMaDon2.text = "#${it.maDon}"
            binding.tvThoiGianDon2.text = "◷ ${it.thoiGian}"
            binding.tvTenKhachDon2.text = "♙  ${it.tenKhach}"

            binding.tvMonDon2.text =
                "▣  ${it.danhSachMon.joinToString(", ") { mon ->
                    "${mon.tenMon} ×${mon.soLuong}"
                }}"

            binding.tvTongTienDon2.text =
                "▤  ${NumberFormat.getNumberInstance(Locale("vi", "VN")).format(it.tongTien)}đ"
        }
    }

    // TỪ CHỐI ĐƠN HÀNG
    private fun tuChoiDonTrangChu(viTri: Int) {

        val don = danhSachDonCho.getOrNull(viTri) ?: return

        val dialogView = layoutInflater.inflate(
            R.layout.dialog_tu_choi_don,
            null
        )

        val radioGroup =
            dialogView.findViewById<RadioGroup>(R.id.rgLyDoTuChoi)

        val edtLyDoKhac =
            dialogView.findViewById<EditText>(R.id.edtLyDoKhac)

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            edtLyDoKhac.visibility =
                if (checkedId == R.id.rbLyDoKhac) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Từ chối đơn #${don.maDon}")
            .setView(dialogView)
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xác nhận từ chối", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val lyDo = when (radioGroup.checkedRadioButtonId) {
                        R.id.rbHetNguyenLieu ->
                            "Quán hết nguyên liệu"

                        R.id.rbMonTamHet ->
                            "Món ăn tạm hết"

                        R.id.rbQuanQuaTai ->
                            "Quán đang quá tải"

                        R.id.rbKhongDapUng ->
                            "Không đáp ứng được yêu cầu"

                        R.id.rbLyDoKhac ->
                            edtLyDoKhac.text.toString().trim()

                        else -> ""
                    }

                    if (lyDo.isBlank()) {
                        thongBao("Vui lòng chọn hoặc nhập lý do từ chối")
                        return@setOnClickListener
                    }

                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false

                    lifecycleScope.launch {
                        try {
                            val thanhCong = DonHangRepository.tuChoiDon(
                                this@TrangChuChuQuanActivity,
                                don.maDon,
                                lyDo
                            )

                            if (thanhCong) {
                                thongBao("Đã từ chối đơn ${don.maDon}")
                                dialog.dismiss()
                                taiDonChoTrangChu()
                            } else {
                                thongBao("Không tìm thấy đơn hàng")
                                dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                                ).isEnabled = true
                            }

                        } catch (e: Exception) {
                            thongBao("Từ chối đơn thất bại: ${e.message}")

                            dialog.getButton(
                                AlertDialog.BUTTON_POSITIVE
                            ).isEnabled = true
                        }
                    }
                }
        }

        dialog.show()
    }



    // HIỂN THỊ TỔNG DOANH THU
    private fun hienThiTongDoanhThu() {

        lifecycleScope.launch {
            try {
                val tongTien =
                    DonHangRepository.layDanhSach(this@TrangChuChuQuanActivity)
                        .filter {
                            it.trangThai == DonHang.HOAN_THANH
                        }
                        .sumOf {
                            it.tongTien
                        }

                val dinhDang =
                    NumberFormat.getNumberInstance(Locale("vi", "VN"))

                binding.tvDoanhThu.text =
                    dinhDang.format(tongTien) + "đ"

            } catch (e: Exception) {
                binding.tvDoanhThu.text = "--"
                thongBao("Không thể tải doanh thu: ${e.message}")
            }
        }
    }

    // CẬP NHẬT TRẠNG THÁI QUÁN TRÊN SUPABASE
    private fun xuLyTrangThaiQuan() {

        binding.swTrangThai.setOnCheckedChangeListener { _, isChecked ->

            if (dangCapNhatTrangThai || dangMoCua == isChecked) {
                return@setOnCheckedChangeListener
            }

            val quanAn = quanAnHienTai

            if (quanAn == null) {
                hienThiTrangThaiQuan()
                thongBao("Chưa có thông tin quán")
                return@setOnCheckedChangeListener
            }

            dangCapNhatTrangThai = true
            binding.swTrangThai.isEnabled = false

            lifecycleScope.launch {
                try {
                    val taiKhoan =
                        PhienDangNhap.layTaiKhoanHienTai(this@TrangChuChuQuanActivity)
                            ?: error("Phiên đăng nhập đã hết hạn")

                    QuanAnRepository.updateDangMoCua(
                        id = quanAn.id,
                        chuQuanId = taiKhoan.id,
                        dangMoCua = isChecked
                    )

                    dangMoCua = isChecked

                    quanAnHienTai = quanAn.copy(
                        dangMoCua = isChecked
                    )

                    danhSachQuan = danhSachQuan.map {
                        if (it.id == quanAn.id) {
                            it.copy(dangMoCua = isChecked)
                        } else {
                            it
                        }
                    }

                    thongBao(
                        if (dangMoCua) "Quán đã mở cửa"
                        else "Quán đã đóng cửa"
                    )

                } catch (e: Exception) {
                    thongBao(
                        "Cập nhật trạng thái thất bại: ${e.message}"
                    )
                } finally {
                    dangCapNhatTrangThai = false
                    binding.swTrangThai.isEnabled = true
                    hienThiTrangThaiQuan()
                }
            }
        }
    }

    // XỬ LÝ ĐIỀU HƯỚNG
    private fun xuLyDieuHuong() {

        binding.navDonHang.setOnClickListener {
            moManHinhDonHang()
        }

        binding.tvXemTatCa.setOnClickListener {
            if (dangMoCua) {
                moManHinhDonHang()
            }
        }

        binding.navTongQuan.setOnClickListener {
            thongBao("Bạn đang ở trang Tổng quan")
        }

        binding.navMonAn.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    DanhSachMonAnActivity::class.java
                )
            )
        }

        binding.navTaiKhoan.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    TaiKhoanChuQuanActivity::class.java
                )
            )
            finish()
        }

        // MỞ MÀN HÌNH THÔNG BÁO RIÊNG
        binding.layoutThongBao.setOnClickListener {
            startActivity(
                Intent(
                    this@TrangChuChuQuanActivity,
                    ThongBaoChuQuanActivity::class.java
                )
            )
        }

        binding.btnChinhSua.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    ChinhSuaThongTinQuanActivity::class.java
                )
            )
        }

        binding.cardDoanhThu.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    DoanhThuActivity::class.java
                )
            )
        }

        binding.btnNhanDon1.setOnClickListener {
            nhanDonHang(0)
        }

        binding.btnNhanDon2.setOnClickListener {
            nhanDonHang(1)
        }

        binding.btnTuChoi1.setOnClickListener {
            tuChoiDonTrangChu(0)
        }

        binding.btnTuChoi2.setOnClickListener {
            tuChoiDonTrangChu(1)
        }
    }

    // NHẬN ĐƠN HÀNG
    private fun nhanDonHang(viTri: Int) {

        lifecycleScope.launch {
            try {
                val danhSachChoXacNhan =
                    DonHangRepository.layDanhSach(this@TrangChuChuQuanActivity)
                        .filter {
                            it.trangThai == DonHang.CHO_XAC_NHAN
                        }

                if (viTri !in danhSachChoXacNhan.indices) {
                    thongBao("Đơn hàng không còn chờ xác nhận")
                    return@launch
                }

                val donHang = danhSachChoXacNhan[viTri]

                DonHangRepository.capNhatTrangThai(
                    this@TrangChuChuQuanActivity,
                    donHang.maDon,
                    DonHang.DANG_CHUAN_BI
                )

                hienThiTongDoanhThu()

                thongBao("Đã nhận đơn ${donHang.maDon}")

                startActivity(
                    Intent(
                        this@TrangChuChuQuanActivity,
                        QuanLyDonHangActivity::class.java
                    ).apply {
                        putExtra(
                            "TAB_DON_HANG",
                            DonHang.DANG_CHUAN_BI
                        )
                    }
                )

            } catch (e: Exception) {
                thongBao("Nhận đơn thất bại: ${e.message}")
            }
        }
    }

    // MỞ MÀN HÌNH ĐƠN HÀNG
    private fun moManHinhDonHang() {

        val intent = Intent(
            this,
            QuanLyDonHangActivity::class.java
        )

        intent.putExtra(
            "TAB_DON_HANG",
            DonHang.CHO_XAC_NHAN
        )

        startActivity(intent)
    }

    // HIỂN THỊ TOAST
    private fun thongBao(noiDung: String) {
        Toast.makeText(
            this,
            noiDung,
            Toast.LENGTH_SHORT
        ).show()
    }
}
