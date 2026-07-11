package com.dev.victor.spaper.di

import com.dev.victor.spaper.data.download.DownloadsRepositoryImpl
import com.dev.victor.spaper.data.repository.UserPreferencesRepositoryImpl
import com.dev.victor.spaper.data.repository.WallpaperRepositoryImpl
import com.dev.victor.spaper.domain.repository.DownloadsRepository
import com.dev.victor.spaper.domain.repository.UserPreferencesRepository
import com.dev.victor.spaper.domain.repository.WallpaperRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWallpaperRepository(impl: WallpaperRepositoryImpl): WallpaperRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(impl: UserPreferencesRepositoryImpl): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindDownloadsRepository(impl: DownloadsRepositoryImpl): DownloadsRepository
}
