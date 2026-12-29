package com.example.androidautostarter.car

import android.content.pm.ApplicationInfo
import androidx.car.app.CarAppService
import androidx.car.app.R as CarAppR
import androidx.car.app.Session
import androidx.car.app.SessionInfo
import androidx.car.app.validation.HostValidator

class StarterCarAppService : CarAppService() {

    override fun createHostValidator(): HostValidator {
        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return if (isDebuggable) {
            // Accepts Android Auto and Desktop Head Unit (DHU) during debug/development testing.
            HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
        } else {
            // Validates known Google / Android Auto host signatures in release builds.
            HostValidator.Builder(applicationContext)
                .addAllowedHosts(CarAppR.array.hosts_allowlist_sample)
                .build()
        }
    }

    override fun onCreateSession(sessionInfo: SessionInfo): Session {
        return StarterCarSession()
    }
}
