package com.ute.foodgo.admin

data class DieuPhoiDonModel(
    val maDon: String,          // Ví dụ: "#FG-1024"
    val tenQuan: String,        // Ví dụ: "Bún chả Hà Nội"
    val diaChiGiao: String,     // Ví dụ: "48 Cao Thắng, Hải Châu"
    val tongTien: String,       // Ví dụ: "85.000đ"
    var trangThaiDon: String,   // "Chờ điều phối", "Đang giao", "Hoàn tất"
    var taiXePhuTrach: String  // Ví dụ: "Chưa gán" hoặc "Lê Văn D (1.2 km)"
)