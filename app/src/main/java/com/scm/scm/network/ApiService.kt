package com.scm.scm.network

import com.scm.scm.network.model.ActivateRequest
import com.scm.scm.network.model.ActivateResponse
import com.scm.scm.network.model.ChatListResponse
import com.scm.scm.network.model.CreateNewSessionRequest
import com.scm.scm.network.model.CreateNewSessionResponse
import com.scm.scm.network.model.LoginRequest
import com.scm.scm.network.model.LoginResponse
import com.scm.scm.network.model.MeResponse
import com.scm.scm.network.model.MessagesRequest
import com.scm.scm.network.model.MessagesResponse
import com.scm.scm.network.model.RequestNewChatRequest
import com.scm.scm.network.model.RequestNewChatResponse
import com.scm.scm.network.model.ZstageRequest
import com.scm.scm.network.model.ZstageResponse
import com.scm.scm.network.model.NewMessageRequest
import com.scm.scm.network.model.SendNewMessageRequest
import com.scm.scm.network.model.SendNewMessageResponse
import com.scm.scm.network.model.SessionListResponse
import com.scm.scm.network.model.VerifyNewChatRequest
import com.scm.scm.network.model.VerifyNewChatResponse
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
    suspend fun createNewSession(@Body createRequest: CreateNewSessionRequest): Response<CreateNewSessionResponse>

    @POST("chat/request")
    suspend fun requestNewChat(@Body request: RequestNewChatRequest): Response<RequestNewChatResponse>

    @POST("chat/request/zstage")
    suspend fun zstage(@Body zstageRequest: ZstageRequest): Response<ZstageResponse>

    @POST("chat/verify")
    suspend fun verifyNewChatRequest(@Body verifyRequest: VerifyNewChatRequest): Response<VerifyNewChatResponse>

    @POST("message/send")
    suspend fun sendNewMessage(@Body sendRequest: SendNewMessageRequest): Response<SendNewMessageResponse>

    @POST("message/list")
    suspend fun messages(@Body messages : MessagesRequest) : Response<MessagesResponse>

    @GET("me")
    suspend fun getUserData(): Response<MeResponse>

    @GET("session/list")
    suspend fun sessionList() : Response<SessionListResponse>


    @GET("chat/list")
    suspend fun chats() : Response<ChatListResponse>






}