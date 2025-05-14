package com.scm.scm.network

import com.scm.scm.network.model.ActivateRequest
import com.scm.scm.network.model.ActivateResponse
import com.scm.scm.network.model.CreateRequest
import com.scm.scm.network.model.CreateResponse
import com.scm.scm.network.model.LoginRequest
import com.scm.scm.network.model.LoginResponse
import com.scm.scm.network.model.MeResponse
import com.scm.scm.network.model.RequestRequest
import com.scm.scm.network.model.RequestResponse
import com.scm.scm.network.model.ZstageRequest
import com.scm.scm.network.model.ZstageResponse
import com.scm.scm.network.model.sendRequest
import com.scm.scm.network.model.sendResponse
import com.scm.scm.network.model.verifyRequest
import com.scm.scm.network.model.verifyResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/activate")
    suspend fun activate(@Body activateRequest: ActivateRequest): Response<ActivateResponse>

    @POST("session/create")
    suspend fun create(@Body createRequest: CreateRequest): Response<CreateResponse>

    @POST("session/request")
    suspend fun request(@Body request: RequestRequest): Response<RequestResponse>

    @POST("chat/request/zstage")
    suspend fun zstage(@Body zstageRequest: ZstageRequest): Response<ZstageResponse>


    @POST("chat/verify")
    suspend fun request(@Body verifyRequest: verifyRequest): Response<verifyResponse>


    @POST("message/send")
    suspend fun send(@Body sendRequest: sendRequest): Response<sendResponse>

    @GET("me")
    suspend fun getUserData(): Response<MeResponse>







}