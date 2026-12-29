package com.example.androidautostarter.car

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.os.SystemClock
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared automotive surface rendered inside BOTH the phone live preview
 * and the real Android Auto Presentation (VirtualDisplay).
 */
class CarDashboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var interactiveTouchEnabled: Boolean = false
    var onTelemetryChanged: ((String) -> Unit)? = null

    private var offsetX = 0f
    private var offsetY = 0f
    private var zoomScale = 1f
    private var isNightMode = true
    private var panModeActive = false
    private var statusMessage = "Dokunma, kaydırma ve yakınlaştırma aktif"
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
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val routePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        pathEffect = DashPathEffect(floatArrayOf(18f, 12f), 0f)
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val routePath = Path()
    private val markerPath = Path()
    private val hudRect = RectF()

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

    fun setNightMode(night: Boolean) {
        isNightMode = night
        statusMessage = if (night) "Gece teması aktif" else "Gündüz teması aktif"
        invalidate()
    }

    fun isNightModeEnabled(): Boolean = isNightMode

    fun setPanMode(enabled: Boolean) {
        panModeActive = enabled
        statusMessage = if (enabled) {
            "Pan modu açık: sürükleyin / yakınlaştırın"
        } else {
            "Dokunma, kaydırma ve yakınlaştırma aktif"
        }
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
        statusMessage = String.format(Locale.US, "Dokunma: (%.0f, %.0f)", x, y)
        emitTelemetry()
        invalidate()
    }

    fun handleScroll(distanceX: Float, distanceY: Float) {
        flingVelocityX = 0f
        flingVelocityY = 0f
        offsetX = (offsetX - distanceX).coerceIn(-1200f, 1200f)
        offsetY = (offsetY - distanceY).coerceIn(-1200f, 1200f)
        statusMessage = String.format(Locale.US, "Kaydırma: dx=%.0f dy=%.0f", distanceX, distanceY)
        emitTelemetry()
        invalidate()
    }

    fun handleFling(velocityX: Float, velocityY: Float) {
        flingVelocityX = velocityX.coerceIn(-2400f, 2400f)
        flingVelocityY = velocityY.coerceIn(-2400f, 2400f)
        lastFrameMs = SystemClock.uptimeMillis()
        statusMessage = String.format(Locale.US, "Fling: vx=%.0f vy=%.0f", velocityX, velocityY)
        emitTelemetry()
        invalidate()
    }

    fun handleScale(focusX: Float, focusY: Float, scaleFactor: Float) {
        if (!scaleFactor.isFinite() || scaleFactor <= 0f) return
        zoomScale = (zoomScale * scaleFactor).coerceIn(0.55f, 2.6f)
        statusMessage = String.format(Locale.US, "Yakınlaştırma: %.2fx (%.0f, %.0f)", zoomScale, focusX, focusY)
        emitTelemetry()
        invalidate()
    }

    fun resetView() {
        offsetX = 0f
        offsetY = 0f
        zoomScale = 1f
        flingVelocityX = 0f
        flingVelocityY = 0f
        statusMessage = "Görünüm sıfırlandı"
        emitTelemetry()
        invalidate()
    }

    private fun emitTelemetry() {
        onTelemetryChanged?.invoke(
            String.format(
                Locale.US,
                "offset=(%.0f, %.0f)  zoom=%.2fx",
                offsetX,
                offsetY,
                zoomScale
            )
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val now = SystemClock.uptimeMillis()
        var needsNextFrame = false

        // Smooth fling deceleration
        if (lastFrameMs > 0L && (kotlin.math.abs(flingVelocityX) > 20f || kotlin.math.abs(flingVelocityY) > 20f)) {
            val dt = ((now - lastFrameMs).coerceIn(1L, 48L)) / 1000f
            offsetX = (offsetX + flingVelocityX * dt * 0.25f).coerceIn(-1200f, 1200f)
            offsetY = (offsetY + flingVelocityY * dt * 0.25f).coerceIn(-1200f, 1200f)
            flingVelocityX *= 0.90f
            flingVelocityY *= 0.90f
            needsNextFrame = true
        }
        lastFrameMs = now

        // Theme colors
        val bgColor = if (isNightMode) Color.parseColor("#0B1120") else Color.parseColor("#E8EFF7")
        val gridColor = if (isNightMode) Color.parseColor("#17223B") else Color.parseColor("#CBD5E1")
        val roadColor = if (isNightMode) Color.parseColor("#24344D") else Color.parseColor("#FFFFFF")
        val accentColor = if (isNightMode) Color.parseColor("#38BDF8") else Color.parseColor("#0284C7")
        val routeColor = if (isNightMode) Color.parseColor("#10B981") else Color.parseColor("#059669")
        val hudBg = if (isNightMode) Color.parseColor("#CC131C31") else Color.parseColor("#E6FFFFFF")
        val textPrimary = if (isNightMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val textSecondary = if (isNightMode) Color.parseColor("#94A3B8") else Color.parseColor("#475569")

        bgPaint.color = bgColor
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val centerX = (visibleInsets.left + (w - visibleInsets.right)) / 2f
        val centerY = (visibleInsets.top + (h - visibleInsets.bottom)) / 2f

        // Transformed map/grid canvas
        canvas.save()
        canvas.translate(centerX + offsetX, centerY + offsetY)
        canvas.scale(zoomScale, zoomScale)

        // Grid lines
        gridPaint.color = gridColor
        val gridStep = 64f
        val extent = 960f
        var p = -extent
        while (p <= extent) {
            canvas.drawLine(p, -extent, p, extent, gridPaint)
            canvas.drawLine(-extent, p, extent, p, gridPaint)
            p += gridStep
        }

        // Stylized roads
        roadPaint.color = roadColor
        roadPaint.strokeWidth = 24f
        canvas.drawLine(-extent, 0f, extent, 0f, roadPaint)
        canvas.drawLine(0f, -extent, 0f, extent, roadPaint)
        roadPaint.strokeWidth = 14f
        canvas.drawLine(-640f, -320f, 640f, 320f, roadPaint)
        canvas.drawLine(-640f, 260f, 640f, -260f, roadPaint)

        // Radar rings
        ringPaint.color = Color.argb(if (isNightMode) 90 else 110, 56, 189, 248)
        ringPaint.strokeWidth = 2.5f
        canvas.drawCircle(0f, 0f, 110f, ringPaint)
        canvas.drawCircle(0f, 0f, 220f, ringPaint)

        // Sample route path
        routePath.reset()
        routePath.moveTo(0f, 260f)
        routePath.lineTo(0f, 0f)
        routePath.quadTo(0f, -110f, 150f, -160f)
        routePath.lineTo(320f, -240f)
        routePaint.color = routeColor
        routePaint.strokeWidth = 8f
        canvas.drawPath(routePath, routePaint)

        // Destination beacon
        markerPaint.color = routeColor
        canvas.drawCircle(320f, -240f, 14f, markerPaint)
        markerPaint.color = Color.WHITE
        canvas.drawCircle(320f, -240f, 6f, markerPaint)

        // Compass ticks
        textPaint.color = textSecondary
        textPaint.textSize = 20f
        textPaint.textAlign = Paint.Align.CENTER
        val labels = listOf("K" to -90.0, "D" to 0.0, "G" to 90.0, "B" to 180.0)
        labels.forEach { (dir, angleDeg) ->
            val rad = Math.toRadians(angleDeg)
            val tx = (cos(rad) * 244f).toFloat()
            val ty = (sin(rad) * 244f).toFloat() + 7f
            canvas.drawText(dir, tx, ty, textPaint)
        }

        // Vehicle direction marker
        markerPaint.color = Color.argb(60, 56, 189, 248)
        canvas.drawCircle(0f, 0f, 38f, markerPaint)
        markerPath.reset()
        markerPath.moveTo(0f, -26f)
        markerPath.lineTo(20f, 20f)
        markerPath.lineTo(0f, 10f)
        markerPath.lineTo(-20f, 20f)
        markerPath.close()
        markerPaint.color = accentColor
        canvas.drawPath(markerPath, markerPaint)

        canvas.restore()

        // Tap ripple feedback
        val rippleElapsed = now - rippleStartMs
        if (rippleStartMs > 0L && rippleElapsed in 0L..550L) {
            val t = rippleElapsed / 550f
            ringPaint.strokeWidth = 4f * (1f - t) + 1f
            ringPaint.color = Color.argb(((1f - t) * 220f).toInt(), 56, 189, 248)
            canvas.drawCircle(rippleX, rippleY, 16f + t * 84f, ringPaint)
            needsNextFrame = true
        }

        // Compact top-left HUD bar
        val scaleFactor = (w / 720f).coerceIn(0.72f, 1.35f)
        val pad = 16f * scaleFactor
        val hudLeft = visibleInsets.left + pad
        val hudTop = visibleInsets.top + pad
        val hudW = (285f * scaleFactor).coerceAtMost(w - visibleInsets.left - visibleInsets.right - pad * 2f)
        val hudH = 82f * scaleFactor

        hudRect.set(hudLeft, hudTop, hudLeft + hudW, hudTop + hudH)
        hudPaint.color = hudBg
        canvas.drawRoundRect(hudRect, 16f * scaleFactor, 16f * scaleFactor, hudPaint)

        textPaint.textAlign = Paint.Align.LEFT
        textPaint.color = accentColor
        textPaint.textSize = 22f * scaleFactor
        canvas.drawText(
            timeFormat.format(Date()) + if (panModeActive) "  •  PAN" else "",
            hudLeft + 16f * scaleFactor,
            hudTop + 31f * scaleFactor,
            textPaint
        )

        textPaint.color = textPrimary
        textPaint.textSize = 14f * scaleFactor
        canvas.drawText(
            String.format(Locale.US, "Zoom %.2fx  |  Konum (%.0f, %.0f)", zoomScale, offsetX, offsetY),
            hudLeft + 16f * scaleFactor,
            hudTop + 56f * scaleFactor,
            textPaint
        )

        textPaint.color = textSecondary
        textPaint.textSize = 12f * scaleFactor
        canvas.drawText(
            statusMessage,
            hudLeft + 16f * scaleFactor,
            hudTop + 74f * scaleFactor,
            textPaint
        )

        if (needsNextFrame) {
            postInvalidateOnAnimation()
        }
    }
}
