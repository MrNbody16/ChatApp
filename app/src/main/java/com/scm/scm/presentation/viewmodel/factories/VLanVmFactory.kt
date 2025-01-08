package com.scm.scm.presentation.viewmodel.factories

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scm.scm.presentation.viewmodel.ContactsViewModel
import com.scm.scm.presentation.viewmodel.VLanViewModel

class VLanVmFactory (
    private val context: Context,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VLanViewModel::class.java))
            return VLanViewModel(context) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}