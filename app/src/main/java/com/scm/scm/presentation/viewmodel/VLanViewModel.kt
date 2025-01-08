package com.scm.scm.presentation.viewmodel

import android.content.Context
import android.icu.util.Calendar
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.model.VLanEntity
import com.scm.scm.data.repository.VLanRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.launch

class VLanViewModel(
    private val context: Context
) : ViewModel() {
    private val repo = VLanRepo(context)

    private val _vlans = MutableStateFlow(emptyList<VLanEntity>())
    val vlans = _vlans.asStateFlow()
    private val _activeVLan = MutableStateFlow<VLanEntity?>(null)
    val activeVLan = _activeVLan.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repo.getAllVLands().collect {
                val mutable = it.toMutableList()
                _activeVLan.value = it.find { it.status }
                val final = mutableListOf<VLanEntity>()
                if (_activeVLan.value != null) {
                    mutable.remove(_activeVLan.value)
                    final.add(_activeVLan.value!!)
                }
                final.addAll(mutable.sortedByDescending { it.lastConnection.time})
                _vlans.value = final
            }
        }
    }


    fun activateVLan(vLan: VLanEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val calendar = Calendar.getInstance()
            if (_activeVLan.value != null) {
                _activeVLan.value!!.also {
                    it.status = false
                    it.lastConnection = calendar.time
                }
                repo.updateVLan(_activeVLan.value!!)
            }
            vLan.status = true
            vLan.lastConnection = calendar.time
            repo.updateVLan(vLan)
        }
    }


}