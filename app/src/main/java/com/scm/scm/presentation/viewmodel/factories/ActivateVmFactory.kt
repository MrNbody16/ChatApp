package com.scm.scm.presentation.viewmodel.factories

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scm.scm.presentation.viewmodel.ActivateViewModel

class ActivateVmFactory(
    private val context : Context ,
    private val username : String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ActivateViewModel(context , username) as T
    }
}