
package com.ute.foodgo.chuquan

data class MonAn(
    val maMon: String,
    var tenMon: String,
    var gia: Long,
    var danhMuc: String,
    var moTa: String = "",
    var anhUri: String = "",
    var conMon: Boolean = true
)
