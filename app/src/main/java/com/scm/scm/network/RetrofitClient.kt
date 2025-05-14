package com.scm.scm.network

import com.scm.scm.utils.Initialize
import com.scm.scm.utils.Initialize.okHttpClient
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object RetrofitClient {

    object Constants {
        val BASE_URL = "https://195.160.221.79:18000/api/"
    }




    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(Constants.BASE_URL)
        .client(Initialize.okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()


    val apiService: ApiService = retrofit.create(ApiService::class.java)

}