package com.vocoinvo.nolcano.di

import android.content.Context
import com.vocoinvo.nolcano.model.repo.DataStoreRepository
import com.vocoinvo.nolcano.model.repo.GameProgressRepository
import com.vocoinvo.nolcano.model.repo.NetworkCheckerRepository
import com.vocoinvo.nolcano.model.repo.impl.DataStoreRepositoryImpl
import com.vocoinvo.nolcano.model.repo.impl.GameProgressRepositoryImpl
import com.vocoinvo.nolcano.model.repo.impl.NetworkCheckerRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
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
}
