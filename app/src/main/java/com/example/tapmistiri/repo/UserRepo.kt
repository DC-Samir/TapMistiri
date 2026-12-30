package com.example.tapmistiri.repo

import com.example.tapmistiri.model.PublicProfileModel
import com.example.tapmistiri.model.UserModel
import com.google.firebase.auth.FirebaseUser

interface UserRepo {
    fun login(email: String, password: String, callback: (Boolean, String) -> Unit)
    fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit)
    fun addUserToDatabase(userId: String, userModel: UserModel, callback: (Boolean, String) -> Unit)
    fun forgotPassword(email: String, callback: (Boolean, String) -> Unit)
    fun getCurrentUser(): FirebaseUser?
    fun getUserFromDatabase(userId: String, callback: (UserModel?, String) -> Unit)
    fun updateUserProfile(userId: String, updateData: Map<String, Any>, callback: (Boolean, String) -> Unit)
    fun getPublicProfiles(callback: (List<PublicProfileModel>?, String) -> Unit)
    fun logout(callback: () -> Unit)
}
