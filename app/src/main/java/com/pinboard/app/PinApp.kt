package com.pinboard.app

import android.app.Application

class PinApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NoteStore.init(this)
        AppSettings.init(this)
        Notifier.createChannel(this)
    }
}
