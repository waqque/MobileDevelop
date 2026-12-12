package com.example.coloredballsk

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import kotlin.math.hypot
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    ctx: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(ctx, attrs, defStyleAttr) {

    class Circle(
        var x: Float,
        var y: Float,
        val radius: Float,
        val color: Int
    ) {
        fun contains(px: Float, py: Float): Boolean {
            val dx = px - x
            val dy = py - y
            return dx * dx + dy * dy <= radius * radius
        }

        fun overlaps(other: Circle, minGap: Float = 20f): Boolean {
            return hypot(x - other.x, y - other.y) < (radius + other.radius + minGap)
        }
    }

    private var viewWidth = 0
    private var viewHeight = 0

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = Color.WHITE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val circles = mutableListOf<Circle>()
    private val pocketRect = RectF()
    private var targetColor: Int = Color.RED
    private var isGameOver = false

    private var draggedCircle: Circle? = null
    private var dragOffsetX = 0f
    private var dragOffsetY = 0f

    private val palette = listOf(
        Color.rgb(239, 83, 80),   // Red
        Color.rgb(66, 165, 245),  // Blue
        Color.rgb(255, 202, 40),  // Amber / Yellow
        Color.rgb(171, 71, 188),  // Purple
        Color.rgb(255, 112, 67),  // Deep Orange
        Color.rgb(38, 198, 218),  // Cyan
        Color.rgb(236, 64, 122)   // Pink
    )

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        viewWidth = w
        viewHeight = h
        if (w > 0 && h > 0 && circles.isEmpty() && !isGameOver) {
            initGame()
        } else if (w > 0 && h > 0) {
            updatePocketBounds()
        }
    }

    private fun updatePocketBounds() {
        val density = resources.displayMetrics.density
        val pocketWidth = (viewWidth * 0.48f).coerceIn(180f * density, 320f * density)
        val pocketHeight = 96f * density
        val bottomMargin = 64f * density
        val left = (viewWidth - pocketWidth) / 2f
        val top = viewHeight - bottomMargin - pocketHeight
        pocketRect.set(left, top, left + pocketWidth, top + pocketHeight)
    }

    fun initGame() {
        circles.clear()
        isGameOver = false
        draggedCircle = null
        updatePocketBounds()

        val density = resources.displayMetrics.density
        val radius = 36f * density
        val topSafeMargin = 80f * density + radius
        val sideMargin = 24f * density + radius
        val minY = topSafeMargin
        val maxY = (pocketRect.top - 40f * density - radius).coerceAtLeast(minY + 10f)
        val minX = sideMargin
        val maxX = (viewWidth - sideMargin).coerceAtLeast(minX + 10f)

        val colors = palette.shuffled().take(6)
        for (color in colors) {
            var placed = false
            for (attempt in 0 until 200) {
                val cx = Random.nextFloat() * (maxX - minX) + minX
                val cy = Random.nextFloat() * (maxY - minY) + minY
                val candidate = Circle(cx, cy, radius, color)
                if (circles.none { it.overlaps(candidate) }) {
                    circles.add(candidate)
                    placed = true
                    break
                }
            }
            if (!placed) {
                val cx = Random.nextFloat() * (maxX - minX) + minX
                val cy = Random.nextFloat() * (maxY - minY) + minY
                circles.add(Circle(cx, cy, radius, color))
            }
        }

        targetColor = circles.random().color
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density

        // Table background
        canvas.drawColor(Color.rgb(34, 120, 68))

        // Draw pocket ("луза")
        if (!isGameOver) {
            fillPaint.color = targetColor
            canvas.drawRoundRect(pocketRect, 20f * density, 20f * density, fillPaint)
            strokePaint.color = Color.WHITE
            strokePaint.strokeWidth = 4f * density
            canvas.drawRoundRect(pocketRect, 20f * density, 20f * density, strokePaint)

            textPaint.textSize = 18f * density
            textPaint.color = Color.WHITE
            val textY = pocketRect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText("ЛУЗА", pocketRect.centerX(), textY, textPaint)
        }

        // Draw circles
        for (circle in circles) {
            fillPaint.color = circle.color
            canvas.drawCircle(circle.x, circle.y, circle.radius, fillPaint)
            strokePaint.color = if (circle === draggedCircle) Color.YELLOW else Color.WHITE
            strokePaint.strokeWidth = (if (circle === draggedCircle) 4f else 2.5f) * density
            canvas.drawCircle(circle.x, circle.y, circle.radius, strokePaint)
        }

        // Draw remaining count or game over message
        if (isGameOver) {
            textPaint.textSize = 28f * density
            textPaint.color = Color.WHITE
            canvas.drawText(
                "Игра закончена!",
                viewWidth / 2f,
                viewHeight / 2f - 16f * density,
                textPaint
            )
            textPaint.textSize = 16f * density
            canvas.drawText(
                "Нажмите на экран, чтобы начать заново",
                viewWidth / 2f,
                viewHeight / 2f + 24f * density,
                textPaint
            )
        } else {
            textPaint.textSize = 16f * density
            textPaint.color = Color.WHITE
            canvas.drawText(
                "Осталось шаров: ${circles.size}",
                viewWidth / 2f,
                48f * density,
                textPaint
            )
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (isGameOver) {
            if (event.action == MotionEvent.ACTION_UP) {
                initGame()
            }
            return true
        }

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                val touched = circles.asReversed().firstOrNull { it.contains(event.x, event.y) }
                if (touched != null) {
                    draggedCircle = touched
                    dragOffsetX = touched.x - event.x
                    dragOffsetY = touched.y - event.y
                    // Bring dragged circle to the top
                    circles.remove(touched)
                    circles.add(touched)
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                draggedCircle?.let { circle ->
                    circle.x = (event.x + dragOffsetX).coerceIn(circle.radius, viewWidth - circle.radius)
                    circle.y = (event.y + dragOffsetY).coerceIn(circle.radius, viewHeight - circle.radius)
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                draggedCircle?.let { circle ->
                    if (pocketRect.contains(circle.x, circle.y) && circle.color == targetColor) {
                        circles.remove(circle)
                        if (circles.isEmpty()) {
                            isGameOver = true
                            Toast.makeText(context, "Игра закончена!", Toast.LENGTH_LONG).show()
                        } else {
                            targetColor = circles.random().color
                        }
                    }
                    draggedCircle = null
                    invalidate()
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
