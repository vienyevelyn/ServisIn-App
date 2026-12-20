package org.umn.servis_in_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import org.umn.servis_in_app.ui.navigation.AppNavGraph
import org.umn.servis_in_app.ui.screens.NominatimTestScreen
import org.umn.servis_in_app.ui.theme.Servis_In_AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Servis_In_AppTheme {
                val navController = rememberNavController()
                AppNavGraph(navController = navController)
            }
        }

//        setContent {
//            Servis_In_AppTheme {
//                NominatimTestScreen()
//            }
//        }
    }
}