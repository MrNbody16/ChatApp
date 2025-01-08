package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.model.UserEntity
import com.scm.scm.data.repository.ContactsRepo
import com.scm.scm.domain.model.UiUserModel
import com.scm.scm.utils.Logger
import com.scm.scm.utils.generateRandomString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ContactsViewModel(
    private val context : Context
) : ViewModel() {
    private val repo = ContactsRepo(context)


    private val _contacts = MutableStateFlow(emptyList<UiUserModel>())
     val contacts = _contacts.asStateFlow()


    init {
        viewModelScope.launch(Dispatchers.IO) {
            repo.getAllContacts().collect {
                val nonRe = mutableListOf<UiUserModel>()
                val sorted = it.sortedBy { it.user.name }
                sorted.forEach { sort ->
                    if(nonRe.find { it.user.uuid == sort.user.uuid } == null)
                        nonRe.add(sort)
                }
                _contacts.value =nonRe
            }
        }
    }



    fun addNewContact(name : String , lastname : String = "" , scmNumber : String) {
        viewModelScope.launch(Dispatchers.IO){
            repo.newContact(UserEntity(
                uuid = UUID.randomUUID().toString(),
                name = "$name $lastname",
                username = name + generateRandomString(3),
                publicKey = "",
                profilePicFileId = 2,
                isContacted = true,
                scmNumber = scmNumber,
            ))
        }
    }

    fun newGroup() {

    }

    fun newChannel() {

    }




}