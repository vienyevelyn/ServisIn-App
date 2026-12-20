package org.umn.servis_in_project

import android.app.Application
import org.umn.servis_in_project.data.UserSessionStore
import org.umn.servis_in_project.data.work.BookingSyncWorker

class ServisInApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        UserSessionStore.init(this)
        BookingSyncWorker.enqueue(this)
    }
}