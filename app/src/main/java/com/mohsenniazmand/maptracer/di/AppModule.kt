package com.mohsenniazmand.maptracer.di


import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.mohsenniazmand.maptracer.data.BASE_URL
import com.mohsenniazmand.maptracer.data.IS_LOCAL_SERVER
import com.mohsenniazmand.maptracer.data.remote.ApiService
import com.mohsenniazmand.maptracer.data.remote.SocketManager
import com.mohsenniazmand.maptracer.util.ConnectivityObserver
import com.mohsenniazmand.maptracer.util.ErrorHandler
import com.mohsenniazmand.maptracer.util.LanguageInterceptor
import com.mohsenniazmand.maptracer.util.LocationServiceObserver
import com.mohsenniazmand.maptracer.util.SecureStorage
import com.mohsenniazmand.maptracer.util.TokenAuthenticator
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Provider
import javax.inject.Singleton
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(
        languageInterceptor: LanguageInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {
        if (IS_LOCAL_SERVER) {
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(
                    chain: Array<java.security.cert.X509Certificate>,
                    authType: String
                ) {
                }

                override fun checkServerTrusted(
                    chain: Array<java.security.cert.X509Certificate>,
                    authType: String
                ) {
                }

                override fun getAcceptedIssuers(): Array<java.security.cert.X509Certificate> =
                    arrayOf()
            })

            val sslContext = SSLContext.getInstance("SSL")
            sslContext.init(null, trustAllCerts, java.security.SecureRandom())
            val sslSocketFactory = sslContext.socketFactory

            return OkHttpClient.Builder()
                .sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .addInterceptor(HttpLoggingInterceptor().apply {
                    setLevel(HttpLoggingInterceptor.Level.BODY)
                })
                .addInterceptor(languageInterceptor) // Add the LanguageInterceptor
                .authenticator(tokenAuthenticator)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()
        } else {
            return OkHttpClient.Builder()
                .addInterceptor(HttpLoggingInterceptor().apply {
                    setLevel(HttpLoggingInterceptor.Level.BODY)
                })
                .addInterceptor(languageInterceptor) // Add the LanguageInterceptor
                .authenticator(tokenAuthenticator)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()
        }


    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }


    @Provides
    @Singleton
    fun provideErrorHandler(): ErrorHandler {
        return ErrorHandler
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
    }


    @Provides
    @Singleton
    fun provideSecureStorage(encryptedSharedPreferences: SharedPreferences): SecureStorage {
        return SecureStorage(encryptedSharedPreferences)
    }

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface SecureStorageEntryPoint {
        fun secureStorage(): SecureStorage
    }

    @Provides
    @Singleton
    fun provideEncryptedSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        val masterKeyAlias = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            "secure_prefs",
            masterKeyAlias,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }


    @Provides
    @Singleton
    fun provideLanguageInterceptor(@ApplicationContext context: Context): LanguageInterceptor {
        return LanguageInterceptor(context)
    }

    @Module
    @InstallIn(SingletonComponent::class)
    object SocketModule {
        @Provides
        @Singleton
        fun provideSocketManager(
            okHttpClient: OkHttpClient,
            secureStorage: SecureStorage,
        ): SocketManager {
            return SocketManager(okHttpClient = okHttpClient, secureStorage = secureStorage)
        }
    }

    @Provides
    @Singleton
    fun provideConnectivityManager(@ApplicationContext context: Context): ConnectivityManager {
        return context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }

    @Provides
    @Singleton
    fun provideLocationManager(@ApplicationContext context: Context): android.location.LocationManager {
        return context.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
    }

    @Provides
    @Singleton
    fun provideConnectivityObserver(@ApplicationContext context: Context): ConnectivityObserver {
        return ConnectivityObserver(context)
    }

    @Provides
    @Singleton
    fun provideLocationServicesObserver(@ApplicationContext context: Context): LocationServiceObserver {
        return LocationServiceObserver(context)
    }

    @Provides
    @Singleton
    fun provideTokenAuthenticator(
        secureStorage: SecureStorage,
        apiService: Provider<ApiService>,
        errorHandler: ErrorHandler,
        @ApplicationContext context: Context,
        socketManager: Provider<SocketManager>
    ): TokenAuthenticator {
        return TokenAuthenticator(secureStorage, apiService, context, socketManager, errorHandler)
    }
}
