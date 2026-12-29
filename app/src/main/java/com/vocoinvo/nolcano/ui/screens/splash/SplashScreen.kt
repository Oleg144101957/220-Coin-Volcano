package com.vocoinvo.nolcano.ui.screens.splash

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.vocoinvo.nolcano.util.CustomTabsUtil
import com.vocoinvo.nolcano.MainActivity
import com.vocoinvo.nolcano.model.data.LoadingState
import com.vocoinvo.nolcano.ui.elements.Background
import com.vocoinvo.nolcano.ui.elements.LoadingBar
import com.vocoinvo.nolcano.ui.elements.PredictionBall
import com.vocoinvo.nolcano.util.lockOrientation

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onHomeScreen: () -> Unit,
    onNoNetworkScreen: () -> Unit
) {
    BackHandler {}

    val context = LocalContext.current
    val activity = checkNotNull(remember(context) {
        context.findSplashActivity()
    }) { "SplashScreen must be hosted by an Activity" }
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnHomeScreen by rememberUpdatedState(onHomeScreen)
    val currentOnNoNetworkScreen by rememberUpdatedState(onNoNetworkScreen)

    var permissionRequested by rememberSaveable { mutableStateOf(false) }
    var permissionResult by rememberSaveable { mutableStateOf<Boolean?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionResult = isGranted
        viewModel.updatePermissionState(isGranted)
    }

    DisposableEffect(viewModel, activity) {
        viewModel.attachActivity(activity)
        (activity as? MainActivity)?.lockOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)

        onDispose {
            viewModel.detachActivity(activity)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.load()
    }

    LaunchedEffect(viewModel, context) {
        val restoredResult = permissionResult
        when {
            restoredResult != null -> viewModel.updatePermissionState(restoredResult)

            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU -> {
                val enabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
                permissionResult = enabled
                viewModel.updatePermissionState(enabled)
            }

            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED -> {
                permissionResult = true
                viewModel.updatePermissionState(true)
            }

            !permissionRequested -> {
                permissionRequested = true
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(viewModel, lifecycleOwner, context) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.state.collect { state ->
                when (state) {
                    LoadingState.InitState -> Unit
                    LoadingState.HomeState -> currentOnHomeScreen()
                    LoadingState.NoNetworkState -> currentOnNoNetworkScreen()
                    is LoadingState.ContentState -> {
                        CustomTabsUtil.openCustomTab(context, state.url)
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Background()
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            PredictionBall()
            LoadingBar()
        }
    }
}

private fun Context.findSplashActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findSplashActivity()
    else -> null
}
