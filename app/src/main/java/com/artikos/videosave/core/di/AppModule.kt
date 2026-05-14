package com.artikos.videosave.core.di

import com.artikos.videosave.data.repository.SummaryRepositoryImpl
import com.artikos.videosave.data.repository.VideoRepositoryImpl
import com.artikos.videosave.domain.repository.SummaryRepository
import com.artikos.videosave.domain.repository.VideoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindVideoRepository(impl: VideoRepositoryImpl): VideoRepository

    @Binds
    @Singleton
    abstract fun bindSummaryRepository(impl: SummaryRepositoryImpl): SummaryRepository
}
