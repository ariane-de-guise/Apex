package cstjean.mobile2.mobile2_tp1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import cstjean.mobile2.mobile2_tp1.ui.Mobile2Tp1App
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Activité principale et unique point d'entrée de l'application. Elle ne fait
 * qu'afficher le composable racine [Mobile2Tp1App] à l'intérieur du thème de
 * l'application.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Mobile2TP1Theme {
                Mobile2Tp1App()
            }
        }
    }
}