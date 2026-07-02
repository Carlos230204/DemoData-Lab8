package com.illareklab.demodata

import android.app.Application
import com.illareklab.demodata.data.local.AppDatabase
import com.illareklab.demodata.data.repository.GpsRepository
import com.illareklab.demodata.data.session.SessionManager

class DemoDataApp : Application() {

    val database by lazy {
        AppDatabase.getDatabase(this)
    }

    val gpsRepository by lazy {
        GpsRepository(
            database.gpsGoogleDao(),
            database.gpsSensorsDao()
        )
    }

    val sessionManager by lazy {
        SessionManager(this)
    }
}