/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 12/1/2026
 */

package aragones.sergio.readercollection.presentation.theme

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import aragones.sergio.readercollection.utils.SyncDataWorker
import java.util.concurrent.TimeUnit

actual object AppUiProvider {

    @Composable
    actual fun isDarkThemeApplied(): Boolean {
        val darkTheme = when (AppCompatDelegate.getDefaultNightMode()) {
            AppCompatDelegate.MODE_NIGHT_YES -> true
            AppCompatDelegate.MODE_NIGHT_NO -> false
            else -> isSystemInDarkTheme()
        }
        return darkTheme
    }

    @SuppressLint("ComposableNaming")
    @Composable
    actual fun applyBarsStyle(statusBarColor: Color, navigationBarColor: Color) {
        val statusBarStyle = if (statusBarColor.luminance() > 0.5) {
            SystemBarStyle.light(
                statusBarColor.toArgb(),
                statusBarColor.toArgb(),
            )
        } else {
            SystemBarStyle.dark(
                statusBarColor.toArgb(),
            )
        }
        val navigationBarStyle = if (navigationBarColor.luminance() > 0.5) {
            SystemBarStyle.light(
                navigationBarColor.toArgb(),
                navigationBarColor.toArgb(),
            )
        } else {
            SystemBarStyle.dark(navigationBarColor.toArgb())
        }

        val activity = LocalActivity.current as ComponentActivity
        SideEffect {
            activity.enableEdgeToEdge(
                statusBarStyle = statusBarStyle,
                navigationBarStyle = navigationBarStyle,
            )
        }
    }

    @Composable
    actual fun isPortrait(): Boolean =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

    @Composable
    actual fun getScreenWidth(): Int = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width
            .toDp()
    }.value.toInt()

    @SuppressLint("ComposableNaming")
    @Composable
    actual fun launchWorker() {
        val context = LocalContext.current
        val workRequest = PeriodicWorkRequestBuilder<SyncDataWorker>(7, TimeUnit.DAYS)
            .setConstraints(
                Constraints
                    .Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            ).build()
        WorkManager
            .getInstance(context)
            .enqueueUniquePeriodicWork(
                uniqueWorkName = SyncDataWorker.WORK_NAME,
                existingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.KEEP,
                request = workRequest,
            )
    }

    @SuppressLint("ComposableNaming")
    @Composable
    actual fun cancelWorker() {
        val context = LocalContext.current
        WorkManager
            .getInstance(context)
            .cancelUniqueWork(SyncDataWorker.WORK_NAME)
    }
}