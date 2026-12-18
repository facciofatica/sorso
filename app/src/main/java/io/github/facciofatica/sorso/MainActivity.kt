package io.github.facciofatica.sorso

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.facciofatica.sorso.ui.home.HomeRoute
import io.github.facciofatica.sorso.ui.theme.SorsoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            SorsoTheme {
                HomeRoute()
            }
        }
    }
}
