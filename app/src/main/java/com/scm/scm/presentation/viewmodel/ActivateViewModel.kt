package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.utils.ext.storeCredentials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class ActivateViewModel(
    private val context : Context ,
    private val username : String
) : ViewModel() {


    private val _verificationStates = MutableStateFlow(0)
    val verificationStates = _verificationStates.asStateFlow() // 0 means no states , 1 means activate success , 2 means network issues and -1 loading

    private val _usernameState = MutableStateFlow(username)
    val usernameState = _usernameState.asStateFlow()


    fun onActivateRequest(name : String , newPass : String) {
        _verificationStates.value = -1
        viewModelScope.launch(Dispatchers.IO) {
            delay(3000)
            // store the
            val random = Random.nextBoolean()
            if(random) {
                // login success
                // store credentials
                context.storeCredentials(username , newPass)
                _verificationStates.value = 1
            } else {
                _verificationStates.value = 2
            }
        }
    }







}