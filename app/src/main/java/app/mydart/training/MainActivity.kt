package app.mydart.training

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.mydart.training.ui.MyDartApp
import app.mydart.training.ui.theme.MyDartTrainingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Immer helle Symbole in Status- und Navigationsleiste: Die App ist ausschließlich dunkel,
        // unabhängig vom Hell/Dunkel-Modus des Geräts.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            MyDartTrainingTheme {
                MyDartApp()
            }
        }
    }
}
