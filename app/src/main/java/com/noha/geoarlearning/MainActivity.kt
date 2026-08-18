package com.noha.geoarlearning

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import com.noha.geomenow.data.session.GeoMeNowLocale
import com.noha.geomenow.presentation.shell.GeoMeNowAppShell
import com.noha.geomenow.presentation.shell.ProvideAppLocale
import com.noha.geomenow.designsystem.theme.GeoMeNowTheme
import dagger.hilt.android.AndroidEntryPoint

/** Single application entry point for the GeoMeNow Android app. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(GeoMeNowLocale.attachBaseContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            ProvideAppLocale {
                GeoMeNowTheme {
                    GeoMeNowAppShell()
                }
            }
        }
    }
}
