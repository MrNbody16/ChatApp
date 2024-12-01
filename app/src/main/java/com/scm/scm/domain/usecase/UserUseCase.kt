package com.scm.scm.domain.usecase

import com.scm.scm.domain.repository.UserRepository

class UserUseCase(private val userRepository: UserRepository) {
    suspend fun getUser() = userRepository.getUser()
}