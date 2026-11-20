package com.ute.foodgo.driver

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.ute.foodgo.R

/** Schematic streets for the demo, not GPS coordinates or a routing service. */
class BanDoMoPhongView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null,
) : View(context, attrs) {
    private val but = Paint(Paint.ANTI_ALIAS_FLAG)
    private val xanh = ContextCompat.getColor(context, R.color.tai_xe_xanh)
    private var buoc = BuocGiaoHang.DEN_QUAN
    private var diem = 0
    private var ghep = false

    fun hienThi(buoc: BuocGiaoHang, diem: Int, ghep: Boolean) {
        this.buoc = buoc
        this.diem = diem
        this.ghep = ghep
        contentDescription = context.getString(R.string.tai_xe_ban_do_mau)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return
        canvas.save()
        canvas.scale(width / 360f, height / 250f)
        canvas.drawColor(Color.rgb(241, 243, 244))
        but.style = Paint.Style.FILL
        for (x in listOf(12f, 108f, 198f, 288f)) {
            for (y in listOf(18f, 94f, 170f)) {
                but.color = if (x > 250) Color.rgb(224, 238, 229) else Color.rgb(230, 234, 235)
                canvas.drawRoundRect(RectF(x, y, x + 52, y + 40), 10f, 10f, but)
            }
        }
        but.color = Color.WHITE
        but.strokeWidth = 12f
        for (x in listOf(90f, 180f, 270f)) canvas.drawLine(x, 0f, x, 250f, but)
        for (y in listOf(75f, 150f, 210f)) canvas.drawLine(0f, y, 360f, y, but)
        but.color = Color.rgb(148, 157, 170)
        but.textSize = 9f
        canvas.drawText("Lê Duẩn", 107f, 67f, but)
        canvas.drawText("Nguyễn Văn Linh", 105f, 143f, but)
        canvas.drawText("Trần Phú", 205f, 203f, but)

        val tuyen = Path().apply {
            if (buoc == BuocGiaoHang.DEN_QUAN || buoc == BuocGiaoHang.LAY_HANG) {
                moveTo(45f, 210f); lineTo(90f, 210f); lineTo(90f, 75f); lineTo(180f, 75f)
            } else {
                moveTo(180f, 75f); lineTo(270f, 75f); lineTo(270f, 150f); lineTo(300f, 150f)
                if (ghep) { lineTo(270f, 150f); lineTo(270f, 210f); lineTo(230f, 210f) }
            }
        }
        but.style = Paint.Style.STROKE
        but.strokeJoin = Paint.Join.ROUND
        but.strokeCap = Paint.Cap.ROUND
        but.color = Color.WHITE
        but.strokeWidth = 9f
        canvas.drawPath(tuyen, but)
        but.color = xanh
        but.strokeWidth = 5f
        canvas.drawPath(tuyen, but)
        but.style = Paint.Style.FILL
        veMoc(canvas, 180f, 75f, Color.rgb(245, 158, 11), R.drawable.tai_xe_ic_don)
        veMoc(canvas, 300f, 150f, xanh, R.drawable.tai_xe_ic_nha)
        if (ghep) veMoc(canvas, 230f, 210f, xanh, R.drawable.tai_xe_ic_nha)
        val (x, y) = when (buoc) {
            BuocGiaoHang.DEN_QUAN -> 45f to 210f
            BuocGiaoHang.LAY_HANG -> 180f to 103f
            else -> if (diem == 0) 270f to 110f else 270f to 185f
        }
        veMoc(canvas, x, y, Color.WHITE, R.drawable.tai_xe_ic_xe, xanh)
        canvas.restore()
    }

    private fun veMoc(canvas: Canvas, x: Float, y: Float, mau: Int, icon: Int, mauIcon: Int = Color.WHITE) {
        but.color = mau
        canvas.drawCircle(x, y, 17f, but)
        ContextCompat.getDrawable(context, icon)?.mutate()?.apply {
            setTint(mauIcon)
            setBounds((x - 10).toInt(), (y - 10).toInt(), (x + 10).toInt(), (y + 10).toInt())
            draw(canvas)
        }
    }
}
