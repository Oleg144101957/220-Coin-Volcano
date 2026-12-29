package com.vocoinvo.nolcano.ui.screens.splash

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocoinvo.nolcano.model.repo.AppLaunchManager
import com.vocoinvo.nolcano.model.repo.AppsRepository
import com.vocoinvo.nolcano.model.repo.CustomFirebaseAnalytics
import com.vocoinvo.nolcano.model.repo.GaidRepository
import com.vocoinvo.nolcano.model.repo.InstallReferrer
import com.vocoinvo.nolcano.model.repo.ModerationRepository
import com.vocoinvo.nolcano.model.repo.PushServiceInitializer
import com.vocoinvo.nolcano.model.repo.impl.AimBuilder
import com.vocoinvo.nolcano.util.ConfigResolver
import com.vocoinvo.nolcano.model.data.LoadingState
import com.vocoinvo.nolcano.model.repo.DataStoreRepository
import com.vocoinvo.nolcano.model.repo.NetworkCheckerRepository
import com.vocoinvo.nolcano.util.SplashActivityProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val networkCheckerRepository: NetworkCheckerRepository,
    private val dataStore: DataStoreRepository,
    private val gaidRepository: GaidRepository,
    private val installReferrer: InstallReferrer,
    private val appsRepository: AppsRepository,
    private val appLaunchManager: AppLaunchManager,
    private val customFirebaseAnalytics: CustomFirebaseAnalytics,
    private val moderationRepository: ModerationRepository,
    private val configResolver: ConfigResolver,
    private val pushServiceInitializer: PushServiceInitializer,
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
            val destination = prepareDestination()
            permissionState.filterNotNull().first()
            _state.value = destination
        }
    }

    private suspend fun prepareDestination(): LoadingState {
        if (!networkCheckerRepository.isConnectionAvailable()) {
            return LoadingState.NoNetworkState
        }

        val storedUrl = dataStore.getUrl()
        if (storedUrl != EMPTY) {
            return LoadingState.ContentState(url = storedUrl)
        }

        val rcData = withTimeoutOrNull(15_000L.milliseconds) {
            moderationRepository.getModerationState()
        }
        val domain = configResolver.resolve(rcData?.get(D_INDEX) ?: "")

        if (domain.isBlank() || domain == KEY) {
            return LoadingState.HomeState
        }

        val destination = appLaunchManager.desideDestination(domain)
        if (destination.isNullOrBlank()) {
            return LoadingState.HomeState
        }

        val finalUrl = buildUrl(
            gaid = gaidRepository.getGaid(),
            domain = domain,
            appsKey = configResolver.resolve(rcData?.get(ADK_INDEX) ?: "")
        )

        if (finalUrl.isNullOrBlank()) {
            return LoadingState.HomeState
        }

        dataStore.saveUrl(finalUrl)
        return LoadingState.ContentState(url = finalUrl)
    }

    private suspend fun buildUrl(
        gaid: String,
        domain: String,
        appsKey: String
    ): String? {
        pushServiceInitializer.initializePushService(gaid)
        val referrer = installReferrer.fetchReferrer().orEmpty()
        val appsData = appsRepository.provideFlyer(appsKey)
        val uuid = appsRepository.provideDIUU()
        val appInstanceId = customFirebaseAnalytics.getAnalytic().orEmpty()

        val builtUrl = AimBuilder()
            .setBrinID(gaid)
            .setAppsData(appsData)
            .setAppsIdentif(uuid)
            .setInstallReferrer(referrer)
            .setAppInstanceId(appInstanceId)
            .build(domain)

        return appLaunchManager.desideDestination(builtUrl)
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

    private companion object {
        const val EMPTY = "EMPTY"
        const val KEY = "Android"
        const val D_INDEX = 0
        const val ADK_INDEX = 1
    }
}
