package com.devil.acnhandbook

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.devil.acnhandbook.data.AcnhTimeSource
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.designsystem.AcnhAppThemeHost
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.AppLanguage
import com.devil.acnhandbook.model.ThemeColorMode
import com.devil.acnhandbook.widget.AcnhTodayWidget
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var progressRepository: ProgressRepository

    @Inject
    lateinit var contentRepository: ContentDataSource

    @Inject
    lateinit var timeSource: AcnhTimeSource

    private var openTodayFromIntent by mutableStateOf(false)

    private data class InitialUiPreferences(
        val themeColorMode: ThemeColorMode,
        val appDesignStyle: AppDesignStyle,
        val dynamicColor: Boolean,
    )

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleManager.wrapBaseContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Sync active catalog overlay & persisted setting with Android Per-App Language.
        val osLanguage = AppLocaleManager.readStoredLanguage(this)
        contentRepository.setLocale(AppLocaleManager.resolveOverlayKey(this, osLanguage))
        lifecycleScope.launch {
            progressRepository.saveAppLanguage(osLanguage)
        }

        if (savedInstanceState == null) {
            openTodayFromIntent = intent?.getBooleanExtra(AcnhTodayWidget.EXTRA_OPEN_TODAY, false) == true
        }

        setContent {
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> timeSource.refresh()
                        Lifecycle.Event.ON_STOP -> {
                            val appScope = (application as? AcnhApplication)?.applicationScope ?: lifecycleScope
                            appScope.launch {
                                AcnhTodayWidget.refreshAll(applicationContext)
                            }
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val uiPreferencesFlow = remember(progressRepository) {
                combine(
                    progressRepository.themeColorMode,
                    progressRepository.appDesignStyle,
                    progressRepository.dynamicColor,
                ) { mode, style, dynamic ->
                    InitialUiPreferences(mode, style, dynamic)
                }
            }
            val uiPreferences by uiPreferencesFlow.collectAsStateWithLifecycle(initialValue = null)
            val resolvedPrefs = uiPreferences
            if (resolvedPrefs == null) {
                Box(modifier = Modifier.fillMaxSize())
                return@setContent
            }

            AcnhAppThemeHost(
                themeColorMode = resolvedPrefs.themeColorMode,
                designStyle = resolvedPrefs.appDesignStyle,
                dynamicColor = resolvedPrefs.dynamicColor,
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
                    onConsumeInitialOpenToday = {
                        openTodayFromIntent = false
                        intent?.removeExtra(AcnhTodayWidget.EXTRA_OPEN_TODAY)
                    },
                    onApplyAppLanguage = { language ->
                        val overlayKey = language.overlayKey
                            ?: AppLanguage.resolveOverlayKey(resources.configuration.locales[0])
                        contentRepository.setLocale(overlayKey)
                        val needsRecreate = AppLocaleManager.applyLanguage(this@MainActivity, language)
                        val appScope = (application as? AcnhApplication)?.applicationScope ?: lifecycleScope
                        appScope.launch {
                            AcnhTodayWidget.refreshAll(applicationContext)
                        }
                        if (needsRecreate) {
                            recreate()
                        }
                    },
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
