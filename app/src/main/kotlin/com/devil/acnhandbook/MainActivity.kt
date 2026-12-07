package com.devil.acnhandbook

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.devil.acnhandbook.data.AcnhTimeSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.designsystem.AcnhAppThemeHost
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.ThemeColorMode
import com.devil.acnhandbook.widget.AcnhTodayWidget
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var progressRepository: ProgressRepository

    @Inject
    lateinit var timeSource: AcnhTimeSource

    private var openTodayFromIntent by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        openTodayFromIntent = intent?.getBooleanExtra(AcnhTodayWidget.EXTRA_OPEN_TODAY, false) == true

        setContent {
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> timeSource.refresh()
                        Lifecycle.Event.ON_STOP -> lifecycleScope.launch {
                            AcnhTodayWidget.refreshAll(applicationContext)
                        }
                        else -> Unit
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
            val dynamicColor by progressRepository.dynamicColor.collectAsStateWithLifecycle(
                initialValue = false,
            )

            AcnhAppThemeHost(
                themeColorMode = themeColorMode,
                designStyle = appDesignStyle,
                dynamicColor = dynamicColor,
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
                AcnhHandbookApp(
                    initialOpenToday = openTodayFromIntent,
                    onConsumeInitialOpenToday = { openTodayFromIntent = false },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(AcnhTodayWidget.EXTRA_OPEN_TODAY, false)) {
            openTodayFromIntent = true
        }
    }
}
