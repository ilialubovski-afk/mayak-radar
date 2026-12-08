package com.mayak.radar.auto

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator

class MayakCarAppService : CarAppService() {

    override fun createHostValidator(): HostValidator {
        // Allows Android Auto on all head units & Desktop Head Unit (DHU) for testing.
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    }

    override fun onCreateSession(): Session = MayakCarSession()
}

class MayakCarSession : Session() {
    override fun onCreateScreen(intent: Intent): Screen {
        return MayakCarHomeScreen(carContext)
    }
}
