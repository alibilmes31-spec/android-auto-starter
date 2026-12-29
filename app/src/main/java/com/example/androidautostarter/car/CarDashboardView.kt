package com.example.androidautostarter.car

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.os.SystemClock
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.example.androidautostarter.data.Focus3Repository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Shared Ford Focus 3 automotive info surface rendered inside BOTH the phone
 * live preview and the Android Auto Presentation (VirtualDisplay).
 */
class CarDashboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var interactiveTouchEnabled: Boolean = false

    private var offsetX = 0f
    private var offsetY = 0f
    private var zoomScale = 1f
    private var isNightMode = true
    private var panModeActive = false
    private var slideIndex = 0
    private val visibleInsets = Rect()

    private var rippleX = 0f
    private var rippleY = 0f
    private var rippleStartMs = 0L
    private var flingVelocityX = 0f
    private var flingVelocityY = 0f
    private var lastFrameMs = 0L

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = 1.5f }
    private val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val cardRect = RectF()

    private val clockTick = object : Runnable {
        override fun run() {
            invalidate()
            postDelayed(this, 1000L)
        }
    }

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                if (!interactiveTouchEnabled) return false
                handleScale(detector.focusX, detector.focusY, detector.scaleFactor)
                return true
            }
        }
    )

    private val gestureDetector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = interactiveTouchEnabled

            override fun onSingleTapUp(e: MotionEvent): Boolean {
                if (!interactiveTouchEnabled) return false
                handleClick(e.x, e.y)
                return true
            }

            override fun onScroll(
                e1: MotionEvent?,
                e2: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                if (!interactiveTouchEnabled) return false
                handleScroll(distanceX, distanceY)
                return true
            }

            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                if (!interactiveTouchEnabled) return false
                handleFling(velocityX, velocityY)
                return true
            }
        }
    )

    init {
        isClickable = true
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        post(clockTick)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(clockTick)
        super.onDetachedFromWindow()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!interactiveTouchEnabled) return super.onTouchEvent(event)
        parent?.requestDisallowInterceptTouchEvent(true)
        var handled = scaleDetector.onTouchEvent(event)
        if (!scaleDetector.isInProgress) {
            handled = gestureDetector.onTouchEvent(event) || handled
        }
        if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
            parent?.requestDisallowInterceptTouchEvent(false)
        }
        return handled || true
    }

    fun nextSlide() {
        slideIndex = (slideIndex + 1) % Focus3Repository.carSlides.size
        invalidate()
    }

    fun previousSlide() {
        val total = Focus3Repository.carSlides.size
        slideIndex = (slideIndex - 1 + total) % total
        invalidate()
    }

    fun setNightMode(night: Boolean) {
        isNightMode = night
        invalidate()
    }

    fun isNightModeEnabled(): Boolean = isNightMode

    fun setPanMode(enabled: Boolean) {
        panModeActive = enabled
        invalidate()
    }

    fun setVisibleInsets(left: Int, top: Int, right: Int, bottom: Int) {
        visibleInsets.set(left, top, right, bottom)
        invalidate()
    }

    fun handleClick(x: Float, y: Float) {
        rippleX = x
        rippleY = y
        rippleStartMs = SystemClock.uptimeMillis()
        // Tapping left half goes to previous slide, right half goes to next slide.
        if (width > 0) {
            if (x < width / 2f) previousSlide() else nextSlide()
        }
        invalidate()
    }

    fun handleScroll(distanceX: Float, distanceY: Float) {
        flingVelocityX = 0f
        flingVelocityY = 0f
        offsetX = (offsetX - distanceX).coerceIn(-600f, 600f)
        offsetY = (offsetY - distanceY).coerceIn(-350f, 350f)
        invalidate()
    }

    fun handleFling(velocityX: Float, velocityY: Float) {
        flingVelocityX = velocityX.coerceIn(-2200f, 2200f)
        flingVelocityY = velocityY.coerceIn(-2200f, 2200f)
        lastFrameMs = SystemClock.uptimeMillis()
        invalidate()
    }

    fun handleScale(focusX: Float, focusY: Float, scaleFactor: Float) {
        if (!scaleFactor.isFinite() || scaleFactor <= 0f) return
        zoomScale = (zoomScale * scaleFactor).coerceIn(0.7f, 1.8f)
        invalidate()
    }

    fun resetView() {
        offsetX = 0f
        offsetY = 0f
        zoomScale = 1f
        flingVelocityX = 0f
        flingVelocityY = 0f
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val now = SystemClock.uptimeMillis()
        var needsNextFrame = false

        if (lastFrameMs > 0L && (kotlin.math.abs(flingVelocityX) > 20f || kotlin.math.abs(flingVelocityY) > 20f)) {
            val dt = ((now - lastFrameMs).coerceIn(1L, 48L)) / 1000f
            offsetX = (offsetX + flingVelocityX * dt * 0.2f).coerceIn(-600f, 600f)
            offsetY = (offsetY + flingVelocityY * dt * 0.2f).coerceIn(-350f, 350f)
            flingVelocityX *= 0.88f
            flingVelocityY *= 0.88f
            needsNextFrame = true
        }
        lastFrameMs = now

        val bgColor = if (isNightMode) Color.parseColor("#08101F") else Color.parseColor("#E6EEF8")
        val gridColor = if (isNightMode) Color.parseColor("#13203A") else Color.parseColor("#CBD5E1")
        val cardColor = if (isNightMode) Color.parseColor("#E6111B30") else Color.parseColor("#F2FFFFFF")
        val borderColor = if (isNightMode) Color.parseColor("#2A4472") else Color.parseColor("#93C5FD")
        val fordBlue = if (isNightMode) Color.parseColor("#38BDF8") else Color.parseColor("#003478")
        val primaryText = if (isNightMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val secondaryText = if (isNightMode) Color.parseColor("#CBD5E1") else Color.parseColor("#334155")
        val mutedText = if (isNightMode) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")

        bgPaint.color = bgColor
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // Subtle automotive blueprint grid
        gridPaint.color = gridColor
        val step = 48f
        var gx = 0f
        while (gx < w) {
            canvas.drawLine(gx, 0f, gx, h, gridPaint)
            gx += step
        }
        var gy = 0f
        while (gy < h) {
            canvas.drawLine(0f, gy, w, gy, gridPaint)
            gy += step
        }

        val safeLeft = visibleInsets.left.toFloat()
        val safeTop = visibleInsets.top.toFloat()
        val safeW = (w - visibleInsets.left - visibleInsets.right).coerceAtLeast(240f)
        val safeH = (h - visibleInsets.top - visibleInsets.bottom).coerceAtLeast(160f)
        val s = (safeW / 760f).coerceIn(0.60f, 1.35f)

        val (slideTitle, lines) = Focus3Repository.carSlides[slideIndex]

        canvas.save()
        canvas.translate(safeLeft + safeW / 2f + offsetX, safeTop + safeH / 2f + offsetY)
        canvas.scale(zoomScale, zoomScale)

        val cw = (safeW * 0.90f).coerceAtMost(760f * s)
        val ch = (safeH * 0.84f).coerceAtMost(310f * s)
        cardRect.set(-cw / 2f, -ch / 2f, cw / 2f, ch / 2f)

        cardPaint.color = cardColor
        canvas.drawRoundRect(cardRect, 22f * s, 22f * s, cardPaint)
        strokePaint.color = borderColor
        strokePaint.strokeWidth = 2.5f * s
        canvas.drawRoundRect(cardRect, 22f * s, 22f * s, strokePaint)

        // Top Ford Focus accent bar
        val accentBar = RectF(-cw / 2f + 24f * s, -ch / 2f + 22f * s, -cw / 2f + 120f * s, -ch / 2f + 27f * s)
        cardPaint.color = fordBlue
        canvas.drawRoundRect(accentBar, 4f * s, 4f * s, cardPaint)

        // Slide counter + clock
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = mutedText
        textPaint.textSize = 16f * s
        val clockStr = timeFormat.format(Date())
        val counterStr = "${slideIndex + 1}/${Focus3Repository.carSlides.size}  •  $clockStr" +
            if (panModeActive) "  •  PAN" else ""
        canvas.drawText(counterStr, cw / 2f - 24f * s, -ch / 2f + 36f * s, textPaint)

        // Title
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = fordBlue
        textPaint.textSize = 27f * s
        textPaint.isFakeBoldText = true
        canvas.drawText(slideTitle, -cw / 2f + 24f * s, -ch / 2f + 72f * s, textPaint)
        textPaint.isFakeBoldText = false

        // Divider
        gridPaint.color = borderColor
        canvas.drawLine(-cw / 2f + 24f * s, -ch / 2f + 88f * s, cw / 2f - 24f * s, -ch / 2f + 88f * s, gridPaint)

        // Detail rows
        textPaint.textSize = 20f * s
        var rowY = -ch / 2f + 126f * s
        val rowGap = ((ch - 140f * s) / lines.size.coerceAtLeast(1)).coerceIn(32f * s, 50f * s)
        lines.forEachIndexed { idx, line ->
            textPaint.color = if (idx == 0) primaryText else secondaryText
            canvas.drawText("•  $line", -cw / 2f + 26f * s, rowY, textPaint)
            rowY += rowGap
        }

        // Slide dots at bottom
        val totalDots = Focus3Repository.carSlides.size
        val dotGap = 18f * s
        val startDotX = -((totalDots - 1) * dotGap) / 2f
        val dotY = ch / 2f - 20f * s
        for (i in 0 until totalDots) {
            cardPaint.color = if (i == slideIndex) fordBlue else gridColor
            val r = if (i == slideIndex) 6f * s else 4f * s
            canvas.drawCircle(startDotX + i * dotGap, dotY, r, cardPaint)
        }

        canvas.restore()

        // Tap ripple
        val rippleElapsed = now - rippleStartMs
        if (rippleStartMs > 0L && rippleElapsed in 0L..450L) {
            val t = rippleElapsed / 450f
            strokePaint.strokeWidth = 3.5f * (1f - t) + 1f
            strokePaint.color = Color.argb(((1f - t) * 200f).toInt(), 56, 189, 248)
            canvas.drawCircle(rippleX, rippleY, 14f + t * 64f, strokePaint)
            needsNextFrame = true
        }

        if (needsNextFrame) {
            postInvalidateOnAnimation()
        }
    }
}
