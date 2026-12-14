package com.ute.foodgo.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ute.foodgo.R

class TaiXeBanDoAdapter(
    private var danhSach: MutableList<TaiXeBanDoModel>
) : RecyclerView.Adapter<TaiXeBanDoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAvatarTaiXe: TextView = view.findViewById(R.id.tvAvatarTaiXe)
        val tvTenTaiXe: TextView = view.findViewById(R.id.tvTenTaiXe)
        val tvBienSoXe: TextView = view.findViewById(R.id.tvBienSoXe)
        val tvTrangThaiTaiXe: TextView = view.findViewById(R.id.tvTrangThaiTaiXe)
        val tvKhoangCachTaiXe: TextView = view.findViewById(R.id.tvKhoangCachTaiXe)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tai_xe_ban_do, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = danhSach[position]
        holder.tvAvatarTaiXe.text = item.tenVietTat
        holder.tvTenTaiXe.text = item.hoTen
        holder.tvBienSoXe.text = "Xe máy • ${item.bienSoXe}"
        holder.tvTrangThaiTaiXe.text = item.trangThai
        holder.tvKhoangCachTaiXe.text = item.khoangCach

        when (item.trangThai) {
            "Online" -> {
                holder.tvTrangThaiTaiXe.setBackgroundColor(Color.parseColor("#DCFCE7"))
                holder.tvTrangThaiTaiXe.setTextColor(Color.parseColor("#15803D"))
            }
            "Đang lấy hàng" -> {
                holder.tvTrangThaiTaiXe.setBackgroundColor(Color.parseColor("#FEF9C3"))
                holder.tvTrangThaiTaiXe.setTextColor(Color.parseColor("#A16207"))
            }
            "Đang giao" -> {
                holder.tvTrangThaiTaiXe.setBackgroundColor(Color.parseColor("#DBEAFE"))
                holder.tvTrangThaiTaiXe.setTextColor(Color.parseColor("#1D4ED8"))
            }
            else -> {
                holder.tvTrangThaiTaiXe.setBackgroundColor(Color.parseColor("#F3F4F6"))
                holder.tvTrangThaiTaiXe.setTextColor(Color.parseColor("#6B7280"))
            }
        }
    }

    override fun getItemCount(): Int = danhSach.size

    fun capNhatDanhSach(danhSachMoi: List<TaiXeBanDoModel>) {
        danhSach.clear()
        danhSach.addAll(danhSachMoi)
        notifyDataSetChanged()
    }
}