package com.example.pressanddrag

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class BoxDrawingView(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var currentBox: Box? = null
    private val boxes = mutableListOf<Box>()
    private val boxPaint = Paint().apply {
        color = 0x22ff0000
    }
    private val backgroundPaint = Paint().apply {
        color = 0xfff8efe0.toInt()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val box = Box(PointF(event.x, event.y))
                currentBox = box
                boxes.add(box)
            }
            MotionEvent.ACTION_MOVE -> updateCurrentBox(event.x, event.y)
            MotionEvent.ACTION_UP -> {
                updateCurrentBox(event.x, event.y)
                currentBox = null
            }
            MotionEvent.ACTION_CANCEL -> currentBox = null
        }
        return true
    }

    private fun updateCurrentBox(x: Float, y: Float) {
        currentBox?.let { box ->
            box.end = PointF(x, y)
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawPaint(backgroundPaint)
        for (box in boxes) {
            canvas.drawRect(box.left, box.top, box.right, box.bottom, boxPaint)
        }
    }
}
