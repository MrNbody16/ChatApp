package com.scm.scm.domain.repository

import com.scm.scm.domain.model.User

interface UserRepository {
    suspend fun getUser(): User
}