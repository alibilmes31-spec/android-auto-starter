package com.example.androidautostarter.car

import android.app.Presentation
import android.content.Context
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Bundle
import android.view.Display
import com.example.androidautostarter.R

class CarPresentation(
    outerContext: Context,
    display: Display
) : Presentation(outerContext, display) {

    private var dashboardView: CarDashboardView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.car_presentation)
        dashboardView = findViewById(R.id.car_dashboard_view)
        val isNight = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        dashboardView?.setNightMode(isNight)
    }

    fun updateVisibleArea(visibleArea: Rect) {
        val view = dashboardView ?: return
        val rightInset = if (view.width > 0) (view.width - visibleArea.right).coerceAtLeast(0) else 0
        val bottomInset = if (view.height > 0) (view.height - visibleArea.bottom).coerceAtLeast(0) else 0
        view.setVisibleInsets(
            visibleArea.left.coerceAtLeast(0),
            visibleArea.top.coerceAtLeast(0),
            rightInset,
            bottomInset
        )
    }

    fun handleClick(x: Float, y: Float) {
        dashboardView?.handleClick(x, y)
    }

    fun handleScroll(distanceX: Float, distanceY: Float) {
        dashboardView?.handleScroll(distanceX, distanceY)
    }

    fun handleFling(velocityX: Float, velocityY: Float) {
        dashboardView?.handleFling(velocityX, velocityY)
    }

    fun handleScale(focusX: Float, focusY: Float, scaleFactor: Float) {
        dashboardView?.handleScale(focusX, focusY, scaleFactor)
    }

    fun setPanMode(enabled: Boolean) {
        dashboardView?.setPanMode(enabled)
    }

    fun resetTransform() {
        dashboardView?.resetView()
    }

    fun nextSlide() {
        dashboardView?.nextSlide()
    }

    fun previousSlide() {
        dashboardView?.previousSlide()
    }

    fun onCarConfigChanged(newConfiguration: Configuration) {
        val isNight = (newConfiguration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        dashboardView?.setNightMode(isNight)
    }
}
