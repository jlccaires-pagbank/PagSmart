package com.jlccaires.pagsmart.data.session

import com.jlccaires.pagsmart.domain.model.User
import org.koin.core.annotation.Single

@Single
class SessionManager {
    var token: String? = null
    var currentUser: User? = null

    fun isLoggedIn() = token != null

    fun clear() {
        token = null
        currentUser = null
    }
}
