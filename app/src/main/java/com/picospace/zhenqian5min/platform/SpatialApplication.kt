package com.picospace.zhenqian5min.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.picospace.zhenqian5min.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
