package com.scm.scm.presentation.viewmodel.factories

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scm.scm.Application
import com.scm.scm.data.repository.SettingsRepo
import com.scm.scm.presentation.viewmodel.SettingsViewModel

class SettingsVmFactory(private val context: Context) : ViewModelProvider.Factory{
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SettingsViewModel(context , SettingsRepo(context)) as T
    }
}