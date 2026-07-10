package com.dev.victor.spaper.di

import javax.inject.Qualifier

/** The configured Flickr account id whose photos back the app. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class FlickrUserId

/** The IO [kotlinx.coroutines.CoroutineDispatcher] used for network/disk work. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher
