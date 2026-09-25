package cstjean.mobile2.mobile2_tp1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cstjean.mobile2.mobile2_tp1.ui.Mobile2Tp1App
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Activité principale et unique point d'entrée de l'application. Elle ne fait
 * qu'afficher le composable racine [Mobile2Tp1App] à l'intérieur du thème de
 * l'application.
 *
 * @author Eva Beaulieu
 * @author Ariane De Guise
 * @author Laurianne Loiselle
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