package com.vocoinvo.nolcano.ui.screens.splash

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocoinvo.nolcano.model.data.LoadingState
import com.vocoinvo.nolcano.model.repo.NetworkCheckerRepository
import com.vocoinvo.nolcano.util.SplashActivityProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val networkCheckerRepository: NetworkCheckerRepository,
    private val activityProvider: SplashActivityProvider
) : ViewModel() {

    private val _state = MutableStateFlow<LoadingState>(LoadingState.InitState)
    val state: StateFlow<LoadingState> = _state.asStateFlow()

    private val permissionState = MutableStateFlow<Boolean?>(null)
    private var loadingStarted = false

    fun load() {
        if (loadingStarted) return
        loadingStarted = true

        viewModelScope.launch {
            if (!networkCheckerRepository.isConnectionAvailable()) {
                _state.value = LoadingState.NoNetworkState
            }
            permissionState.filterNotNull().first()
            _state.value = LoadingState.HomeState
        }
    }

    fun updatePermissionState(isGranted: Boolean) {
        permissionState.value = isGranted
    }

    fun attachActivity(activity: Activity) {
        activityProvider.attach(activity)
    }

    fun detachActivity(activity: Activity) {
        activityProvider.detach(activity)
    }
}
