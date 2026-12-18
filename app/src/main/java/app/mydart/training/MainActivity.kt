package app.mydart.training

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.mydart.training.ui.MyDartApp
import app.mydart.training.ui.theme.MyDartTrainingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyDartTrainingTheme {
                MyDartApp()
            }
        }
    }
}
