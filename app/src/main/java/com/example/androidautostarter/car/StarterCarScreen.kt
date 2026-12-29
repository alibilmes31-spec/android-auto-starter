package com.example.androidautostarter.car

import androidx.car.app.CarContext
import androidx.car.app.CarToast
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarIcon
import androidx.car.app.model.Template
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.core.graphics.drawable.IconCompat
import com.example.androidautostarter.R

class StarterCarScreen(
    carContext: CarContext,
    private val surfaceController: CarSurfaceController
) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val centerIcon = CarIcon.Builder(
            IconCompat.createWithResource(carContext, R.drawable.ic_nav_center)
        ).build()

        val actionStrip = ActionStrip.Builder()
            .addAction(
                Action.Builder()
                    .setTitle(carContext.getString(R.string.car_action_prev))
                    .setOnClickListener { surfaceController.previousSlide() }
                    .build()
            )
            .addAction(
                Action.Builder()
                    .setTitle(carContext.getString(R.string.car_action_next))
                    .setOnClickListener { surfaceController.nextSlide() }
                    .build()
            )
            .addAction(
                Action.Builder()
                    .setIcon(centerIcon)
                    .setTitle(carContext.getString(R.string.car_action_center))
                    .setOnClickListener {
                        surfaceController.resetView()
                        CarToast.makeText(
                            carContext,
                            R.string.car_center_toast,
                            CarToast.LENGTH_SHORT
                        ).show()
                    }
                    .build()
            )
            .build()

        // mapActionStrip only permits icon-only actions (and Action.PAN).
        val mapActionStripBuilder = ActionStrip.Builder()
        if (carContext.carAppApiLevel >= 2) {
            mapActionStripBuilder.addAction(Action.PAN)
        }
        mapActionStripBuilder.addAction(
            Action.Builder()
                .setIcon(centerIcon)
                .setOnClickListener { surfaceController.resetView() }
                .build()
        )

        return NavigationTemplate.Builder()
            .setActionStrip(actionStrip)
            .setMapActionStrip(mapActionStripBuilder.build())
            .setPanModeListener { enabled ->
                surfaceController.setPanMode(enabled)
                if (enabled) {
                    CarToast.makeText(
                        carContext,
                        R.string.car_pan_toast,
                        CarToast.LENGTH_SHORT
                    ).show()
                }
            }
            .build()
    }
}
