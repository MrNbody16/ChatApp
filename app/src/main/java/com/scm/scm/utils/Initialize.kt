package com.scm.scm.utils

import android.content.Context
import android.util.Log
import com.scm.scm.network.ApiService
import com.scm.scm.network.RetrofitClient
import com.scm.scm.network.ScmRepository
import com.scm.scm.network.model.AuthInterceptor
import okhttp3.OkHttpClient
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object Initialize {
    private const val TIMEOUT = 30L

    lateinit var apiService: ApiService
    lateinit var stvpRepository: ScmRepository
    lateinit var  okHttpClient : OkHttpClient


    // Unsafe SSL configuration (for untrusted certificates)
    internal fun getUnsafeSslSocketFactory(): SSLSocketFactory {
        val trustAllCerts = arrayOf<TrustManager>(
            object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
                override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            }
        )

        val sslContext = SSLContext.getInstance("SSL")
        sslContext.init(null, trustAllCerts, SecureRandom())
        return sslContext.socketFactory
    }

    internal fun getUnsafeTrustManager(): X509TrustManager {
        return object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        }
    }



    fun provide(context: Context){
        Log.d("Initialize", "Initializing dependencies") // for testing
        okHttpClient = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT, TimeUnit.SECONDS)
            .sslSocketFactory(getUnsafeSslSocketFactory(), getUnsafeTrustManager()) // SSL configuration
            .hostnameVerifier { _, _ -> true } // Accept any hostname
            .addInterceptor(AuthInterceptor(context))
            .build()
        apiService = RetrofitClient.apiService
        stvpRepository = ScmRepository(apiService)

    }

}