package com.yiyunchi.beadstudio

import android.app.Application
import com.yiyunchi.beadstudio.data.AppContainer

class BeadStudioApplication : Application() {
    val appContainer: AppContainer by lazy {
        AppContainer(this)
    }
}
