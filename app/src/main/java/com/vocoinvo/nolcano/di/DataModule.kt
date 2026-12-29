package com.vocoinvo.nolcano.di

import android.content.Context
import com.vocoinvo.nolcano.model.repo.AppLaunchManager
import com.vocoinvo.nolcano.model.repo.AppsRepository
import com.vocoinvo.nolcano.model.repo.CustomFirebaseAnalytics
import com.vocoinvo.nolcano.model.repo.DataStoreRepository
import com.vocoinvo.nolcano.model.repo.GaidRepository
import com.vocoinvo.nolcano.model.repo.GameProgressRepository
import com.vocoinvo.nolcano.model.repo.InstallReferrer
import com.vocoinvo.nolcano.model.repo.ModerationRepository
import com.vocoinvo.nolcano.model.repo.NetworkCheckerRepository
import com.vocoinvo.nolcano.model.repo.PushServiceInitializer
import com.vocoinvo.nolcano.model.repo.impl.AppLaunchManagerImpl
import com.vocoinvo.nolcano.model.repo.impl.AppsRepositoryImpl
import com.vocoinvo.nolcano.model.repo.impl.DataStoreRepositoryImpl
import com.vocoinvo.nolcano.model.repo.impl.FirebaseAnalyticsImpl
import com.vocoinvo.nolcano.model.repo.impl.GaidRepositoryImpl
import com.vocoinvo.nolcano.model.repo.impl.GameProgressRepositoryImpl
import com.vocoinvo.nolcano.model.repo.impl.InstallReferrerImpl
import com.vocoinvo.nolcano.model.repo.impl.ModerationRepositoryImpl
import com.vocoinvo.nolcano.model.repo.impl.NetworkCheckerRepositoryImpl
import com.vocoinvo.nolcano.model.repo.impl.PushServiceInitializerImpl
import com.vocoinvo.nolcano.util.SplashActivityProvider
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideNetwork(@ApplicationContext context: Context): NetworkCheckerRepository {
        return NetworkCheckerRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStoreRepository {
        return DataStoreRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideGameProgressRepository(@ApplicationContext context: Context): GameProgressRepository {
        return GameProgressRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideAppsRepository(
        @ApplicationContext context: Context,
        activityProvider: SplashActivityProvider
    ): AppsRepository {
        return AppsRepositoryImpl(context, activityProvider)
    }

    @Provides
    @Singleton
    fun provideReferrer(@ApplicationContext context: Context): InstallReferrer {
        return InstallReferrerImpl(context)
    }

    @Provides
    @Singleton
    fun provideGaidRepository(@ApplicationContext context: Context): GaidRepository {
        return GaidRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        val gson = GsonBuilder()
            .setLenient() // позволяет парсить "грязный" JSON
            .create()

        return Retrofit.Builder()
            // базовый URL должен быть корректным, даже если используешь @Url
            .baseUrl("https://placeholder.com/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideAppLaunchManager(): AppLaunchManager {
        return AppLaunchManagerImpl()
    }

    @Provides
    @Singleton
    fun provideCustomFirebaseAnalytics(@ApplicationContext context: Context): CustomFirebaseAnalytics {
        return FirebaseAnalyticsImpl(context)
    }

    @Provides
    @Singleton
    fun provideModerationRepository(): ModerationRepository {
        return ModerationRepositoryImpl()
    }

    @Provides
    @Singleton
    fun providePushServiceInitializer(@ApplicationContext context: Context): PushServiceInitializer {
        return PushServiceInitializerImpl(context)
    }
}
