package com.example.tapmistiri

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.tapmistiri.model.UserModel
import com.example.tapmistiri.ui.theme.TapMistiriTheme
import com.example.tapmistiri.utils.PrimaryButton
import com.example.tapmistiri.view.LoginActivity
import com.example.tapmistiri.view.ProfileActivity
import com.example.tapmistiri.view.WorkerListActivity
import com.example.tapmistiri.viewmodel.UserViewModel

class MainActivity : ComponentActivity() {
    private val userViewModel = UserViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )

        val currentUser = userViewModel.getCurrentUser()
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContent {
            TapMistiriTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        userId = currentUser.uid,
                        userViewModel = userViewModel,
                        onProfileClick = {
                            startActivity(Intent(this, ProfileActivity::class.java))
                        },
                        onFindWorkersClick = {
                            startActivity(Intent(this, WorkerListActivity::class.java))
                        },
                        onLogoutClick = {
                            userViewModel.logout {
                                startActivity(Intent(this, LoginActivity::class.java))
                                finish()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    userId: String,
    userViewModel: UserViewModel = UserViewModel(),
    onProfileClick: () -> Unit = {},
    onFindWorkersClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    var userProfile by remember { mutableStateOf<UserModel?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, userId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                userViewModel.getUserProfile(userId) { user, _ ->
                    userProfile = user
                    isLoading = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        } else {
            Text(
                text = "Welcome!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Name: ${userProfile?.name ?: "N/A"}",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Role: ${userProfile?.role?.replaceFirstChar { it.uppercase() } ?: "N/A"}",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.secondary
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = "Profile",
                onClick = onProfileClick
            )

            if (userProfile?.role?.equals("customer", ignoreCase = true) == true) {
                Spacer(modifier = Modifier.height(16.dp))

                PrimaryButton(
                    text = "Find Workers",
                    onClick = onFindWorkersClick
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = "Logout",
                onClick = onLogoutClick
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    TapMistiriTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            MainScreen(
                userId = "test_user_id"
            )
        }
    }
}
