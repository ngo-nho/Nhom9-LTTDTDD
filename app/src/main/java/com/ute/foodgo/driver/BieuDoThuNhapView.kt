package com.ute.foodgo.driver

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.ute.foodgo.R
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class BieuDoThuNhapView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val but = Paint(Paint.ANTI_ALIAS_FLAG)
    private var ngay = emptyList<LocalDate>()
    private var soTien = emptyList<Int>()
    private val xanh = ContextCompat.getColor(context, R.color.tai_xe_xanh)
    private val xanhNhat = ContextCompat.getColor(context, R.color.tai_xe_vien)
    private val chuPhu = ContextCompat.getColor(context, R.color.tai_xe_chu_phu)

    fun hienThi(cacNgay: List<LocalDate>, cacSoTien: List<Int>) {
        ngay = cacNgay.toList()
        soTien = cacSoTien.toList()
        val tien = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))
        val moTa = ngay.mapIndexed { i, d -> "${d.format(DateTimeFormatter.ofPattern("dd/MM"))}: ${tien.format(soTien.getOrElse(i) { 0 })}đ" }
        contentDescription = context.getString(R.string.tai_xe_bieu_do_mo_ta, moTa.joinToString("; "))
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (ngay.isEmpty() || soTien.size != ngay.size) return
        val matDo = resources.displayMetrics.density
        val oRong = width.toFloat() / ngay.size
        val day = height - 26 * matDo
        val vungCao = (day - 26 * matDo).coerceAtLeast(1f)
        val lonNhat = (soTien.maxOrNull() ?: 0).coerceAtLeast(1)
        but.textSize = 10 * resources.displayMetrics.scaledDensity
        but.textAlign = Paint.Align.CENTER
        ngay.forEachIndexed { i, d ->
            val tam = oRong * (i + .5f)
            val cao = vungCao * soTien[i] / lonNhat
            but.color = if (i == ngay.lastIndex) xanh else xanhNhat
            canvas.drawRoundRect(RectF(tam - oRong * .24f, day - cao, tam + oRong * .24f, day), 4 * matDo, 4 * matDo, but)
            but.color = chuPhu
            canvas.drawText("${soTien[i] / 1000}k", tam, (day - cao - 8 * matDo).coerceAtLeast(12 * matDo), but)
            but.color = if (i == ngay.lastIndex) xanh else chuPhu
            val thu = if (d.dayOfWeek.value == 7) "CN" else "T${d.dayOfWeek.value + 1}"
            canvas.drawText(thu, tam, height - 5 * matDo, but)
        }
    }
}
