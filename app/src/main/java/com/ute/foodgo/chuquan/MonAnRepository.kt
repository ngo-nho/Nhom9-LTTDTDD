
package com.ute.foodgo.chuquan

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object MonAnRepository {

    private const val TEN_PREF = "foodgo_mon_an"
    private const val KHOA_DANH_SACH = "danh_sach"

    fun layDanhSach(context: Context): MutableList<MonAn> {
        val prefs = context.getSharedPreferences(
            TEN_PREF,
            Context.MODE_PRIVATE
        )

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

                MonAn(
                    maMon = item.getString("maMon"),
                    tenMon = item.getString("tenMon"),
                    gia = item.getLong("gia"),
                    danhMuc = item.getString("danhMuc"),
                    moTa = item.optString("moTa"),
                    anhUri = item.optString("anhUri"),
                    conMon = item.optBoolean("conMon", true)
                )
            }
        } catch (e: Exception) {
            taoDuLieuMau().also {
                luuDanhSach(context, it)
            }
        }
    }

    fun luuDanhSach(
        context: Context,
        danhSach: List<MonAn>
    ) {
        val mang = JSONArray()

        danhSach.forEach { mon ->
            mang.put(
                JSONObject().apply {
                    put("maMon", mon.maMon)
                    put("tenMon", mon.tenMon)
                    put("gia", mon.gia)
                    put("danhMuc", mon.danhMuc)
                    put("moTa", mon.moTa)
                    put("anhUri", mon.anhUri)
                    put("conMon", mon.conMon)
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

    fun themMon(
        context: Context,
        mon: MonAn
    ): Boolean {
        val danhSach = layDanhSach(context)

        if (danhSach.any { it.maMon == mon.maMon }) {
            return false
        }

        danhSach.add(mon)
        luuDanhSach(context, danhSach)

        return true
    }

    fun capNhatMon(
        context: Context,
        monMoi: MonAn
    ): Boolean {
        val danhSach = layDanhSach(context)
        val viTri = danhSach.indexOfFirst {
            it.maMon == monMoi.maMon
        }

        if (viTri == -1) return false

        danhSach[viTri] = monMoi
        luuDanhSach(context, danhSach)

        return true
    }

    fun xoaMon(
        context: Context,
        maMon: String
    ): Boolean {
        val danhSach = layDanhSach(context)
        val daXoa = danhSach.removeAll {
            it.maMon == maMon
        }

        if (daXoa) {
            luuDanhSach(context, danhSach)
        }

        return daXoa
    }

    fun capNhatTrangThai(
        context: Context,
        maMon: String,
        conMon: Boolean
    ): Boolean {
        val danhSach = layDanhSach(context)
        val mon = danhSach.find {
            it.maMon == maMon
        } ?: return false

        mon.conMon = conMon
        luuDanhSach(context, danhSach)

        return true
    }

    private fun taoDuLieuMau(): MutableList<MonAn> {
        return mutableListOf(
            MonAn(
                "MA001",
                "Cơm Tấm Sườn Nướng",
                45000,
                "Cơm",
                "Sườn nướng đậm vị, ăn kèm cơm tấm và đồ chua."
            ),
            MonAn(
                "MA002",
                "Phở Bò Gân",
                55000,
                "Phở",
                "Phở bò gân nóng hổi."
            ),
            MonAn(
                "MA003",
                "Bún Chả",
                50000,
                "Bún",
                "Bún chả truyền thống."
            ),
            MonAn(
                "MA004",
                "Trà Đào",
                25000,
                "Đồ uống",
                "Trà đào thanh mát.",
                conMon = false
            )
        )
    }
}
