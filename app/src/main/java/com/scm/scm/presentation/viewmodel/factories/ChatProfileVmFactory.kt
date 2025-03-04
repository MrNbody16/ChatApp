package com.scm.scm.presentation.viewmodel.factories

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scm.scm.data.datasource.local.db.views.ProfiledChat
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.presentation.viewmodel.ChatProfileViewModel

class ChatProfileVmFactory(private val  profileChat: ProfiledChat, private val  status : String, private val context : Context, private val chatsRepo: ChatsRepo ) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ChatProfileViewModel(profileChat = profileChat  , statusStr = status , context = context , chatsRepo = chatsRepo ) as T
    }
}