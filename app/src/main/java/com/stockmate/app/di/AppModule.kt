package com.stockmate.app.di

import com.stockmate.app.data.api.StockApi
import com.stockmate.app.data.repository.PortfolioRepository
import com.stockmate.app.data.repository.PortfolioRepositoryImpl
import com.stockmate.app.data.repository.StockRepository
import com.stockmate.app.data.repository.StockRepositoryImpl
import com.stockmate.app.data.repository.TransactionRepository
import com.stockmate.app.data.repository.TransactionRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

// ─────────────────────────────────────────────────────────────────────────────
// Network Module — OkHttp + Retrofit + API interface
// ─────────────────────────────────────────────────────────────────────────────

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Replace with your StockMate backend URL.
     * Consider using BuildConfig.BASE_URL for per-flavour configuration.
     */
    private const val BASE_URL = "https://api.stockmate.example.com/"

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
            // TODO: set Level.NONE in release builds
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(logging: HttpLoggingInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            // TODO: add AuthInterceptor here when JWT login is implemented
            //   .addInterceptor(AuthInterceptor(tokenProvider))
            .addInterceptor(logging)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideStockApi(retrofit: Retrofit): StockApi =
        retrofit.create(StockApi::class.java)
}

// ─────────────────────────────────────────────────────────────────────────────
// Repository Module — binds interfaces to implementations
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Separate @Module for bindings (@Binds requires an abstract module).
 * Hilt will inject the correct implementation wherever the interface is needed.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindStockRepository(impl: StockRepositoryImpl): StockRepository

    @Binds
    @Singleton
    abstract fun bindPortfolioRepository(impl: PortfolioRepositoryImpl): PortfolioRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(impl: TransactionRepositoryImpl): TransactionRepository
}
