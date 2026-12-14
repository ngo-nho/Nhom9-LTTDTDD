package com.ute.foodgo.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.ute.foodgo.R

class DieuPhoiDonAdapter(
    private var danhSach: MutableList<DieuPhoiDonModel>,
    private val danhSachTaiXeGoiY: List<String> = listOf(
        "Lê Văn D (1.2 km)",
        "Nguyễn Văn A (2.1 km)",
        "Trần Minh B (0.8 km)"
    )
) : RecyclerView.Adapter<DieuPhoiDonAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMaDon: TextView = view.findViewById(R.id.tvMaDonDieuPhoi)
        val tvTrangThai: TextView = view.findViewById(R.id.tvTrangThaiDonDieuPhoi)
        val tvTenQuan: TextView = view.findViewById(R.id.tvTenQuanDieuPhoi)
        val tvDiaChi: TextView = view.findViewById(R.id.tvDiaChiDieuPhoi)
        val tvTaiXe: TextView = view.findViewById(R.id.tvTaiXePhuTrach)
        val tvTongTien: TextView = view.findViewById(R.id.tvTongTienDieuPhoi)
        val btnGanTaiXe: TextView = view.findViewById(R.id.btnGanTaiXe)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dieu_phoi_don, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = danhSach[position]
        val context = holder.itemView.context

        holder.tvMaDon.text = item.maDon
        holder.tvTrangThai.text = item.trangThaiDon
        holder.tvTenQuan.text = "Quán: ${item.tenQuan}"
        holder.tvDiaChi.text = "Giao đến: ${item.diaChiGiao}"
        holder.tvTaiXe.text = "Tài xế: ${item.taiXePhuTrach}"
        holder.tvTongTien.text = item.tongTien

        when (item.trangThaiDon) {
            "Chờ điều phối" -> {
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#FEF9C3"))
                holder.tvTrangThai.setTextColor(Color.parseColor("#A16207"))
                holder.btnGanTaiXe.visibility = View.VISIBLE
                holder.btnGanTaiXe.text = "Gán tài xế gần nhất"
            }
            "Đang giao" -> {
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#DBEAFE"))
                holder.tvTrangThai.setTextColor(Color.parseColor("#1D4ED8"))
                holder.btnGanTaiXe.visibility = View.VISIBLE
                holder.btnGanTaiXe.text = "Hoàn tất đơn"
            }
            else -> {
                holder.tvTrangThai.setBackgroundColor(Color.parseColor("#DCFCE7"))
                holder.tvTrangThai.setTextColor(Color.parseColor("#15803D"))
                holder.btnGanTaiXe.visibility = View.GONE
            }
        }

        holder.btnGanTaiXe.setOnClickListener {
            if (item.trangThaiDon == "Chờ điều phối") {
                val taiXeChon = danhSachTaiXeGoiY[position % danhSachTaiXeGoiY.size]
                item.taiXePhuTrach = taiXeChon
                item.trangThaiDon = "Đang giao"
                notifyItemChanged(position)
                Toast.makeText(context, "Đã gán $taiXeChon cho ${item.maDon}", Toast.LENGTH_SHORT).show()
            } else if (item.trangThaiDon == "Đang giao") {
                item.trangThaiDon = "Hoàn tất"
                notifyItemChanged(position)
                Toast.makeText(context, "Đơn ${item.maDon} đã hoàn tất", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = danhSach.size

    fun capNhatDanhSach(danhSachMoi: List<DieuPhoiDonModel>) {
        danhSach.clear()
        danhSach.addAll(danhSachMoi)
        notifyDataSetChanged()
    }
}