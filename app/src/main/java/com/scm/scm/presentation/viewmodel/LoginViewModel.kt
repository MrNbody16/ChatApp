package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.encryption.sha256
import com.scm.scm.network.ScmRepository
import com.scm.scm.network.model.ExceptionResponse
import com.scm.scm.network.model.LoginRequest
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class LoginViewModel(
    private val context : Context ,
    private val netRepo: ScmRepository
) : ViewModel() {

    enum class LogInStates {
        NONE, WRONG_CREDENTIALS, APPROVED, ACTIVATE, LOADING , ERROR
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
            try {
                val reqRes = netRepo.login(LoginRequest(password = pass, username = username))
                if(reqRes == null) {
                    _verificationState.value = LogInStates.ERROR
                    return@launch
                }
                DataStoreActions.saveJwt(context , reqRes.token)
                if (reqRes.action.equals("/api/auth/activate")) {
                    // wee needed to activate
                    this@LoginViewModel.username = username
                    this@LoginViewModel.pass = pass
                    _verificationState.value = LogInStates.ACTIVATE
                } else if (reqRes.action.equals("/api/me")) { // login approved


                    delay(100)
                    val sessionList = netRepo.sessions()

                    if(sessionList == null){
                        _verificationState.value = LogInStates.ERROR
                        return@launch
                    }
                    if(sessionList.session.isEmpty()) {
                        _verificationState.value = LogInStates.ERROR
                        return@launch
                    }

                    val androidSession = sessionList.session.find { it.platform == "android" }
                    if(androidSession == null) {
                        _verificationState.value = LogInStates.ERROR
                        return@launch
                    }

                    val finalLogin = netRepo.login(LoginRequest(password = pass, username = username , sessionId = androidSession.sessionid))
                    if(finalLogin == null) {
                        _verificationState.value = LogInStates.ERROR
                        return@launch
                    }
                    DataStoreActions.saveJwt(context , finalLogin.token)
                    DataStoreActions.saveSessionId(context , androidSession.sessionid)
                    DataStoreActions.saveCredentials(context , username , pass)
                    DataStoreActions.saveMasterKey(context , sha256("$username$pass"))
                    _verificationState.value = LogInStates.APPROVED
                }
            } catch (e : ExceptionResponse) {
                if(e.status != 401) {
                    _verificationState.value = LogInStates.ERROR
                    Logger.e("LoginScreen" , "Error while requesting" , e)
                } else
                    _verificationState.value = LogInStates.WRONG_CREDENTIALS
            }
        }
    }

    fun onMoveToActivate() {
        _verificationState.value = LogInStates.NONE
    }



}