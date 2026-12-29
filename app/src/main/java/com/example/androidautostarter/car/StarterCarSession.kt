package com.example.androidautostarter.car

import android.content.Intent
import android.content.res.Configuration
import androidx.car.app.Screen
import androidx.car.app.Session

class StarterCarSession : Session() {

    private lateinit var surfaceController: CarSurfaceController

    override fun onCreateScreen(intent: Intent): Screen {
        if (!::surfaceController.isInitialized) {
            surfaceController = CarSurfaceController(carContext)
            lifecycle.addObserver(surfaceController)
        }
        return StarterCarScreen(carContext, surfaceController)
    }

    override fun onCarConfigurationChanged(newConfiguration: Configuration) {
        if (::surfaceController.isInitialized) {
            surfaceController.onConfigurationChanged(newConfiguration)
        }
    }
}
