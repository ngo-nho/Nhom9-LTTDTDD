package com.ute.foodgo.chuquan

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.ute.foodgo.databinding.ActivityFormMonAnBinding

class FormMonAnActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormMonAnBinding

    private var maMon: String? = null
    private var anhUri: String = ""

    private val danhSachDanhMuc = listOf(
        "Cơm", "Bún", "Phở", "Pizza", "Đồ uống"
    )

    private val chonAnh = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                contentResolver.takePersistableUriPermission(
                    it,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }

            anhUri = it.toString()
            binding.imgAnhMon.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityFormMonAnBinding.inflate(layoutInflater)
        setContentView(binding.root)

        maMon = intent.getStringExtra("MA_MON")

        khoiTaoDanhMuc()
        hienThiDuLieuCu()
        xuLySuKien()
    }

    private fun khoiTaoDanhMuc() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            danhSachDanhMuc
        )
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        binding.spDanhMuc.adapter = adapter
    }

    private fun hienThiDuLieuCu() {
        if (maMon == null) {
            binding.tvTieuDe.text = "Thêm món mới"
            binding.btnLuuMon.text = "Thêm món"
            return
        }

        val mon = MonAnRepository.layDanhSach(this)
            .find { it.maMon == maMon } ?: run {
            finish()
            return
        }

        binding.tvTieuDe.text = "Sửa thông tin món"
        binding.btnLuuMon.text = "Lưu thay đổi"

        binding.edtTenMon.setText(mon.tenMon)
        binding.edtGiaMon.setText(mon.gia.toString())
        binding.edtMoTa.setText(mon.moTa)
        binding.swConMon.isChecked = mon.conMon
        binding.tvMoTaTrangThai.text =
            if (mon.conMon) "Cho phép khách đặt món"
            else "Tạm ngừng phục vụ món"

        anhUri = mon.anhUri

        if (anhUri.isNotEmpty()) {
            binding.imgAnhMon.setImageURI(Uri.parse(anhUri))
        }

        val viTri = danhSachDanhMuc.indexOf(mon.danhMuc)
        if (viTri >= 0) {
            binding.spDanhMuc.setSelection(viTri)
        }
    }

    private fun xuLySuKien() {
        binding.btnDong.setOnClickListener {
            finish()
        }

        binding.btnChonAnh.setOnClickListener {
            chonAnh.launch(arrayOf("image/*"))
        }

        binding.swConMon.setOnCheckedChangeListener { _, checked ->
            binding.tvMoTaTrangThai.text =
                if (checked) "Cho phép khách đặt món"
                else "Tạm ngừng phục vụ món"
        }

        binding.btnLuuMon.setOnClickListener {
            luuMon()
        }
    }

    private fun luuMon() {
        val tenMon = binding.edtTenMon.text.toString().trim()
        val giaText = binding.edtGiaMon.text.toString().trim()
        val moTa = binding.edtMoTa.text.toString().trim()

        if (tenMon.isEmpty()) {
            binding.edtTenMon.error = "Vui lòng nhập tên món"
            binding.edtTenMon.requestFocus()
            return
        }

        val gia = giaText.toLongOrNull()

        if (gia == null || gia <= 0L) {
            binding.edtGiaMon.error = "Giá món phải lớn hơn 0"
            binding.edtGiaMon.requestFocus()
            return
        }

        val danhMuc = binding.spDanhMuc.selectedItem.toString()

        if (maMon == null) {
            val monMoi = MonAn(
                maMon = "MA${System.currentTimeMillis()}",
                tenMon = tenMon,
                gia = gia,
                danhMuc = danhMuc,
                moTa = moTa,
                anhUri = anhUri,
                conMon = binding.swConMon.isChecked
            )

            val thanhCong = MonAnRepository.themMon(this, monMoi)

            if (!thanhCong) {
                thongBao("Không thể thêm món ăn")
                return
            }

            thongBao("Thêm món thành công")
        } else {
            val monCu = MonAnRepository.layDanhSach(this)
                .find { it.maMon == maMon } ?: return

            val monMoi = monCu.copy(
                tenMon = tenMon,
                gia = gia,
                danhMuc = danhMuc,
                moTa = moTa,
                anhUri = anhUri,
                conMon = binding.swConMon.isChecked
            )

            if (!MonAnRepository.capNhatMon(this, monMoi)) {
                thongBao("Không thể cập nhật món")
                return
            }

            thongBao("Cập nhật món thành công")
        }

        setResult(RESULT_OK)
        finish()
    }

    private fun thongBao(noiDung: String) {
        Toast.makeText(this, noiDung, Toast.LENGTH_SHORT).show()
    }
}
