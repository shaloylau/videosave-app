package com.artikos.videosave.core.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class NoEmbedRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenAiRetrofit
