package com.scm.scm.presentation.viewmodel

import android.content.Context
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.ECDHUtils
import com.scm.scm.encryption.ECDSAUtils
import com.scm.scm.encryption.sha256
import com.scm.scm.network.ScmRepository
import com.scm.scm.network.model.ActivateRequest
import com.scm.scm.network.model.LoginRequest
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ActivateViewModel(
    private val context : Context ,
    private val netRepo : ScmRepository,
    private val username : String
) : ViewModel() {


    private val _verificationStates = MutableStateFlow(0)
    val verificationStates = _verificationStates.asStateFlow() // 0 means no states , 1 means activate success , 2 means network issues and -1 loading // 3 activate success but cant login some how

    private val _usernameState = MutableStateFlow(username)
    val usernameState = _usernameState.asStateFlow()


    fun onActivateRequest(name : String , newPass : String) {
        _verificationStates.value = -1
        viewModelScope.launch(Dispatchers.IO) {
            try {

                val keyPairs = ECDSAUtils.generateECDSAKeyPair()
                val base64Public = ECDHUtils.encodePublicKeyToBase64(keyPairs.public)
                val encPrivate = AES256CBC.encrypt(ECDHUtils.encodePrivateKeyToBase64(keyPairs.private), sha256("$username$newPass"))
                val reqRes = netRepo.activate(
                    ActivateRequest(
                        deviceId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID),
                        name = name,
                        password = newPass,
                        platform = "android",
                        private = encPrivate,
                        public = base64Public
                    )
                )
                if (reqRes == null) {
                    _verificationStates.value = 2
                    return@launch
                }

                // now we have to login again
                try {
                    val loginRes = netRepo.login(LoginRequest(password = newPass, username = username, sessionId = reqRes.sessionId))
                    if(loginRes ==null) {
                        _verificationStates.value = 3
                        return@launch
                    }
                    DataStoreActions.saveJwt(context , loginRes.token)
                    DataStoreActions.saveScmNumber(context , reqRes.number)
                    DataStoreActions.saveUserId(context , reqRes.uuid)
                    DataStoreActions.saveSessionId(context , reqRes.sessionId)
                    // we have to store the keys in base64 format so that we can use them later on easier
                    DataStoreActions.savePublic(context , base64Public)
                    DataStoreActions.savePrivate(context , ECDHUtils.encodePrivateKeyToBase64(keyPairs.private))
                    DataStoreActions.saveMasterKey(context , sha256("$username$newPass"))
                    DataStoreActions.saveCredentials(context , username , newPass)
                }catch (login : Exception) {
                    Logger.e("ActivateScreen" , "Login after activate" , login)
                    _verificationStates.value = 3
                    return@launch
                }
                _verificationStates.value = 1
            } catch (e : Exception) {
                Logger.e("ActivateScreen" , "Error while activating" , e)
                _verificationStates.value = 2
            }
        }
    }
}