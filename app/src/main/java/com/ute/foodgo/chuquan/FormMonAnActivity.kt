package com.ute.foodgo.chuquan

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ute.foodgo.databinding.ActivityFormMonAnBinding
import kotlinx.coroutines.launch

class FormMonAnActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormMonAnBinding

    private var maMon: String? = null
    private var anhUri: String = ""
    private var anhMoiDuocChon: Uri? = null
    private var monCu: MonAn? = null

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
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }

            anhMoiDuocChon = it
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

        binding.btnLuuMon.isEnabled = false

        lifecycleScope.launch {

            try {

                monCu = MonAnRepository
                    .layDanhSach(this@FormMonAnActivity)
                    .firstOrNull { it.maMon == maMon }

                val mon = monCu ?: run {
                    thongBao("Không tìm thấy món ăn trong quán đang chọn")
                    finish()
                    return@launch
                }

                binding.tvTieuDe.text = "Sửa thông tin món"
                binding.btnLuuMon.text = "Lưu thay đổi"

                binding.edtTenMon.setText(mon.tenMon)
                binding.edtGiaMon.setText(mon.gia.toString())
                binding.edtMoTa.setText(mon.moTa)

                binding.swConMon.isChecked = mon.conMon

                binding.tvMoTaTrangThai.text =
                    if (mon.conMon) {
                        "Cho phép khách đặt món"
                    } else {
                        "Tạm ngừng phục vụ món"
                    }

                anhUri = mon.anhUri

                if (anhUri.isNotEmpty()) {
                    MonAnImageLoader.hienThi(
                        binding.imgAnhMon,
                        anhUri
                    )
                }

                val viTri = danhSachDanhMuc.indexOf(mon.danhMuc)

                if (viTri >= 0) {
                    binding.spDanhMuc.setSelection(viTri)
                }

            } catch (e: Exception) {

                thongBao("Không thể tải thông tin món: ${e.message}")
                finish()

            } finally {
                binding.btnLuuMon.isEnabled = true
            }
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
                if (checked) {
                    "Cho phép khách đặt món"
                } else {
                    "Tạm ngừng phục vụ món"
                }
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

        val gia = giaText.filter { it.isDigit() }.toLongOrNull()

        if (gia == null || gia <= 0L || gia > Int.MAX_VALUE) {
            binding.edtGiaMon.error =
                "Giá món phải lớn hơn 0 và không vượt giới hạn"
            binding.edtGiaMon.requestFocus()
            return
        }

        val danhMuc = binding.spDanhMuc.selectedItem.toString()

        val monMoi = MonAn(
            maMon = maMon ?: "",
            tenMon = tenMon,
            gia = gia,
            danhMuc = danhMuc,
            moTa = moTa,
            anhUri = anhUri,
            conMon = binding.swConMon.isChecked
        )

        binding.btnLuuMon.isEnabled = false

        lifecycleScope.launch {

            try {

                // Nếu người dùng chọn ảnh mới thì tải ảnh lên Storage.
                val uriAnhMoi = anhMoiDuocChon

                if (uriAnhMoi != null) {

                    binding.btnLuuMon.text = "Đang tải ảnh..."

                    monMoi.anhUri = SupabaseStorageMonAn.taiAnhLen(
                        this@FormMonAnActivity,
                        uriAnhMoi
                    )
                }

                binding.btnLuuMon.text =
                    if (maMon == null) {
                        "Đang thêm món..."
                    } else {
                        "Đang cập nhật..."
                    }

                if (maMon == null) {

                    MonAnRepository.themMon(
                        this@FormMonAnActivity,
                        monMoi
                    )

                    thongBao("Thêm món thành công")

                } else {

                    check(
                        MonAnRepository.capNhatMon(
                            this@FormMonAnActivity,
                            monMoi
                        )
                    ) {
                        "Không tìm thấy món cần cập nhật"
                    }

                    thongBao("Cập nhật món thành công")
                }

                setResult(RESULT_OK)
                finish()

            } catch (e: Exception) {

                thongBao(
                    "Lưu món thất bại: ${e.message ?: "Lỗi kết nối"}"
                )

            } finally {

                binding.btnLuuMon.isEnabled = true

                binding.btnLuuMon.text =
                    if (maMon == null) {
                        "Thêm món"
                    } else {
                        "Lưu thay đổi"
                    }
            }
        }
    }

    private fun thongBao(noiDung: String) {
        Toast.makeText(
            this,
            noiDung,
            Toast.LENGTH_SHORT
        ).show()
    }
}