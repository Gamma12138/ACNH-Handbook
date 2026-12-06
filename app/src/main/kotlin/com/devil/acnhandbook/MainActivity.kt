package com.devil.acnhandbook

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.DisposableEffect
import com.devil.acnhandbook.data.AcnhTimeSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.designsystem.AcnhAppThemeHost
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.ThemeColorMode
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var progressRepository: ProgressRepository

    @Inject
    lateinit var timeSource: AcnhTimeSource

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        timeSource.refresh()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val themeColorMode by progressRepository.themeColorMode.collectAsStateWithLifecycle(
                initialValue = ThemeColorMode.System,
            )
            val appDesignStyle by progressRepository.appDesignStyle.collectAsStateWithLifecycle(
                initialValue = AppDesignStyle.Material3,
            )

            AcnhAppThemeHost(
                themeColorMode = themeColorMode,
                designStyle = appDesignStyle,
            ) { isDark ->
                LaunchedEffect(isDark) {
                    val barStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                    enableEdgeToEdge(
                        statusBarStyle = barStyle,
                        navigationBarStyle = barStyle,
                    )
                }
                AcnhHandbookApp()
            }
        }
    }
}
