package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.Application
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.repository.SettingsRepo
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.presentation.activities.MainActivity
import com.scm.scm.utils.data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class SettingsViewModel(
    val  context: Context,
    repo : SettingsRepo
) : ViewModel() {

    val mainUser = (context as MainActivity).me
    private val _mainUserProfile = MutableStateFlow<FileItemEntity?>(null)
    private val _profileBitmapColors = MutableStateFlow(emptyList<BitMapSpecsEntity>())
    private val _mainUserStatus = MutableStateFlow(if (Random.nextBoolean()) "Online" else "Offline")
    val userStatus = _mainUserStatus.asStateFlow()

    val mainUserProfile = combine(_mainUserProfile, _profileBitmapColors) { mup, pbc ->
        ProfileModel(file = mup, bitSpecs = pbc.find { it.bitmapRelatedId == mainUser.value.number })
    }.distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            ProfileModel(
                bitSpecs = BitMapSpecsEntity.extractBitmapSpecs(
                    relatedId = mainUser.value.number,
                    purpose = BitMapSpecsEntity.Purpose.PROFILE
                )
            )
        )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            launch {
                repo.getFileAsFlow(mainUser.value.number, FileItemEntity.Purpose.PROFILE).collect {
                    _mainUserProfile.value = it
                }
            }
            launch {
                repo.profileBitmapColors().collect {
                    _profileBitmapColors.value = it
                }
            }
        }
    }


}