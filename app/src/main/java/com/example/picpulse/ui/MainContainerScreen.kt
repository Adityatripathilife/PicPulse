package com.example.picpulse.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class BottomTab {
    HOME, CREATE, PROFILE
}

@Composable
fun MainContainerScreen(
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(BottomTab.HOME) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF120E24),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == BottomTab.HOME,
                    onClick = { selectedTab = BottomTab.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFB24BF3),
                        selectedTextColor = Color(0xFFB24BF3),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFF1E1A38)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == BottomTab.CREATE,
                    onClick = { selectedTab = BottomTab.CREATE },
                    icon = { Icon(Icons.Default.AddCircle, contentDescription = "Create") },
                    label = { Text("Post") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFB24BF3),
                        selectedTextColor = Color(0xFFB24BF3),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFF1E1A38)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == BottomTab.PROFILE,
                    onClick = { selectedTab = BottomTab.PROFILE },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFB24BF3),
                        selectedTextColor = Color(0xFFB24BF3),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFF1E1A38)
                    )
                )
            }
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Surface(
            modifier = Modifier.padding(paddingValues),
            color = Color.Transparent
        ) {
            when (selectedTab) {
                BottomTab.HOME -> HomeScreen(onLogout = onLogout)
                BottomTab.CREATE -> CreatePostScreen(
                    onPostCreated = {
                        selectedTab = BottomTab.HOME
                    }
                )
                BottomTab.PROFILE -> ProfileScreen(onLogout = onLogout) // <-- YAHAN CHANGE HUA HAI
            }
        }
    }
}