package com.scm.scm.domain.model

import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.FileItemEntity

data class UiMessageModel(
    val messageModel : MessageModel,
    var senderInfo : ProfiledUser,
    var file: List<FileItemEntity>?= null ,
    var replayMessage : MessageModel? = null ,
    var replaySenderInfo : ProfiledUser?=null
) {
    override fun equals(other: Any?): Boolean {
        if(this === other ) return true
        if(other !is UiMessageModel) return false
        return messageModel == other.messageModel &&
                senderInfo == other.senderInfo &&
                file == other.file
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + messageModel.hashCode()
        result = 31 * result + senderInfo.hashCode()
        result = 31 * result + (file?.hashCode() ?: 0)
        return result
    }
}
