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

    private var isPanning = false

    override fun onGetTemplate(): Template {
        val centerIcon = CarIcon.Builder(
            IconCompat.createWithResource(carContext, R.drawable.ic_nav_center)
        ).build()

        val onCenterClick = {
            surfaceController.resetView()
            CarToast.makeText(
                carContext,
                R.string.car_center_toast,
                CarToast.LENGTH_SHORT
            ).show()
        }

        val actionStrip = ActionStrip.Builder()
            .addAction(
                Action.Builder()
                    .setIcon(centerIcon)
                    .setTitle(carContext.getString(R.string.car_action_center))
                    .setOnClickListener(onCenterClick)
                    .build()
            )
            .build()

        // mapActionStrip only permits icon-only actions (and Action.PAN).
        val mapActionStripBuilder = ActionStrip.Builder()
        if (carContext.carAppApiLevel >= 2) {
            // Action.PAN enables scroll / fling / scale callbacks from the head unit.
            mapActionStripBuilder.addAction(Action.PAN)
        }
        mapActionStripBuilder.addAction(
            Action.Builder()
                .setIcon(centerIcon)
                .setOnClickListener(onCenterClick)
                .build()
        )

        return NavigationTemplate.Builder()
            .setActionStrip(actionStrip)
            .setMapActionStrip(mapActionStripBuilder.build())
            .setPanModeListener { enabled ->
                isPanning = enabled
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
