package com.scm.scm.presentation.viewmodel.factories

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.network.ScmRepository
import com.scm.scm.presentation.viewmodel.MainScreenViewModel

class MainScreenVwFactory(
    private val context: Context,
    private val dbRepo: MainVmRepo,
    private val remoteRepo: ScmRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainScreenViewModel(context, dbRepo, remoteRepo) as T
    }
}