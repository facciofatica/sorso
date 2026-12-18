package io.github.facciofatica.sorso

import android.app.Application
import io.github.facciofatica.sorso.data.SorsoDatabase
import io.github.facciofatica.sorso.data.WaterRepository

class SorsoApp : Application() {
    val repository: WaterRepository by lazy {
        WaterRepository(SorsoDatabase.open(this).dao())
    }
}
