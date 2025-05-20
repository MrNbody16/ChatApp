package com.scm.scm.domain.model

sealed class UiState {
    class Loading : UiState()
    data class Success(val data : String) : UiState()
    data class Error(val data : String) : UiState()
}