package com.example.androidautostarter.car

import android.app.Presentation
import android.content.Context
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Bundle
import android.os.SystemClock
import android.view.Display
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import com.example.androidautostarter.R
import java.util.Locale

class CarPresentation(
    outerContext: Context,
    display: Display
) : Presentation(outerContext, display) {

    private var rootView: FrameLayout? = null
    private var contentCard: View? = null
    private var statusText: TextView? = null
    private var coordsText: TextView? = null

    private var offsetX = 0f
    private var offsetY = 0f
    private var currentScale = 1f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.car_presentation)

        rootView = findViewById(R.id.car_root)
        contentCard = findViewById(R.id.car_content_card)
        statusText = findViewById(R.id.car_status)
        coordsText = findViewById(R.id.car_coords)

        findViewById<Button>(R.id.car_reset_btn)?.setOnClickListener {
            resetTransform()
            statusText?.text = "Presentation butonu tıklandı!"
        }
        updateCoordsLabel()
    }

    fun updateVisibleArea(visibleArea: Rect) {
        val root = rootView ?: return
        val rightPadding = (root.width - visibleArea.right).coerceAtLeast(0)
        val bottomPadding = (root.height - visibleArea.bottom).coerceAtLeast(0)
        root.setPadding(
            visibleArea.left.coerceAtLeast(0),
            visibleArea.top.coerceAtLeast(0),
            if (root.width > 0) rightPadding else 0,
            if (root.height > 0) bottomPadding else 0
        )
    }

    fun handleClick(x: Float, y: Float) {
        val targetWindow = window ?: return
        val downTime = SystemClock.uptimeMillis()

        val downEvent = MotionEvent.obtain(
            downTime,
            downTime,
            MotionEvent.ACTION_DOWN,
            x,
            y,
            0
        )
        val upEvent = MotionEvent.obtain(
            downTime,
            downTime + 40L,
            MotionEvent.ACTION_UP,
            x,
            y,
            0
        )
        try {
            targetWindow.superDispatchTouchEvent(downEvent)
            targetWindow.superDispatchTouchEvent(upEvent)
        } finally {
            downEvent.recycle()
            upEvent.recycle()
        }
        statusText?.text = String.format(Locale.US, "onClick: (%.0f, %.0f)", x, y)
    }

    fun handleScroll(distanceX: Float, distanceY: Float) {
        offsetX -= distanceX
        offsetY -= distanceY
        applyTransform()
        statusText?.text = String.format(
            Locale.US,
            "onScroll: dx=%.1f, dy=%.1f",
            distanceX,
            distanceY
        )
    }

    fun handleFling(velocityX: Float, velocityY: Float) {
        offsetX += (velocityX * 0.04f).coerceIn(-250f, 250f)
        offsetY += (velocityY * 0.04f).coerceIn(-250f, 250f)
        contentCard?.animate()
            ?.translationX(offsetX)
            ?.translationY(offsetY)
            ?.setDuration(220L)
            ?.start()
        updateCoordsLabel()
        statusText?.text = String.format(
            Locale.US,
            "onFling: vx=%.0f, vy=%.0f",
            velocityX,
            velocityY
        )
    }

    fun handleScale(focusX: Float, focusY: Float, scaleFactor: Float) {
        currentScale = (currentScale * scaleFactor).coerceIn(0.5f, 2.5f)
        applyTransform()
        statusText?.text = String.format(
            Locale.US,
            "onScale: %.2fx (%.0f, %.0f)",
            currentScale,
            focusX,
            focusY
        )
    }

    fun setPanMode(enabled: Boolean) {
        statusText?.text = if (enabled) {
            "Pan modu açık: sürükleyin, kaydırın veya yakınlaştırın"
        } else {
            context.getString(R.string.car_surface_hint)
        }
    }

    fun resetTransform() {
        offsetX = 0f
        offsetY = 0f
        currentScale = 1f
        contentCard?.animate()?.cancel()
        applyTransform()
    }

    fun onCarConfigChanged(newConfiguration: Configuration) {
        // Hook for adapting colors/theme when day/night mode changes in the car.
        val isNight = (newConfiguration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        statusText?.text = if (isNight) "Gece modu aktif" else "Gündüz modu aktif"
    }

    private fun applyTransform() {
        contentCard?.apply {
            translationX = offsetX
            translationY = offsetY
            scaleX = currentScale
            scaleY = currentScale
        }
        updateCoordsLabel()
    }

    private fun updateCoordsLabel() {
        coordsText?.text = String.format(
            Locale.US,
            "offset=(%.0f, %.0f)  scale=%.2fx",
            offsetX,
            offsetY,
            currentScale
        )
    }
}
