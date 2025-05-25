package com.scm.scm.network

import android.util.Log
import com.scm.scm.network.model.ActivateRequest
import com.scm.scm.network.model.ActivateResponse
import com.scm.scm.network.model.ChatListResponse
import com.scm.scm.network.model.LoginRequest
import com.scm.scm.network.model.LoginResponse
import com.scm.scm.network.model.MeResponse
import com.scm.scm.network.model.MessagesRequest
import com.scm.scm.network.model.MessagesResponse
import com.scm.scm.network.model.SendNewMessageRequest
import com.scm.scm.network.model.SendNewMessageResponse
import com.scm.scm.network.model.SessionListResponse
import com.scm.scm.network.model.VerifyNewChatRequest
import com.scm.scm.network.model.VerifyNewChatResponse
import com.scm.scm.utils.exceptionResponse
import retrofit2.Response

class ScmRepository(
    private val apiService: ApiService
) {
    suspend fun login(loginRequest: LoginRequest) : LoginResponse?{
        val response = apiService.login(loginRequest)
        return if(response.isSuccessful){
            response.body()
        }else{
            throw response.errorBody().exceptionResponse()
        }
    }
    suspend fun activate(activateRequest: ActivateRequest) : ActivateResponse?{
        val response = apiService.activate(activateRequest)
        return if(response.isSuccessful){
            response.body()
        }else{
            throw response.errorBody().exceptionResponse()
        }
    }
    suspend fun getMe() : MeResponse?{
        val response = apiService.getUserData()
        return if(response.isSuccessful){
            response.body()
        }else{
            throw response.errorBody().exceptionResponse()
        }
    }

    suspend fun sessions() : SessionListResponse?{
        val response = apiService.sessionList()
        return if(response.isSuccessful){
            response.body()
        }else{
            throw response.errorBody().exceptionResponse()
        }
    }

    suspend fun verify(verify : VerifyNewChatRequest) : VerifyNewChatResponse? {
        return with(apiService.verifyNewChatRequest(verify)) {
            if(isSuccessful)
                body()
            else
                throw errorBody().exceptionResponse()
        }
    }

    suspend fun sendMessage(sendNewMessageRequest: SendNewMessageRequest) : SendNewMessageResponse? {
        return with(apiService.sendNewMessage(sendNewMessageRequest)) {
            if(isSuccessful)
                body()
            else
                throw errorBody().exceptionResponse()
        }
    }


    suspend fun chats() : ChatListResponse? {
        return with(apiService.chats()) {
            if (isSuccessful)
                body()
            else
                throw errorBody().exceptionResponse()
        }
    }

    suspend fun messages(chatId : String ) : MessagesResponse? {
        return with(apiService.messages(MessagesRequest(chatId))) {
            if(isSuccessful)
                body()
            else
                throw errorBody().exceptionResponse()
        }
    }



}