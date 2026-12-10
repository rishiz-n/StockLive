package com.rishiz.stocklive.di

import com.livewatchlist.data.local.SharedPrefsPreferencesRepository
import com.livewatchlist.domain.repository.PreferencesRepository
import com.rishiz.stocklive.data.remote.websocket.OkHttpWebSocketDs
import com.rishiz.stocklive.data.remote.websocket.WebSocketDataSource
import com.rishiz.stocklive.data.repository.BinanceMarketRepo
import com.rishiz.stocklive.domain.repository.MarketRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .pingInterval(20, TimeUnit.SECONDS) // detects half-open sockets quickly
        .readTimeout(0, TimeUnit.MILLISECONDS) // streaming: no read timeout
        .build()

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindMarketRepository(impl: BinanceMarketRepo): MarketRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: SharedPrefsPreferencesRepository): PreferencesRepository

    @Binds
    abstract fun bindWebSocketDataSource(impl: OkHttpWebSocketDs): WebSocketDataSource
}
