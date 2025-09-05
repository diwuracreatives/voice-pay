
package com.example.voice_payment_app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.util.Locale

class MainActivity :  FragmentActivity() {
    private lateinit var tts: TextToSpeech
    private val isTTSReady = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.language = Locale("en", "NG")
                isTTSReady.value = true
            }
        }

        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.RECORD_AUDIO),
            1001
        )

        setContent {
            VoicePaymentApp(tts, isTTSReady.value)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        tts.stop()
        tts.shutdown()
    }
}

@Composable
fun VoicePaymentApp(tts: TextToSpeech, isTTSReady: Boolean) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController, tts, isTTSReady) }
        composable("register") { RegisterScreen(navController, tts, isTTSReady) }

        composable(
            route = "login/{firstname}/{pinCode}",
            arguments = listOf(
                navArgument("firstname") { type = NavType.StringType },
                navArgument("pinCode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val firstname = backStackEntry.arguments?.getString("firstname")
            val pinCode = backStackEntry.arguments?.getString("pinCode")
            LoginScreen(navController, tts, isTTSReady, firstname, pinCode)
        }

        composable(
            route = "dashboard/{firstname}/{pinCode}",
            arguments = listOf(
                navArgument("firstname") { type = NavType.StringType },
                navArgument("pinCode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val firstname = backStackEntry.arguments?.getString("firstname")
            val pinCode = backStackEntry.arguments?.getString("pinCode")
            DashboardScreen(navController, tts, isTTSReady, firstname, pinCode)

        }

    }
}

