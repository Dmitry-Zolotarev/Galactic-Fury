package com.dimazed04.galactic_fury

import android.content.Context

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface

import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View


class CustomView(
    context: Context,
    attributeSet: AttributeSet
) : View(context, attributeSet) {
    var statsLabel: Paint = Paint()
    init {
        statsLabel.setColor(Color.RED)
        statsLabel.textAlign = Paint.Align.RIGHT
        statsLabel.textSize = 66f
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        render(canvas, player)
        canvas.drawText(stats, (W - 30).toFloat(), 100f, statsLabel)
        for(enemy in enemies) render(canvas, enemy)
        for(playerShot in playerShots) render(canvas, playerShot)
        for(enemyShot in enemyShots) render(canvas, enemyShot)
        for(hpbonus in HPbonuses) render(canvas, hpbonus)
        for(powerUP in PowerUPs) render(canvas, powerUP)

        if (isPaused) {
            val paint = Paint()
            paint.color = Color.argb(128, 50, 50, 50)
            canvas.drawRect(0f, 0f, W.toFloat(), H.toFloat(), paint)
            paint.color = Color.argb(255, 255, 50, 50)
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD_ITALIC)
            paint.textSize = 150f
            canvas.drawText("Pause", (W / 2).toFloat(), (H / 3).toFloat(), paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.color = Color.argb(255, 255, 100, 100)
            paint.textSize = 90f
            canvas.drawText("Tap to resume", (W / 2).toFloat(), H / 3 + 150f, paint)
        }
    }
    fun render(canvas: Canvas, e: Entity) {
        canvas.drawBitmap(img[e.Sprite]!!, e.X.toFloat(), e.Y.toFloat(), null)
    }
    override fun onTouchEvent(touch: MotionEvent): Boolean {
        val x: Int =  touch.getX().toInt()
        if(touch.getAction() == MotionEvent.ACTION_MOVE && x > 0 && x < W - img[5]!!.width) {
            player.X = x
        }
        else if(touch.getAction() == MotionEvent.ACTION_DOWN) {
            if(isPaused) (context as? MainActivity)?.resume()
            player.X = x
            shoot = true
        }
        else shoot = false
        return true
    }
}
