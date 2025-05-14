package com.scm.scm.presentation.viewmodel.factories

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scm.scm.network.ScmRepository
import com.scm.scm.presentation.viewmodel.ActivateViewModel

class ActivateVmFactory(
    private val context : Context ,
    private val username : String ,
    private val netRepo : ScmRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ActivateViewModel(context , netRepo , username) as T
    }
}