package org.umn.servis_in_project

import android.app.Application
import org.umn.servis_in_project.data.UserSessionStore

class ServisInApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        UserSessionStore.init(this)
    }
}