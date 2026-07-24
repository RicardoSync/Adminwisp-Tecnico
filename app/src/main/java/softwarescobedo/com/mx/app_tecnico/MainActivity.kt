package softwarescobedo.com.mx.app_tecnico

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import softwarescobedo.com.mx.app_tecnico.ui.MainScreen
import softwarescobedo.com.mx.app_tecnico.ui.theme.App_TecnicoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            App_TecnicoTheme {
                MainScreen()
            }
        }
    }
}