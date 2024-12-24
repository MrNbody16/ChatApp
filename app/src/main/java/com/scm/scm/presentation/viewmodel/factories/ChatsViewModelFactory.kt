package com.scm.scm.presentation.viewmodel.factories

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.presentation.viewmodel.ChatsViewModel

class ChatsViewModelFactory(
    private val chatId : String ,
    private val context : Context ,
    private val chatsRepo : ChatsRepo
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatsViewModel::class.java))
            return ChatsViewModel(context , chatId , chatsRepo) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}