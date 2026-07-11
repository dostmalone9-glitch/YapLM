package com.example.yaplm

import android.app.Application

class YapApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ObjectBox.init(this)
    }
}
