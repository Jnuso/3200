package com.example.pressanddrag

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PointF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

private const val MAX_SHAPES = 3

class BoxDrawingView(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var currentBox: Box? = null
    private val boxes = mutableListOf<Box>()
    private val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x22ff0000
    }
    private val backgroundPaint = Paint().apply {
        color = 0xfff8efe0.toInt()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (boxes.size < MAX_SHAPES) {
                    currentBox = Box(PointF(event.x, event.y))
                }
            }
            MotionEvent.ACTION_MOVE -> updateCurrentBox(event.x, event.y)
            MotionEvent.ACTION_UP -> {
                updateCurrentBox(event.x, event.y)
                currentBox?.let { box ->
                    if (box.width > 0f && box.height > 0f) {
                        boxes.add(box)
                    }
                }
                currentBox = null
            }
            MotionEvent.ACTION_CANCEL -> {
                currentBox = null
                invalidate()
            }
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
            drawShape(canvas, box)
        }
        currentBox?.let { drawShape(canvas, it) }
    }

    private fun drawShape(canvas: Canvas, box: Box) {
        val width = box.width
        val height = box.height
        val size = min(width, height)

        // Keep a corner of the shape's bounds at the start of the drag.
        val left = if (box.end.x < box.start.x) box.start.x - size else box.start.x
        val top = if (box.end.y < box.start.y) box.start.y - size else box.start.y
        val right = left + size
        val bottom = top + size

        if (width > height) {
            canvas.drawRect(left, top, right, bottom, boxPaint)
        } else {
            canvas.drawOval(left, top, right, bottom, boxPaint)
        }
    }
}
