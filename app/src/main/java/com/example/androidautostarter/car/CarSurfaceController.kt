package com.example.androidautostarter.car

import android.content.Context
import android.content.res.Configuration
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.car.app.AppManager
import androidx.car.app.CarContext
import androidx.car.app.SurfaceCallback
import androidx.car.app.SurfaceContainer
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

class CarSurfaceController(
    private val carContext: CarContext
) : SurfaceCallback, DefaultLifecycleObserver {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var virtualDisplay: VirtualDisplay? = null
    private var presentation: CarPresentation? = null
    private var lastVisibleArea: Rect? = null

    override fun onCreate(owner: LifecycleOwner) {
        carContext.getCarService(AppManager::class.java).setSurfaceCallback(this)
    }

    override fun onDestroy(owner: LifecycleOwner) {
        releaseSurface()
    }

    override fun onSurfaceAvailable(surfaceContainer: SurfaceContainer) {
        val surface = surfaceContainer.surface ?: return
        val width = surfaceContainer.width
        val height = surfaceContainer.height
        val dpi = surfaceContainer.dpi
        if (width <= 0 || height <= 0 || dpi <= 0) return

        mainHandler.post {
            // Always tear down any existing VirtualDisplay before creating a new one.
            releaseSurface()

            val displayManager =
                carContext.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            val flags = DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY or
                DisplayManager.VIRTUAL_DISPLAY_FLAG_PRESENTATION

            virtualDisplay = displayManager.createVirtualDisplay(
                VIRTUAL_DISPLAY_NAME,
                width,
                height,
                dpi,
                surface,
                flags
            )

            val display = virtualDisplay?.display ?: return@post
            presentation = CarPresentation(carContext, display).apply {
                lastVisibleArea?.let { updateVisibleArea(it) }
                show()
            }
            Log.d(TAG, "Surface available: ${width}x${height} @ ${dpi}dpi")
        }
    }

    override fun onSurfaceDestroyed(surfaceContainer: SurfaceContainer) {
        mainHandler.post {
            releaseSurface()
            Log.d(TAG, "Surface destroyed")
        }
    }

    override fun onVisibleAreaChanged(visibleArea: Rect) {
        if (visibleArea.isEmpty) return
        lastVisibleArea = Rect(visibleArea)
        mainHandler.post {
            presentation?.updateVisibleArea(visibleArea)
        }
    }

    override fun onClick(x: Float, y: Float) {
        // Delivered on hosts supporting Car App API level 5+.
        mainHandler.post {
            presentation?.handleClick(x, y)
        }
    }

    override fun onScroll(distanceX: Float, distanceY: Float) {
        mainHandler.post {
            presentation?.handleScroll(distanceX, distanceY)
        }
    }

    override fun onFling(velocityX: Float, velocityY: Float) {
        mainHandler.post {
            presentation?.handleFling(velocityX, velocityY)
        }
    }

    override fun onScale(focusX: Float, focusY: Float, scaleFactor: Float) {
        if (!scaleFactor.isFinite() || scaleFactor <= 0f) return
        mainHandler.post {
            presentation?.handleScale(focusX, focusY, scaleFactor)
        }
    }

    fun onConfigurationChanged(newConfiguration: Configuration) {
        mainHandler.post {
            presentation?.onCarConfigChanged(newConfiguration)
        }
    }

    fun setPanMode(enabled: Boolean) {
        mainHandler.post {
            presentation?.setPanMode(enabled)
        }
    }

    fun resetView() {
        mainHandler.post {
            presentation?.resetTransform()
        }
    }

    fun nextSlide() {
        mainHandler.post {
            presentation?.nextSlide()
        }
    }

    fun previousSlide() {
        mainHandler.post {
            presentation?.previousSlide()
        }
    }

    private fun releaseSurface() {
        presentation?.dismiss()
        presentation = null
        virtualDisplay?.release()
        virtualDisplay = null
    }

    companion object {
        private const val TAG = "CarSurfaceController"
        private const val VIRTUAL_DISPLAY_NAME = "AndroidAutoVirtualDisplay"
    }
}
