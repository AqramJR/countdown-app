package com.seismic.countdown_app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import kotlin.math.max

/**
 * Card with a real frosted backdrop: it samples whatever sits behind it (the
 * animated background), blurs it and paints the result as glass, then draws its
 * children on top. That keeps the counter readable above the dots and water.
 */
class FrostedCard @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    /** The view painted behind the card, usually the background layer. */
    var source: View? = null

    /** Translucent colour laid over the blurred backdrop. */
    var tint: Int = Color.TRANSPARENT

    var strokeColor: Int = Color.TRANSPARENT

    /** Opaque base painted under the blurred backdrop (avoids dark halos). */
    var baseColor: Int = Color.BLACK

    var cornerRadiusPx: Float = 28f * resources.displayMetrics.density

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = resources.displayMetrics.density
    }
    private val clip = Path()

    private var blurred: Bitmap? = null
    private var dirty = true

    init {
        setWillNotDraw(false)
    }

    /** Call after the backdrop moved (a new tick, a scroll, a theme change). */
    fun invalidateFrost() {
        dirty = true
        invalidate()
    }

    override fun draw(canvas: Canvas) {
        if (width <= 0 || height <= 0) {
            super.draw(canvas)
            return
        }

        clip.reset()
        clip.addRoundRect(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            cornerRadiusPx,
            cornerRadiusPx,
            Path.Direction.CW,
        )

        canvas.save()
        canvas.clipPath(clip)
        ensureBlurred()?.let { bitmap ->
            canvas.drawBitmap(bitmap, null, Rect(0, 0, width, height), paint)
        }
        paint.color = tint
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        canvas.restore()

        super.draw(canvas)

        if (Color.alpha(strokeColor) != 0) {
            edge.color = strokeColor
            canvas.drawRoundRect(
                0f,
                0f,
                width.toFloat(),
                height.toFloat(),
                cornerRadiusPx,
                cornerRadiusPx,
                edge,
            )
        }
    }

    private fun ensureBlurred(): Bitmap? {
        val src = source ?: return null
        blurred?.let { if (!dirty) return it }

        val scale = 0.16f
        val smallWidth = max(1, (width * scale).toInt())
        val smallHeight = max(1, (height * scale).toInt())
        val previous = blurred
        val small = if (previous != null && previous.width == smallWidth && previous.height == smallHeight) {
            previous.eraseColor(baseColor)
            previous
        } else {
            previous?.recycle()
            Bitmap.createBitmap(smallWidth, smallHeight, Bitmap.Config.ARGB_8888).apply {
                eraseColor(baseColor)
            }
        }

        val target = Canvas(small)
        target.scale(scale, scale)

        // Draw the source into the card's own coordinate space so the frozen
        // pixels match whatever is currently behind the card.
        val cardLocation = IntArray(2)
        val sourceLocation = IntArray(2)
        getLocationInWindow(cardLocation)
        src.getLocationInWindow(sourceLocation)
        target.translate(
            (sourceLocation[0] - cardLocation[0]).toFloat(),
            (sourceLocation[1] - cardLocation[1]).toFloat(),
        )
        src.draw(target)

        blur(small, 3)

        blurred = small
        dirty = false
        return small
    }

    private fun blur(bitmap: Bitmap, radius: Int) {
        val width = bitmap.width
        val height = bitmap.height
        if (width < 2 || height < 2 || radius < 1) return

        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        boxPass(pixels, width, height, radius, horizontal = true)
        boxPass(pixels, width, height, radius, horizontal = false)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    private fun boxPass(pixels: IntArray, width: Int, height: Int, radius: Int, horizontal: Boolean) {
        val result = IntArray(pixels.size)
        val outer = if (horizontal) height else width
        val inner = if (horizontal) width else height
        val window = radius * 2 + 1

        for (line in 0 until outer) {
            var alpha = 0
            var red = 0
            var green = 0
            var blue = 0

            fun read(index: Int): Int {
                val safe = index.coerceIn(0, inner - 1)
                return if (horizontal) pixels[line * width + safe] else pixels[safe * width + line]
            }

            for (offset in -radius..radius) {
                val pixel = read(offset)
                alpha += (pixel ushr 24) and 0xFF
                red += (pixel shr 16) and 0xFF
                green += (pixel shr 8) and 0xFF
                blue += pixel and 0xFF
            }

            for (index in 0 until inner) {
                val mixed = ((alpha / window) shl 24) or
                    ((red / window) shl 16) or
                    ((green / window) shl 8) or
                    (blue / window)
                if (horizontal) result[line * width + index] = mixed
                else result[index * width + line] = mixed

                val entering = read(index + radius + 1)
                val leaving = read(index - radius)
                alpha += ((entering ushr 24) and 0xFF) - ((leaving ushr 24) and 0xFF)
                red += ((entering shr 16) and 0xFF) - ((leaving shr 16) and 0xFF)
                green += ((entering shr 8) and 0xFF) - ((leaving shr 8) and 0xFF)
                blue += (entering and 0xFF) - (leaving and 0xFF)
            }
        }

        System.arraycopy(result, 0, pixels, 0, pixels.size)
    }
}
