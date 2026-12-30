package com.example.tapmistiri.viewmodel

import androidx.lifecycle.ViewModel
import com.example.tapmistiri.model.PublicProfileModel
import com.example.tapmistiri.model.UserModel
import com.example.tapmistiri.repo.UserRepo
import com.example.tapmistiri.repo.UserRepoImpl
import com.google.firebase.auth.FirebaseUser

class UserViewModel(
    private val repo: UserRepo = UserRepoImpl()
) : ViewModel() {

    fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            callback(false, "Please fill in all fields.")
            return
        }

        repo.login(email.trim(), password, callback)
    }

    fun register(
        name: String,
        email: String,
        phone: String,
        role: String,
        area: String,
        address: String,
        password: String,
        confirmPassword: String,
        callback: (Boolean, String) -> Unit
    ) {
        if (name.isBlank() || email.isBlank() || phone.isBlank() || role.isBlank() ||
            area.isBlank() || address.isBlank() || password.isBlank() || confirmPassword.isBlank()
        ) {
            callback(false, "Please fill in all fields.")
            return
        }

        if (password.length < 6) {
            callback(false, "Password must be at least 6 characters long.")
            return
        }

        if (password != confirmPassword) {
            callback(false, "Passwords do not match.")
            return
        }

        // Store role in lowercase
        val lowercaseRole = role.trim().lowercase()

        repo.register(email.trim(), password) { isSuccess, message, uid ->
            if (isSuccess && uid.isNotEmpty()) {
                val userModel = UserModel(
                    id = uid,
                    name = name.trim(),
                    email = email.trim(),
                    phone = phone.trim(),
                    role = lowercaseRole,
                    area = area.trim(),
                    address = address.trim()
                )
                repo.addUserToDatabase(uid, userModel, callback)
            } else {
                callback(false, message)
            }
        }
    }

    fun forgotPassword(email: String, callback: (Boolean, String) -> Unit) {
        if (email.isBlank()) {
            callback(false, "Please enter your email address.")
            return
        }
        repo.forgotPassword(email.trim(), callback)
    }

    fun getCurrentUser(): FirebaseUser? {
        return repo.getCurrentUser()
    }

    fun getUserProfile(userId: String, callback: (UserModel?, String) -> Unit) {
        repo.getUserFromDatabase(userId, callback)
    }

    fun updateUserProfile(
        userId: String,
        name: String,
        phone: String,
        area: String,
        address: String,
        role: String = "",
        callback: (Boolean, String) -> Unit
    ) {
        if (name.isBlank() || phone.isBlank() || area.isBlank() || address.isBlank()) {
            callback(false, "Please fill in all fields.")
            return
        }

        val updateData = mutableMapOf<String, Any>(
            "name" to name.trim(),
            "phone" to phone.trim(),
            "area" to area.trim(),
            "address" to address.trim()
        )
        if (role.isNotBlank()) {
            updateData["role"] = role.trim().lowercase()
        }

        repo.updateUserProfile(userId, updateData, callback)
    }

    fun getPublicProfiles(callback: (List<PublicProfileModel>?, String) -> Unit) {
        repo.getPublicProfiles(callback)
    }

    fun logout(callback: () -> Unit) {
        repo.logout(callback)
    }
}
