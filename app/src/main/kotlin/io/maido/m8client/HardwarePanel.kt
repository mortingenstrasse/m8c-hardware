package io.maido.m8client

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import kotlin.math.min
import kotlin.math.roundToInt

/** Portrait M8-style control surface. Each entire labeled cell is a multi-touch key. */
internal class HardwarePanel(context: Context, display: View) : ViewGroup(context) {
    private val screen = FrameLayout(context).apply {
        id = R.id.screen
        setBackgroundColor(Color.BLACK)
        addView(display, FrameLayout.LayoutParams(-1, -1))
    }
    private data class Position(val col: Int, val row: Int, val key: View)
    private val keys = listOf(
        Position(1, 0, key(R.id.up, "▲", "UP")),
        Position(3, 0, key(R.id.option, "", "OPT")),
        Position(4, 0, key(R.id.edit, "", "EDIT")),
        Position(0, 1, key(R.id.left, "◀", "LEFT")),
        Position(1, 1, key(R.id.down, "▼", "DOWN")),
        Position(2, 1, key(R.id.right, "▶", "RIGHT")),
        Position(3, 2, key(R.id.shift, "", "SHIFT")),
        Position(4, 2, key(R.id.play, "", "PLAY"))
    )
    private var displayHeight = 0
    private var cell = 0
    private var panelTop = 0
    private var panelLeft = 0

    init {
        id = R.id.main
        setBackgroundColor(Color.rgb(11, 12, 14))
        isMotionEventSplittingEnabled = true
        addView(screen)
        keys.forEach { addView(it.key) }
    }

    private fun key(id: Int, glyph: String, label: String) = HardwareKey(context, glyph, label).apply {
        this.id = id
        contentDescription = label
        isClickable = true
        isFocusable = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        val margin = (8 * resources.displayMetrics.density).roundToInt()
        // Preserve the full 4:3 display, but always reserve space for three key rows.
        displayHeight = min((w * .75f).roundToInt(), (h * .52f).roundToInt())
        cell = min((w - 2 * margin) / 5, (h - displayHeight - 2 * margin) / 3).coerceAtLeast(1)
        val displayWidth = min(w, (displayHeight * 4f / 3f).roundToInt())
        screen.measure(exact(displayWidth), exact(displayHeight))
        keys.forEach { it.key.measure(exact(cell), exact(cell)) }
        panelLeft = (w - cell * 5) / 2
        panelTop = displayHeight + (h - displayHeight - cell * 3) / 2
        setMeasuredDimension(w, h)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val screenLeft = (width - screen.measuredWidth) / 2
        screen.layout(screenLeft, 0, screenLeft + screen.measuredWidth, displayHeight)
        keys.forEach { p ->
            val x = panelLeft + p.col * cell
            val y = panelTop + p.row * cell
            p.key.layout(x, y, x + cell, y + cell)
        }
    }

    private fun exact(size: Int) = MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY)

    private class HardwareKey(context: Context, private val glyph: String, private val label: String) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val cap = RectF()

        override fun drawableStateChanged() {
            super.drawableStateChanged()
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            val size = min(width, height).toFloat()
            val pad = size * .075f
            val capBottom = size * .77f
            val radius = size * .09f
            cap.set(pad, pad + size * .035f, size - pad, capBottom)
            paint.color = Color.rgb(2, 3, 4)
            canvas.drawRoundRect(cap, radius, radius, paint)
            cap.offset(0f, if (isPressed) 0f else -size * .025f)
            paint.color = if (isPressed) Color.rgb(148, 226, 228) else Color.rgb(42, 44, 48)
            canvas.drawRoundRect(cap, radius, radius, paint)
            paint.color = if (isPressed) Color.rgb(205, 255, 255) else Color.rgb(78, 81, 86)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = size * .012f
            canvas.drawRoundRect(cap, radius, radius, paint)
            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            paint.color = if (isPressed) Color.rgb(12, 32, 34) else Color.rgb(201, 204, 209)
            paint.textSize = size * .30f
            canvas.drawText(glyph, size / 2, cap.centerY() - (paint.ascent() + paint.descent()) / 2, paint)
            paint.color = Color.rgb(210, 212, 214)
            paint.textSize = size * .135f
            canvas.drawText(label, size / 2, size * .91f, paint)
        }
    }
}
