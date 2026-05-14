package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(dynamicColor = false) {
                MainContent()
            }
        }
    }
}

@Composable
fun MainContent(viewModel: MainViewModel = viewModel()) {
    val authState by viewModel.authState.collectAsStateWithLifecycle()

    when (authState) {
        is AuthState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is AuthState.Authenticated -> {
            SkillExchangeApp(viewModel)
        }
        is AuthState.Unauthenticated -> {
            ModernAuthScreen(viewModel)
        }
    }
}

@Composable
fun ModernAuthScreen(viewModel: MainViewModel) {
    var isRegister by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var skill by remember { mutableStateOf("") }
    
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp)
                .shadow(24.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 32.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Engineering,
                    contentDescription = null,
                    modifier = Modifier.size(70.dp),
                    tint = Color(0xFFE9A14F)
                )
                
                Text(
                    text = if (isRegister) "Join SkillSwap" else "Welcome Back",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (isRegister) {
                    AuthTextField(value = name, onValueChange = { name = it }, label = "Full Name", icon = Icons.Default.Person)
                    Spacer(modifier = Modifier.height(12.dp))
                    AuthTextField(value = skill, onValueChange = { skill = it }, label = "Your Primary Skill", icon = Icons.Default.Handyman)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                AuthTextField(value = email, onValueChange = { email = it }, label = "Email Address", icon = Icons.Default.MailOutline)
                Spacer(modifier = Modifier.height(12.dp))
                AuthTextField(value = password, onValueChange = { password = it }, label = "Password", icon = Icons.Default.Lock, isPassword = true)
                
                Spacer(modifier = Modifier.height(32.dp))

                val buttonLabel = if (isRegister) "SIGN UP" else "LOG IN"
                Button(
                    onClick = {
                        if (isRegister) {
                            if (email.isBlank() || password.isBlank() || name.isBlank() || skill.isBlank()) {
                                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.signUpWithEmail(email, password, name, skill) { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                            }
                        } else {
                            if (email.isBlank() || password.isBlank()) {
                                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.signInWithEmail(email, password) { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF212121), contentColor = Color.White)
                ) {
                    Text(buttonLabel, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text(text = if (isRegister) "Already have an account? " else "Don't have an account? ", color = Color.Gray, fontSize = 13.sp)
                    Text(
                        text = if (isRegister) "Log In" else "Sign Up",
                        color = Color(0xFF1976D2),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { isRegister = !isRegister }
                    )
                }
            }
        }
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, modifier = Modifier.size(20.dp), tint = Color.Gray) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        enabled = enabled,
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF1976D2),
            unfocusedBorderColor = Color(0xFFE0E0E0),
            focusedLabelColor = Color(0xFF1976D2)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillExchangeApp(viewModel: MainViewModel) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.BOARD) }
    var showPostDialog by remember { mutableStateOf(false) }
    var activeSwapId by remember { mutableStateOf<String?>(null) }
    
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val swaps by viewModel.swaps.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = { Icon(it.icon, contentDescription = it.label) },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { 
                        currentDestination = it
                        if (it != AppDestinations.SWAPS) activeSwapId = null
                    }
                )
            }
        }
    ) {
        Scaffold(
            floatingActionButton = {
                if (currentDestination == AppDestinations.BOARD) {
                    ExtendedFloatingActionButton(
                        onClick = { showPostDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = { Icon(Icons.Default.Add, "Post Need") },
                        text = { Text("Post Need") },
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentDestination) {
                    AppDestinations.BOARD -> SkillBoardScreen(posts, searchQuery, viewModel)
                    AppDestinations.SWAPS -> {
                        if (activeSwapId == null) {
                            MySwapsScreen(swaps, userProfile, onChatClick = { activeSwapId = it })
                        } else {
                            val selectedSwap = swaps.find { it.id == activeSwapId }
                            if (selectedSwap != null) {
                                ChatScreen(selectedSwap, viewModel, onBack = { activeSwapId = null })
                            } else {
                                activeSwapId = null
                            }
                        }
                    }
                    AppDestinations.PROFILE -> ProfileScreen(userProfile, viewModel)
                }
            }
        }
    }

    if (showPostDialog) {
        CreatePostDialog(
            onDismiss = { showPostDialog = false },
            onPost = { title, desc, skill ->
                viewModel.postNeed(title, desc, skill) 
                showPostDialog = false
            }
        )
    }
}

@Composable
fun CreatePostDialog(onDismiss: () -> Unit, onPost: (String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var skill by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post a Need", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = skill, onValueChange = { skill = it }, label = { Text("Skill Required") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth().height(100.dp))
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank() && skill.isNotBlank()) onPost(title, desc, skill) }) {
                Text("Post")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

enum class AppDestinations(val label: String, val icon: ImageVector) {
    BOARD("Board", Icons.AutoMirrored.Filled.List),
    SWAPS("Swaps", Icons.AutoMirrored.Filled.Send),
    PROFILE("Profile", Icons.Default.Person),
}

@Composable
fun SkillBoardScreen(posts: List<SkillPost>, searchQuery: String, viewModel: MainViewModel) {
    var selectedPostForSwap by remember { mutableStateOf<SkillPost?>(null) }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Community Board",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            placeholder = { Text("Search skills (e.g. Plumber)") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = { if(searchQuery.isNotEmpty()) IconButton(onClick = { viewModel.updateSearchQuery("") }) { Icon(Icons.Default.Clear, null) } },
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.weight(1f)) {
            val filteredPosts = if (searchQuery.isBlank()) posts else posts.filter { it.skillRequired.contains(searchQuery, ignoreCase = true) || it.title.contains(searchQuery, ignoreCase = true) }
            items(filteredPosts) { post ->
                SkillPostCard(post, onOfferSwap = { selectedPostForSwap = post })
            }
        }
    }

    selectedPostForSwap?.let { post ->
        OfferSwapDialog(
            onDismiss = { selectedPostForSwap = null },
            onOffer = { message ->
                viewModel.offerSwap(post, message)
                selectedPostForSwap = null
            }
        )
    }
}

@Composable
fun OfferSwapDialog(onDismiss: () -> Unit, onOffer: (String) -> Unit) {
    var message by remember { mutableStateOf("I can help with this!") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Offer Swap", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Your Message") }, modifier = Modifier.fillMaxWidth())
        },
        confirmButton = {
            Button(onClick = { onOffer(message) }) { Text("Send Offer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SkillPostCard(post: SkillPost, onOfferSwap: () -> Unit) {
    val skillColor = when (post.skillRequired.lowercase()) {
        "carpenter" -> CarpenterColor
        "electrician" -> ElectricianColor
        "plumber" -> PlumberColor
        else -> DefaultSkillColor
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = post.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(text = "Posted by ${post.authorName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Surface(color = skillColor.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)) {
                    Text(text = post.skillRequired, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelLarge, color = skillColor, fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = post.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onOfferSwap, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Refresh, null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Offer a Swap")
            }
        }
    }
}

@Composable
fun MySwapsScreen(swaps: List<SwapOffer>, userProfile: UserProfile?, onChatClick: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Active Negotiations", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        if (swaps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No active swaps found.", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(swaps) { swap ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val otherPersonName = if (userProfile?.id == swap.offererId) swap.postAuthorName else swap.offererName
                            Text(text = "Swap Negotiation: ${swap.message.take(20)}...", fontWeight = FontWeight.Bold)
                            Text(text = "With $otherPersonName", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { onChatClick(swap.id) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Open Chat")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(swap: SwapOffer, viewModel: MainViewModel, onBack: () -> Unit) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(swap.id) { viewModel.listenToMessages(swap.id) }
    LaunchedEffect(messages.size) { if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1) }

    val otherPersonName = if (userProfile?.id == swap.offererId) swap.postAuthorName else swap.offererName

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Chat with $otherPersonName") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
            actions = {
                if (swap.status != "COMPLETED") {
                    val uid = userProfile?.id
                    val hasConfirmed = (swap.postAuthorId == uid && swap.postAuthorConfirmed) || 
                                       (swap.offererId == uid && swap.offererConfirmed)
                    TextButton(
                        onClick = { if (!hasConfirmed) viewModel.completeSwap(swap.id) },
                        enabled = !hasConfirmed
                    ) { 
                        Text(if (hasConfirmed) "Waiting..." else "Complete", fontWeight = FontWeight.Bold) 
                    }
                }
            }
        )
        LazyColumn(state = listState, modifier = Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { msg ->
                val isMe = msg.senderId == userProfile?.id
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart) {
                    Surface(
                        color = if (isMe) MaterialTheme.colorScheme.primary else Color(0xFFE0E0E0),
                        shape = RoundedCornerShape(
                            topStart = 16.dp, 
                            topEnd = 16.dp, 
                            bottomStart = if(isMe) 16.dp else 0.dp,
                            bottomEnd = if(isMe) 0.dp else 16.dp
                        )
                    ) {
                        Text(text = msg.text, modifier = Modifier.padding(12.dp), color = if (isMe) Color.White else Color.Black)
                    }
                }
            }
        }
        Row(modifier = Modifier.padding(16.dp).navigationBarsPadding().imePadding(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text, 
                onValueChange = { text = it }, 
                placeholder = { Text("Type a message...") }, 
                modifier = Modifier.weight(1f), 
                shape = RoundedCornerShape(24.dp)
            )
            IconButton(
                onClick = { if (text.isNotBlank()) { viewModel.sendMessage(swap.id, text); text = "" } },
                enabled = text.isNotBlank()
            ) { 
                Icon(Icons.AutoMirrored.Filled.Send, null, tint = if(text.isNotBlank()) MaterialTheme.colorScheme.primary else Color.Gray) 
            }
        }
    }
}

@Composable
fun ProfileScreen(user: UserProfile?, viewModel: MainViewModel) {
    if (user == null) return
    var showEditDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer))).padding(vertical = 50.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.size(80.dp), tint = Color.White)
                }
                Text(text = user.name, style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text(text = user.expertSkill, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.8f))
            }
        }
        Column(modifier = Modifier.padding(24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                EnhancedInfoCard(label = "Trust Score", value = user.trustScore.toString(), icon = Icons.Default.Verified, color = TrustScoreColor, modifier = Modifier.weight(1f))
                EnhancedInfoCard(label = "Skill Points", value = user.skillPoints.toString(), icon = Icons.Default.Star, color = SkillPointsColor, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedButton(onClick = { showEditDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Edit Profile")
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = { viewModel.logout() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Text("Logout")
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            user = user,
            onDismiss = { showEditDialog = false },
            onSave = { newName, newSkill ->
                viewModel.updateProfile(newName, newSkill)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun EditProfileDialog(user: UserProfile, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember { mutableStateOf(user.name) }
    var skill by remember { mutableStateOf(user.expertSkill) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = skill, onValueChange = { skill = it }, label = { Text("Expert Skill") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank() && skill.isNotBlank()) onSave(name, skill) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EnhancedInfoCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f))) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = color, modifier = Modifier.size(32.dp))
            Text(text = value, style = MaterialTheme.typography.displaySmall, color = color, fontWeight = FontWeight.ExtraBold)
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = color.copy(alpha = 0.7f), fontWeight = FontWeight.Bold)
        }
    }
}
