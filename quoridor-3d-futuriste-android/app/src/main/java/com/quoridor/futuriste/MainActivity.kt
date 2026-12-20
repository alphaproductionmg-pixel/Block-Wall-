package com.quoridor.futuriste

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.quoridor.futuriste.ui.QuoridorApp
import com.quoridor.futuriste.ui.theme.QuoridorFuturisteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuoridorFuturisteTheme {
                QuoridorApp(reduceAnimations = rememberReduceAnimations())
            }
        }
    }
}

/**
 * Respecte le réglage Android « Durée de l'animation » :
 * si l'utilisateur l'a désactivée (échelle à 0), on coupe les animations.
 */
@Composable
private fun rememberReduceAnimations(): Boolean {
    val context = LocalContext.current
    return remember {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale == 0f
    }
}
