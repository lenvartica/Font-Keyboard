package com.example.ime

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.SystemClock
import android.util.TypedValue
import android.view.View
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight, allocation-free overlay rendered directly inside the keyboard root FrameLayout.
 * Eliminates PopupWindow BadTokenException crashes while adding:
 * 1) Crisp floating key preview pop-up bubbles above the tapped key.
 * 2) Subtle joyful sparkle/dot particle bursts on keypresses.
 */
class KeyboardFxOverlay(context: Context) : View(context) {

    private class Particle {
        var active = false
        var x = 0f
        var y = 0f
        var vx = 0f
        var vy = 0f
        var radius = 0f
        var alpha = 0f
        var color = Color.CYAN
        var ageMs = 0f
        var lifeMs = 360f
        var isStar = false
    }

    private val maxParticles = 48
    private val particles = Array(maxParticles) { Particle() }
    private var nextParticleIndex = 0

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.2f)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val previewRect = RectF()

    private var previewVisible = false
    private var previewLabel = ""
    private var previewCenterX = 0f
    private var previewBottomY = 0f
    private var previewBgColor = 0xFF1E2430.toInt()
    private var previewBorderColor = 0xFF00E5C3.toInt()
    private var previewTextColor = Color.WHITE

    private var lastFrameMs = 0L
    private var accentColor = 0xFF00E5C3.toInt()
    private var secondaryColor = 0xFFFFB84D.toInt()

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun setThemeColors(accent: Int, bg: Int, text: Int) {
        accentColor = accent
        previewBgColor = bg
        previewBorderColor = accent
        previewTextColor = text
        secondaryColor = Color.argb(
            255,
            ((Color.red(accent) + 255) / 2).coerceIn(0, 255),
            ((Color.green(accent) + 200) / 2).coerceIn(0, 255),
            ((Color.blue(accent) + 120) / 2).coerceIn(0, 255),
        )
    }

    fun showKeyPreview(label: String, centerX: Float, topY: Float) {
        previewLabel = label
        previewCenterX = centerX
        previewBottomY = topY - dp(6f)
        previewVisible = true
        invalidate()
    }

    fun hideKeyPreview() {
        if (previewVisible) {
            previewVisible = false
            invalidate()
        }
    }

    fun emitBurst(x: Float, y: Float, count: Int = 6, bigCelebration: Boolean = false) {
        val now = SystemClock.uptimeMillis()
        if (lastFrameMs == 0L) lastFrameMs = now
        val safeCount = count.coerceIn(1, 14)
        for (i in 0 until safeCount) {
            val p = particles[nextParticleIndex]
            nextParticleIndex = (nextParticleIndex + 1) % maxParticles
            val angle = (Random.nextFloat() * Math.PI * 2.0)
            val baseSpeed = if (bigCelebration) dp(0.18f) else dp(0.11f)
            val speed = baseSpeed * (0.55f + Random.nextFloat() * 0.9f)
            p.active = true
            p.x = x
            p.y = y
            p.vx = (cos(angle) * speed).toFloat()
            p.vy = (sin(angle) * speed).toFloat() - dp(0.08f)
            p.radius = if (bigCelebration) dp(3.5f + Random.nextFloat() * 2.5f) else dp(2.2f + Random.nextFloat() * 1.8f)
            p.alpha = 1f
            p.color = when (i % 3) {
                0 -> accentColor
                1 -> secondaryColor
                else -> Color.WHITE
            }
            p.ageMs = 0f
            p.lifeMs = if (bigCelebration) 480f else 320f
            p.isStar = bigCelebration && i % 2 == 0
        }
        postInvalidateOnAnimation()
    }

    fun clearAll() {
        previewVisible = false
        particles.forEach { it.active = false }
        lastFrameMs = 0L
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val now = SystemClock.uptimeMillis()
        val dtMs = if (lastFrameMs == 0L) 16f else (now - lastFrameMs).coerceIn(1L, 48L).toFloat()
        lastFrameMs = now

        var anyActive = false
        for (p in particles) {
            if (!p.active) continue
            p.ageMs += dtMs
            if (p.ageMs >= p.lifeMs) {
                p.active = false
                continue
            }
            anyActive = true
            val progress = p.ageMs / p.lifeMs
            p.x += p.vx * dtMs
            p.y += p.vy * dtMs
            p.vy += dp(0.00045f) * dtMs // gentle gravity
            val a = ((1f - progress) * (1f - progress) * 235f).toInt().coerceIn(0, 255)
            paint.color = Color.argb(a, Color.red(p.color), Color.green(p.color), Color.blue(p.color))
            val r = p.radius * (1f - progress * 0.45f)
            if (p.isStar) {
                // Crisp 4-point diamond sparkle
                canvas.drawRect(p.x - r * 0.35f, p.y - r * 1.3f, p.x + r * 0.35f, p.y + r * 1.3f, paint)
                canvas.drawRect(p.x - r * 1.3f, p.y - r * 0.35f, p.x + r * 1.3f, p.y + r * 0.35f, paint)
            } else {
                canvas.drawCircle(p.x, p.y, r, paint)
            }
        }

        if (previewVisible && previewLabel.isNotEmpty()) {
            val bubbleW = dp(54f).coerceAtLeast(
                textPaint.apply { textSize = sp(26f) }.measureText(previewLabel) + dp(24f)
            )
            val bubbleH = dp(56f)
            val halfW = bubbleW / 2f
            val clampedCx = previewCenterX.coerceIn(halfW + dp(6f), (width - halfW - dp(6f)).coerceAtLeast(halfW + dp(6f)))
            val bottom = previewBottomY.coerceAtLeast(bubbleH + dp(4f))
            val top = (bottom - bubbleH).coerceAtLeast(dp(2f))
            previewRect.set(clampedCx - halfW, top, clampedCx + halfW, bottom)

            // Soft elevation shadow
            shadowPaint.color = Color.argb(85, 0, 0, 0)
            canvas.drawRoundRect(
                previewRect.left,
                previewRect.top + dp(3f),
                previewRect.right,
                previewRect.bottom + dp(3f),
                dp(14f),
                dp(14f),
                shadowPaint,
            )

            paint.color = Color.argb(248, Color.red(previewBgColor), Color.green(previewBgColor), Color.blue(previewBgColor))
            canvas.drawRoundRect(previewRect, dp(14f), dp(14f), paint)

            strokePaint.color = previewBorderColor
            canvas.drawRoundRect(previewRect, dp(14f), dp(14f), strokePaint)

            textPaint.color = previewTextColor
            textPaint.textSize = if (previewLabel.length > 2) sp(20f) else sp(27f)
            val baseline = previewRect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(previewLabel, previewRect.centerX(), baseline, textPaint)
        }

        if (anyActive) {
            postInvalidateOnAnimation()
        } else {
            lastFrameMs = 0L
        }
    }

    private fun dp(v: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, resources.displayMetrics)

    private fun sp(v: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, resources.displayMetrics)
}
