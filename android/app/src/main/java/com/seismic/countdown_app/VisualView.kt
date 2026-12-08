package com.seismic.countdown_app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import com.seismic.countdown_app.data.Palette
import com.seismic.countdown_app.data.ThemeId
import com.seismic.countdown_app.util.Fill
import com.seismic.countdown_app.util.VisualId
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Full-screen layer behind the counter that fills up as the countdown runs
 * down to zero (dots / bars / ring / sparkles / water).
 *
 * Marks are counted exactly — one per chosen unit. Crisp dots are drawn up to
 * [MARK_LIMIT]; beyond that (seconds over a year!) the layer switches to a
 * dense dot field so millions of marks stay smooth.
 */
class VisualView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private var visual: VisualId = VisualId.DOTS
    private var fill: Fill = Fill(0, 0, 0f)
    private var palette: Palette = Palette.of(ThemeId.MIDNIGHT)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rect = RectF()

    private val density = resources.displayMetrics.density
    private fun dp(value: Int): Float = value * density

    private var layer: Bitmap? = null
    private var cacheKey = ""
    private var cachedFilled = 0L
    private var points: FloatArray = FloatArray(0)

    fun update(visual: VisualId, fill: Fill, palette: Palette) {
        val themeChanged = palette.text != this.palette.text
        this.visual = visual
        this.fill = fill
        this.palette = palette
        if (themeChanged) cacheKey = ""
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cacheKey = ""
        layer?.recycle()
        layer = null
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0 || visual == VisualId.OFF) return

        when (visual) {
            VisualId.DOTS, VisualId.SPARKLE -> drawMarks(canvas)
            VisualId.BARS -> drawBars(canvas)
            VisualId.RING -> drawRing(canvas)
            VisualId.WATER -> drawWater(canvas)
            VisualId.OFF -> Unit
        }
    }

    // ------------------------------------------------------------- dot marks

    private val markLimit = 60_000

    private fun drawMarks(canvas: Canvas) {
        if (fill.total > markLimit) {
            drawField(canvas)
            return
        }

        val key = "${visual.key}|${fill.total}|${palette.text}"
        val bitmap = layer ?: Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
            layer = it
            cacheKey = ""
        }

        if (cacheKey != key || fill.filled < cachedFilled) {
            bitmap.eraseColor(Color.TRANSPARENT)
            points = buildPoints()
            val target = android.graphics.Canvas(bitmap)
            paintParts(target, 0, fill.total.toInt(), alphaColor(palette.text, 0x17))
            paintParts(target, 0, fill.filled.toInt(), palette.accent)
            cacheKey = key
            cachedFilled = fill.filled
        } else if (fill.filled > cachedFilled) {
            val target = android.graphics.Canvas(bitmap)
            paintParts(target, cachedFilled.toInt(), fill.filled.toInt(), palette.accent2)
            cachedFilled = fill.filled
        }

        canvas.drawBitmap(bitmap, 0f, 0f, null)
    }

    private fun buildPoints(): FloatArray {
        val count = fill.total.toInt()
        val result = FloatArray(count * 3)

        if (visual == VisualId.SPARKLE) {
            for (index in 0 until count) {
                result[index * 3] = hash(index * 2L + 1) * width
                result[index * 3 + 1] = hash(index * 2L + 2) * height
                result[index * 3 + 2] = dp(1) + hash(index + 7L) * dp(2)
            }
            return result
        }

        val gap = min(width * 0.013f, dp(7))
        val pad = dp(14).toFloat()
        val availW = max(dp(40).toFloat(), width - pad * 2)
        val availH = max(dp(40).toFloat(), height - pad * 2)

        var cols = count.coerceAtLeast(1)
        for (candidate in 1..count) {
            val cellSize = (availW - (candidate - 1) * gap) / candidate
            val rows = ceil(count.toDouble() / candidate).toInt()
            val totalH = rows * cellSize + (rows - 1) * gap
            if (cellSize > 0 && totalH <= availH) {
                cols = candidate
                break
            }
        }

        val cellSize = (availW - (cols - 1) * gap) / cols
        val rows = ceil(count.toDouble() / cols).toInt()
        val gridH = rows * cellSize + (rows - 1) * gap
        val left = (width - (cols * cellSize + (cols - 1) * gap)) / 2f
        val top = (height - gridH) / 2f
        val radius = max(dp(1) * 0.6f, cellSize * 0.42f)

        for (index in 0 until count) {
            val col = index % cols
            val row = index / cols
            result[index * 3] = left + col * (cellSize + gap) + cellSize / 2
            result[index * 3 + 1] = top + row * (cellSize + gap) + cellSize / 2
            result[index * 3 + 2] = radius
        }
        return result
    }

    private fun paintParts(target: Canvas, from: Int, to: Int, color: Int) {
        if (to <= from) return
        paint.color = color
        val end = min(to, points.size / 3)
        for (index in from until end) {
            target.drawCircle(points[index * 3], points[index * 3 + 1], points[index * 3 + 2], paint)
        }
    }

    // ----------------------------------------------------------- dense field

    private fun drawField(canvas: Canvas) {
        val cell = dp(4).toFloat()
        val cols = ceil(width / cell).toInt()
        val rows = ceil(height / cell).toInt()
        val ratio = fill.ratio.coerceIn(0f, 1f)
        val size = cell - dp(1)

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val seed = row.toLong() * cols + col
                val level = hash(seed)
                if (level >= ratio) continue
                val tint = hash(seed * 7 + 3)
                paint.color = if (tint > 0.5f) palette.accent else palette.accent2
                paint.alpha = (90 + (ratio - level) / max(0.0001f, ratio) * 165).toInt().coerceIn(0, 255)
                canvas.drawRect(col * cell, row * cell, col * cell + size, row * cell + size, paint)
            }
        }
        paint.alpha = 255

        // Fresh marks on top make the movement visible every tick.
        val fresh = min(12L, fill.filled)
        for (index in 0 until fresh) {
            val seed = fill.filled * 31 + index
            paint.color = if (index == 0L) Color.WHITE else palette.accent2
            canvas.drawCircle(
                hash(seed) * width,
                hash(seed + 1) * height,
                if (index == 0L) dp(3) else dp(2),
                paint,
            )
        }
    }

    // ------------------------------------------------------------------ bars

    private fun drawBars(canvas: Canvas) {
        val pad = dp(10).toFloat()
        if (fill.total <= 120) {
            val count = fill.total.toInt().coerceAtLeast(1)
            val gap = dp(3).toFloat()
            val rowHeight = (height - pad * 2 - gap * (count - 1)) / count
            if (rowHeight <= 0f) return

            for (index in 0 until count) {
                // First mark sits at the bottom of the screen.
                val bottom = height - pad - index * (rowHeight + gap)
                paint.color = if (index < fill.filled) {
                    lerpColor(palette.accent, palette.accent2, index.toFloat() / max(1, count - 1))
                } else {
                    alphaColor(palette.text, 0x14)
                }
                rect.set(pad, bottom - rowHeight, width - pad, bottom)
                canvas.drawRoundRect(rect, dp(6).toFloat(), dp(6).toFloat(), paint)
            }
            return
        }

        val usable = height - pad * 2
        val litHeight = usable * fill.ratio.coerceIn(0f, 1f)
        val dim = alphaColor(palette.text, 0x10)
        paint.color = dim
        var y = pad
        while (y < height - pad) {
            canvas.drawRect(pad, y, width - pad, y + dp(3), paint)
            y += dp(6)
        }

        if (litHeight > 0f) {
            paint.shader = LinearGradient(
                0f,
                height - pad,
                0f,
                height - pad - litHeight,
                palette.accent,
                palette.accent2,
                Shader.TileMode.CLAMP,
            )
            canvas.drawRect(pad, height - pad - litHeight, width - pad, height - pad, paint)
            paint.shader = null

            paint.color = alphaColor(palette.text, 0x30)
            y = pad
            while (y < height - pad) {
                canvas.drawRect(pad, y, width - pad, y + dp(1), paint)
                y += dp(6)
            }
        }
    }

    // ------------------------------------------------------------------ ring

    private fun drawRing(canvas: Canvas) {
        val size = min(width, height).toFloat()
        val stroke = dp(4).toFloat()
        val radius = size * 0.4f - stroke
        val box = RectF(
            width / 2f - radius,
            height / 2f - radius,
            width / 2f + radius,
            height / 2f + radius,
        )

        paint.shader = null
        paint.alpha = 255
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = palette.stroke
        canvas.drawCircle(width / 2f, height / 2f, radius, paint)

        paint.color = palette.accent
        canvas.drawArc(box, -90f, 360f * fill.ratio.coerceIn(0f, 1f), false, paint)
        paint.style = Paint.Style.FILL
    }

    // ----------------------------------------------------------------- water

    private fun drawWater(canvas: Canvas) {
        val ratio = fill.ratio.coerceIn(0f, 1f)
        val level = height * (1f - ratio)
        val amplitude = dp(10).toFloat()
        val half = width / 2f

        path.reset()
        path.moveTo(0f, level)
        path.quadTo(half / 2f, level - amplitude, half, level)
        path.quadTo(half * 1.5f, level + amplitude, width.toFloat(), level)
        path.lineTo(width.toFloat(), height.toFloat())
        path.lineTo(0f, height.toFloat())
        path.close()

        paint.alpha = 255
        paint.shader = LinearGradient(
            0f,
            level,
            0f,
            height.toFloat(),
            alphaColor(palette.accent, 0x73),
            alphaColor(palette.accent, 0xD9),
            Shader.TileMode.CLAMP,
        )
        canvas.drawPath(path, paint)
        paint.shader = null
    }

    // ---------------------------------------------------------------- helpers

    /** Deterministic pseudo-random in [0, 1). */
    private fun hash(value: Long): Float {
        var x = value * -7046029254386353131L
        x = x xor (x ushr 33)
        x *= -4658895280553007687L
        x = x xor (x ushr 29)
        x *= -7723592293110705685L
        x = x xor (x ushr 32)
        return ((x ushr 11).toDouble() / (1L shl 53).toDouble()).toFloat()
    }

    private fun alphaColor(color: Int, alpha: Int): Int =
        Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

    private fun lerpColor(from: Int, to: Int, amount: Float): Int {
        val t = amount.coerceIn(0f, 1f)
        val r = Color.red(from) + ((Color.red(to) - Color.red(from)) * t).toInt()
        val g = Color.green(from) + ((Color.green(to) - Color.green(from)) * t).toInt()
        val b = Color.blue(from) + ((Color.blue(to) - Color.blue(from)) * t).toInt()
        return Color.rgb(r, g, b)
    }
}
