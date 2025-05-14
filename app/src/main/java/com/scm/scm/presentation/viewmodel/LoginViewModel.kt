package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.Application
import com.scm.scm.Application.NetworkController
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.ext.storeCredentials
import com.scm.scm.utils.ext.storeJwt
import com.scm.scm.utils.ext.storeSessionId
import com.scm.scm.utils.generateRandomString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random
import kotlin.random.nextInt

class LoginViewModel(private val context : Context) : ViewModel() {

    enum class LogInStates {
        NONE, WRONG_CREDENTIALS, APPROVED, ACTIVATE, LOADING
    }

    private val _verificationState = MutableStateFlow(LogInStates.NONE)
    val verificationState = _verificationState.asStateFlow()

    private var username : String = ""
    private var pass : String = ""
    private var session : String = ""
    private var newPassword : String? = null

    fun onConfirmLogin(username : String, pass : String) {
        _verificationState.value = LogInStates.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            delay(3000)
            var result = Random.nextInt(0 , 2) // if we need activate
            val resultResponse = generateRandomString(145)
            result = 0
            if(result == 0) {
                // wee needed to activate
                this@LoginViewModel.username = username
                this@LoginViewModel.pass = pass
                (context.applicationContext as Application).networkController.token = resultResponse
                context.storeJwt(resultResponse)
                _verificationState.value  = LogInStates.ACTIVATE
            } else if (result == 1) { // login approved
                context.storeCredentials(username , pass)
                val resultResponseJwt = generateRandomString(145)
                val sessionId = UUID.randomUUID().toString()
                with((context.applicationContext as Application).networkController) {
                    token = resultResponseJwt
                    session = sessionId
                    context.storeJwt(token)
                    context.storeSessionId(sessionId)
                }
                _verificationState.value = LogInStates.APPROVED
            } else { // credential failed
                _verificationState.value = LogInStates.WRONG_CREDENTIALS
            }
        }
    }

    fun onMoveToActivate() {
        _verificationState.value = LogInStates.NONE
    }



}