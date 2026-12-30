package com.example.tapmistiri.repo

import com.example.tapmistiri.model.PublicProfileModel
import com.example.tapmistiri.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase

class UserRepoImpl(
    private val authProvider: () -> FirebaseAuth? = {
        try {
            FirebaseAuth.getInstance()
        } catch (_: Exception) {
            null
        }
    },
    private val databaseProvider: () -> FirebaseDatabase? = {
        try {
            FirebaseDatabase.getInstance()
        } catch (_: Exception) {
            null
        }
    }
) : UserRepo {

    private val auth: FirebaseAuth?
        get() = authProvider()

    private val database: FirebaseDatabase?
        get() = databaseProvider()

    override fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            callback(false, "Firebase Auth unavailable")
            return
        }
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Login successful")
                } else {
                    val errorMsg = task.exception?.localizedMessage ?: "Login failed"
                    callback(false, errorMsg)
                }
            }
    }

    override fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            callback(false, "Firebase Auth unavailable", "")
            return
        }
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = firebaseAuth.currentUser?.uid ?: ""
                    callback(true, "Registration successful", uid)
                } else {
                    val errorMsg = task.exception?.localizedMessage ?: "Registration failed"
                    callback(false, errorMsg, "")
                }
            }
    }

    override fun addUserToDatabase(
        userId: String,
        userModel: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        val db = database
        if (db == null) {
            callback(false, "Firebase Database unavailable")
            return
        }
        db.getReference("users").child(userId).setValue(userModel)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val publicData = mapOf(
                        "name" to userModel.name,
                        "role" to userModel.role.lowercase(),
                        "area" to userModel.area
                    )
                    db.getReference("publicProfiles").child(userId).setValue(publicData)
                        .addOnCompleteListener { publicTask ->
                            if (publicTask.isSuccessful) {
                                callback(true, "User registered successfully")
                            } else {
                                val errorMsg = publicTask.exception?.localizedMessage ?: "Failed to save public profile"
                                callback(false, errorMsg)
                            }
                        }
                } else {
                    val errorMsg = task.exception?.localizedMessage ?: "Failed to save user data"
                    callback(false, errorMsg)
                }
            }
    }

    override fun forgotPassword(email: String, callback: (Boolean, String) -> Unit) {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            callback(false, "Firebase Auth unavailable")
            return
        }
        firebaseAuth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, "Password reset email sent successfully")
                } else {
                    val errorMsg = task.exception?.localizedMessage ?: "Failed to send reset email"
                    callback(false, errorMsg)
                }
            }
    }

    override fun getCurrentUser(): FirebaseUser? {
        return auth?.currentUser
    }

    override fun getUserFromDatabase(userId: String, callback: (UserModel?, String) -> Unit) {
        val db = database
        if (db == null) {
            callback(null, "Firebase Database unavailable")
            return
        }
        db.getReference("users").child(userId).get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val snapshot = task.result
                    val userModel = snapshot.getValue(UserModel::class.java)
                    if (userModel != null) {
                        val publicData = mapOf(
                            "name" to userModel.name,
                            "role" to userModel.role.lowercase(),
                            "area" to userModel.area
                        )
                        db.getReference("publicProfiles").child(userId).setValue(publicData)
                        callback(userModel, "Success")
                    } else {
                        callback(null, "User details not found")
                    }
                } else {
                    val errorMsg = task.exception?.localizedMessage ?: "Failed to fetch user data"
                    callback(null, errorMsg)
                }
            }
    }

    override fun updateUserProfile(
        userId: String,
        updateData: Map<String, Any>,
        callback: (Boolean, String) -> Unit
    ) {
        val db = database
        if (db == null) {
            callback(false, "Firebase Database unavailable")
            return
        }
        db.getReference("users").child(userId).updateChildren(updateData)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val publicUpdateData = mutableMapOf<String, Any>()
                    if (updateData.containsKey("name")) publicUpdateData["name"] = updateData["name"]!!
                    if (updateData.containsKey("role")) publicUpdateData["role"] = (updateData["role"] as String).lowercase()
                    if (updateData.containsKey("area")) publicUpdateData["area"] = updateData["area"]!!

                    if (publicUpdateData.isNotEmpty()) {
                        db.getReference("publicProfiles").child(userId).updateChildren(publicUpdateData)
                            .addOnCompleteListener { publicTask ->
                                if (publicTask.isSuccessful) {
                                    callback(true, "Profile updated successfully")
                                } else {
                                    val errorMsg = publicTask.exception?.localizedMessage ?: "Failed to update public profile"
                                    callback(false, errorMsg)
                                }
                            }
                    } else {
                        callback(true, "Profile updated successfully")
                    }
                } else {
                    val errorMsg = task.exception?.localizedMessage ?: "Failed to update profile"
                    callback(false, errorMsg)
                }
            }
    }

    override fun getPublicProfiles(callback: (List<PublicProfileModel>?, String) -> Unit) {
        val db = database
        if (db == null) {
            callback(null, "Firebase Database unavailable")
            return
        }
        db.getReference("publicProfiles").get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val snapshot = task.result
                    val profilesList = mutableListOf<PublicProfileModel>()
                    for (child in snapshot.children) {
                        val id = child.key ?: ""
                        val name = child.child("name").getValue(String::class.java) ?: ""
                        val role = child.child("role").getValue(String::class.java) ?: ""
                        val area = child.child("area").getValue(String::class.java) ?: ""
                        profilesList.add(PublicProfileModel(id = id, name = name, role = role, area = area))
                    }
                    callback(profilesList, "Success")
                } else {
                    val errorMsg = task.exception?.localizedMessage ?: "Failed to fetch workers"
                    callback(null, errorMsg)
                }
            }
    }

    override fun logout(callback: () -> Unit) {
        auth?.signOut()
        callback()
    }
}
