package com.example.picpulse.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.picpulse.data.model.Post
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val BgTop = Color(0xFF120E24)
private val BgMid = Color(0xFF1A1332)
private val BgBottom = Color(0xFF07060F)
private val CardBg = Color(0xFF1E1A38)
private val AccentPurple = Color(0xFF8A2BE2)
private val AccentPink = Color(0xFFB24BF3)
private val GlowPurple = Color(0xFF6A11CB)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit
) {
    var posts by remember { mutableStateOf<List<Post>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Live Realtime Listener for Firestore Posts
    DisposableEffect(Unit) {
        val listener = FirebaseFirestore.getInstance().collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val postList = snapshot.documents.mapNotNull { doc ->
                        Post(
                            id = doc.id,
                            username = doc.getString("username") ?: "user",
                            imageUrl = doc.getString("imageUrl") ?: "",
                            caption = doc.getString("caption") ?: "",
                            likesCount = doc.getLong("likesCount")?.toInt() ?: 0,
                            timeAgo = "Recently"
                        )
                    }
                    posts = postList
                    isLoading = false
                }
            }
        onDispose { listener.remove() }
    }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(BgTop, BgMid, BgBottom)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "PicPulse",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Logout", color = Color(0xFFFF5252))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = AccentPink,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (posts.isEmpty()) {
                Text(
                    text = "No posts yet. Be the first to create one! 📸",
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(posts) { index, post ->
                        AnimatedPostEntry(index = index) {
                            PostCard(post = post)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedPostEntry(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(index * 100L)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(400)) + slideInVertically(initialOffsetY = { it / 3 })
    ) {
        content()
    }
}

@Composable
fun PostCard(post: Post) {
    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val currentUsername = auth.currentUser?.email?.substringBefore("@") ?: ""
    val scope = rememberCoroutineScope()
    val repository = remember { com.example.picpulse.data.PostRepository() }

    var liked by remember { mutableStateOf(false) }
    var likeCount by remember { mutableIntStateOf(post.likesCount) }
    var showMenu by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(AccentPurple.copy(alpha = 0.5f), Color.Transparent, AccentPink.copy(alpha = 0.3f))
                ),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // User Header with Delete Menu
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                GradientAvatar(letter = post.username.firstOrNull()?.uppercase() ?: "U")
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.username,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = post.timeAgo,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }

                // Show 3-dots Menu ONLY if post belongs to logged-in user
                if (post.username == currentUsername) {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More Options",
                                tint = Color.White
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(CardBg)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Delete Post 🗑️", color = Color(0xFFFF5252)) },
                                onClick = {
                                    showMenu = false
                                    scope.launch {
                                        repository.deletePost(post.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live Uploaded Photo Display
            Image(
                painter = rememberAsyncImagePainter(post.imageUrl),
                contentDescription = "Post Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action Icons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(onClick = {
                    liked = !liked
                    likeCount += if (liked) 1 else -1
                    firestore.collection("posts").document(post.id).update("likesCount", likeCount)
                }) {
                    Icon(
                        imageVector = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (liked) Color(0xFFFF3B7F) else Color.White
                    )
                }
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", tint = Color.White)
                Icon(Icons.Default.Send, contentDescription = "Share", tint = Color.White)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$likeCount likes",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${post.username} ${post.caption}",
                color = Color.LightGray,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun GradientAvatar(letter: String) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .background(
                Brush.sweepGradient(listOf(AccentPurple, AccentPink, GlowPurple, AccentPurple)),
                CircleShape
            )
            .padding(2.dp)
            .background(CardBg, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = letter, color = Color.White, fontWeight = FontWeight.Bold)
    }
}