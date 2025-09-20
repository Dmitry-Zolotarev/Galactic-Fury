package com.dimazed04.galactic_fury
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class MenuView(
    context: Context,
    attributeSet: AttributeSet
) : View(context, attributeSet) {
    var label: Paint = Paint()
    init {
        label.setColor(Color.WHITE)
        label.textAlign = Paint.Align.CENTER
        label.textSize = 80f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawText(record.toString(), (W / 2).toFloat(), 80f, label)
    }

}