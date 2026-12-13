package com.ute.foodgo.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.ute.foodgo.R

class TaiKhoanAdminAdapter(
    private var danhSach: MutableList<TaiKhoanAdminActivity>
) : RecyclerView.Adapter<TaiKhoanAdminAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAvatarChu: TextView = view.findViewById(R.id.tvAvatarChu)
        val tvHoTen: TextView = view.findViewById(R.id.tvHoTen)
        val tvVaiTroSdt: TextView = view.findViewById(R.id.tvVaiTroSdt)
        val tvTrangThai: TextView = view.findViewById(R.id.tvTrangThai)
        val layoutNutChoDuyet: LinearLayout = view.findViewById(R.id.layoutNutChoDuyet)
        val layoutNutThaoTac: LinearLayout = view.findViewById(R.id.layoutNutThaoTac)
        val btnDuyet: TextView = view.findViewById(R.id.btnDuyet)
        val btnTuChoi: TextView = view.findViewById(R.id.btnTuChoi)
        val btnKhoaMo: TextView = view.findViewById(R.id.btnKhoaMo)
        val btnXoa: TextView = view.findViewById(R.id.btnXoa)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tai_khoan_admin, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = danhSach[position]
        val context = holder.itemView.context

        holder.tvAvatarChu.text = item.tenVietTat
        holder.tvHoTen.text = item.hoTen
        holder.tvVaiTroSdt.text = "${item.vaiTro} • ${item.soDienThoai}"
        holder.tvTrangThai.text = item.trangThai

        when (item.trangThai) {
            "Hoạt động" -> {
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#DCFCE7"))
                holder.tvTrangThai.setTextColor(Color.parseColor("#15803D"))
                holder.layoutNutChoDuyet.visibility = View.GONE
                holder.layoutNutThaoTac.visibility = View.VISIBLE
                holder.btnKhoaMo.text = "Khóa"
            }
            "Chờ duyệt" -> {
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#FEF9C3"))
                holder.tvTrangThai.setTextColor(Color.parseColor("#A16207"))
                holder.layoutNutChoDuyet.visibility = View.VISIBLE
                holder.layoutNutThaoTac.visibility = View.GONE
            }
            "Khóa" -> {
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#FEE2E2"))
                holder.tvTrangThai.setTextColor(Color.parseColor("#DC2626"))
                holder.layoutNutChoDuyet.visibility = View.GONE
                holder.layoutNutThaoTac.visibility = View.VISIBLE
                holder.btnKhoaMo.text = "Mở"
            }
        }

        holder.btnDuyet.setOnClickListener {
            item.trangThai = "Hoạt động"
            notifyItemChanged(position)
            (context as? QuanLyTaiKhoanActivity)?.capNhatTrangThaiTrenDb(
                idTaiKhoan = item.id,
                trangThaiDbMoi = "HOAT_DONG",
                thongBaoThanhCong = "Đã duyệt ${item.hoTen}"
            ) ?: Toast.makeText(context, "Đã duyệt ${item.hoTen}", Toast.LENGTH_SHORT).show()
        }

        holder.btnTuChoi.setOnClickListener {
            danhSach.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, danhSach.size)
            Toast.makeText(context, "Đã từ chối ${item.hoTen}", Toast.LENGTH_SHORT).show()
        }

        holder.btnKhoaMo.setOnClickListener {
            val dangKhoa = item.trangThai == "Khóa"
            item.trangThai = if (dangKhoa) "Hoạt động" else "Khóa"
            notifyItemChanged(position)
            (context as? QuanLyTaiKhoanActivity)?.capNhatTrangThaiTrenDb(
                idTaiKhoan = item.id,
                trangThaiDbMoi = if (dangKhoa) "HOAT_DONG" else "BI_KHOA",
                thongBaoThanhCong = if (dangKhoa) "Đã mở khóa ${item.hoTen}" else "Đã khóa ${item.hoTen}"
            )
        }

        holder.btnXoa.setOnClickListener {
            danhSach.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, danhSach.size)
            Toast.makeText(context, "Đã xóa ${item.hoTen}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount(): Int = danhSach.size

    fun capNhatDanhSach(danhSachMoi: List<TaiKhoanAdminActivity>) {
        danhSach.clear()
        danhSach.addAll(danhSachMoi)
        notifyDataSetChanged()
    }
}