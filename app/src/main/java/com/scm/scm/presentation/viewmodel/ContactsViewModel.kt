package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.data.repository.ContactsRepo
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.ECDHUtils
import com.scm.scm.network.model.ExceptionResponse
import com.scm.scm.presentation.activities.MainActivity
import com.scm.scm.utils.Logger
import com.scm.scm.utils.generateColoredBitmap
import com.scm.scm.utils.generateRandomString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ContactsViewModel(
    private val context : Context
) : ViewModel() {


    enum class AddContactStages {
        ZSTAGE , ZSTAGE_FAILED , REQUEST , PENDING , FAILED , NONE
    }

    private val repo = ContactsRepo(context)
    private val _addNewContactStage = MutableStateFlow(AddContactStages.NONE)
    val addNewContactStage = _addNewContactStage.asStateFlow()

    private val _contacts = MutableStateFlow(emptyList<ProfiledUser>())
     val contacts = _contacts.asStateFlow()


    init {
        viewModelScope.launch(Dispatchers.IO) {
            repo.getAllContacts().collect {
                val nonRe = mutableListOf<ProfiledUser>()
                val sorted = it.sortedBy { it.user.name }
                sorted.forEach { sort ->
                    if(nonRe.find { it.user.scmNumber == sort.user.scmNumber } == null)
                        nonRe.add(sort)
                }
                _contacts.value =nonRe
            }
        }
    }


    fun startAddingContact() {
        _addNewContactStage.value = AddContactStages.NONE
    }



    fun addNewContact(name : String , lastname : String = "" , scmNumber : String) {
        viewModelScope.launch(Dispatchers.IO){
            try {
                _addNewContactStage.value = AddContactStages.ZSTAGE
                val zstageRes = repo.requestZStage(scmNumber)
                if(zstageRes == null){
                    _addNewContactStage.value = AddContactStages.ZSTAGE_FAILED
                    return@launch
                }
                _addNewContactStage.value = AddContactStages.REQUEST
                val me = (context as MainActivity).me.value
                val peerPublic = ECDHUtils.decodePublicKeyFromBase64(zstageRes.public)
                val myPrivate = ECDHUtils.decodePrivateKeyFromBase64(me.private)
                val sharedSecret = ECDHUtils.generateSharedSecret(myPrivate , peerPublic)
                val aesKey = ECDHUtils.deriveAesKeyFromSecret(sharedSecret)
                val random = generateRandomString(15)
                val encryptedRandom = ECDHUtils.encryptWithAes(aesKey , random)
                val newChatRes = repo.requestChat(scmNumber , encryptedRandom)
                if(newChatRes == null) {
                    // for now we only display failed status
                    _addNewContactStage.value = AddContactStages.FAILED
                    return@launch
                }
               val newUserEntity = UserEntity(
                   name = "$name $lastname" ,
                   publicKey = zstageRes.public ,
                   scmNumber = scmNumber ,
                   username = name ,
                   isContacted = UserEntity.ContactStates.PENDING ,
               )
                val newUser = repo.newContact(newUserEntity)
                val newChatInsert = repo.createNewLocalChat(
                    ChatEntity(
                        chatId = newChatRes.chatId,
                        chatName = name,
//                        participants = listOf(newUserEntity.scmNumber,(context as MainActivity).me.value.number), changed form this to bottom
                        participants = listOf((context as MainActivity).me.value.uuid), // we have to add the peer user id later on
                        type = ChatEntity.Type.PEER,
                        state = ChatEntity.State.PENDING,
                        creator = (context as MainActivity).me.value.uuid,
                        random = random
                    ))
                val generatedColor =  BitMapSpecsEntity.extractBitmapSpecs(
                    bitmap = generateColoredBitmap(width = 240, height = 240),
                    relatedId = newChatRes.chatId ,
                    purpose = BitMapSpecsEntity.Purpose.PROFILE
                )
                // fix the color and profile items
                repo.addProfiles(bitMapSpecsEntity = generatedColor.copy(bitmapRelatedId = newUserEntity.scmNumber)) // what about here ???
                repo.addProfiles(bitMapSpecsEntity = generatedColor)
                if(newUser > 0 && newChatInsert > 0) {
                    _addNewContactStage.value = AddContactStages.PENDING
                } else {
                    Logger.e("ContactsViewModel" , "insert values" , Exception("on or both of the newChat insert results are less than 0"))
                }
            } catch (e : ExceptionResponse) {
                if(e.status == 400) {
                    _addNewContactStage.value = AddContactStages.ZSTAGE_FAILED
                } else {
                    _addNewContactStage.value = AddContactStages.FAILED
                    Logger.e("ContactsViewModel" , "Adding new chat" , e)
                }
            }
        }
    }

    fun newGroup() {

    }

    fun newChannel() {

    }




}