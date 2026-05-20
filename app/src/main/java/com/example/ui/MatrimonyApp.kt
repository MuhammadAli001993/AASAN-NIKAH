package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ProfileEntity
import com.example.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatrimonyApp(viewModel: MatrimonyViewModel) {
    var currentTab by remember { mutableStateOf("discover") }
    
    val currentUserProfile by viewModel.currentUserProfile.collectAsState()
    val filteredProfiles by viewModel.filteredDiscoveredProfiles.collectAsState()
    val likedProfiles by viewModel.likedProfiles.collectAsState()
    
    val activeChatProfile by viewModel.activeChatProfile.collectAsState()
    val activeChatMessages by viewModel.activeChatMessages.collectAsState()
    
    val isGeneratingBio by viewModel.isGeneratingBio.collectAsState()
    val generatedBio by viewModel.generatedBio.collectAsState()
    
    val isAnalyzingCompatibility by viewModel.isAnalyzingCompatibility.collectAsState()
    val compatibilityResult by viewModel.compatibilityResult.collectAsState()
    val selectedCompatibilityId by viewModel.selectedCompatibilityId.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "MARRY FOR THE SAKE OF ALLAH",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 2.sp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Aasan Nikaah",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "🕌",
                                fontSize = 18.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (activeChatProfile != null) {
                        IconButton(onClick = { viewModel.activeChatProfile.value = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back to matches", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
            )
        },
        bottomBar = {
            if (activeChatProfile == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = currentTab == "discover",
                        onClick = { currentTab = "discover" },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Discover Matches") },
                        label = { Text("Discover") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.tertiary
                        ),
                        modifier = Modifier.testTag("nav_discover")
                    )
                    NavigationBarItem(
                        selected = currentTab == "ai_helper",
                        onClick = { currentTab = "ai_helper" },
                        icon = { Icon(Icons.Default.Star, contentDescription = "AI Assistant") },
                        label = { Text("AI Bio") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.tertiary
                        ),
                        modifier = Modifier.testTag("nav_ai_helper")
                    )
                    NavigationBarItem(
                        selected = currentTab == "matches",
                        onClick = { currentTab = "matches" },
                        icon = { Icon(Icons.Default.Email, contentDescription = "Matches Chats") },
                        label = { Text("Conversations") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.tertiary
                        ),
                        modifier = Modifier.testTag("nav_matches")
                    )
                    NavigationBarItem(
                        selected = currentTab == "profile",
                        onClick = { currentTab = "profile" },
                        icon = { Icon(Icons.Default.Person, contentDescription = "My Profile") },
                        label = { Text("Me") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.tertiary
                        ),
                        modifier = Modifier.testTag("nav_profile")
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (activeChatProfile != null) {
                    ChatScreen(
                        profile = activeChatProfile!!,
                        messages = activeChatMessages,
                        onSendMessage = { viewModel.sendChatMessage(it) },
                        onBack = { viewModel.activeChatProfile.value = null }
                    )
                } else {
                    when (currentTab) {
                        "discover" -> DiscoverScreen(
                            profiles = filteredProfiles,
                            viewModel = viewModel,
                            onAnalyzeCompatibility = { viewModel.analyzeCompatibility(it) }
                        )
                        "ai_helper" -> AiHelperScreen(
                            isGenerating = isGeneratingBio,
                            generatedBio = generatedBio,
                            onSubmitTraits = { viewModel.generateBio(it) },
                            onCopyToProfile = { bio ->
                                currentUserProfile?.let {
                                    val updated = it.copy(bio = bio)
                                    viewModel.updateProfile(updated)
                                }
                            },
                            onClear = { viewModel.clearGeneratedBio() }
                        )
                        "matches" -> MatchesScreen(
                            likedProfiles = likedProfiles,
                            onChatSelect = { viewModel.activeChatProfile.value = it }
                        )
                        "profile" -> ProfileScreen(
                            profile = currentUserProfile,
                            onSave = { viewModel.updateProfile(it) }
                        )
                    }
                }

                // AI Compatibility Dialog overlay
                if (selectedCompatibilityId != null) {
                    val matchingProfile = filteredProfiles.find { it.id == selectedCompatibilityId }
                    if (matchingProfile != null) {
                        CompatibilityDialog(
                            profileName = matchingProfile.name,
                            isAnalyzing = isAnalyzingCompatibility,
                            result = compatibilityResult,
                            onClose = { viewModel.clearCompatibility() }
                        )
                    }
                }
            }
        }
    }
}

// Spacer block

@Composable
fun DiscoverScreen(
    profiles: List<ProfileEntity>,
    viewModel: MatrimonyViewModel,
    onAnalyzeCompatibility: (ProfileEntity) -> Unit
) {
    var showFilters by remember { mutableStateOf(false) }
    
    val genderFilter by viewModel.genderFilter.collectAsState()
    val sectFilter by viewModel.sectFilter.collectAsState()
    val prayerFilter by viewModel.prayerFilter.collectAsState()
    val locationFilter by viewModel.locationFilter.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Quick Filters bar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Filters Icon",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (profiles.isEmpty()) "No Matches Found" else "${profiles.size} Halal Matches Suggestions",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Button(
                        onClick = { showFilters = !showFilters },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                            contentColor = if (showFilters) Color.White else MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp).testTag("filter_toggle_btn")
                    ) {
                        Text(if (showFilters) "Close" else "Filter", fontSize = 12.sp)
                    }
                }

                // Dynamic Filter options panel
                AnimatedVisibility(visible = showFilters) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        Text("Narrow down preferences in a halal way:", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Row 1: Gender & Sect
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                FilterChipDropdown(
                                    label = "Seeking: $genderFilter",
                                    options = listOf("All", "Male", "Female"),
                                    selectedOption = genderFilter,
                                    onOptionSelected = { viewModel.genderFilter.value = it }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                FilterChipDropdown(
                                    label = "Sect: $sectFilter",
                                    options = listOf("All", "Sunni", "Shia", "Just Muslim"),
                                    selectedOption = sectFilter,
                                    onOptionSelected = { viewModel.sectFilter.value = it }
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Row 2: Prayer frequency & Location
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                FilterChipDropdown(
                                    label = "Prayer: $prayerFilter",
                                    options = listOf("All", "Always", "Usually", "Sometimes"),
                                    selectedOption = prayerFilter,
                                    onOptionSelected = { viewModel.prayerFilter.value = it }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                FilterChipDropdown(
                                    label = "Location: $locationFilter",
                                    options = listOf("All", "London", "Birmingham", "Manchester", "Oxford", "Leeds", "Cardiff"),
                                    selectedOption = locationFilter,
                                    onOptionSelected = { viewModel.locationFilter.value = it }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search Results scroll list
        if (profiles.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text("🕌", fontSize = 56.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No compatible profiles found.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Try adjusting your filters (e.g. Sect or Location) to discover family-vetted candidates waiting to connect.",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(profiles, key = { it.id }) { profile ->
                    ProfileCard(
                        profile = profile,
                        onLikeToggle = { viewModel.toggleLike(profile) },
                        onAnalyzeMatch = { onAnalyzeCompatibility(profile) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileCard(
    profile: ProfileEntity,
    onLikeToggle: () -> Unit,
    onAnalyzeMatch: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_card_${profile.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(32.dp),
        border = BorderStroke(1.dp, Color(0xFFE1E3E1))
    ) {
        Column {
            // Elegant Clean Minimalism Cover / Placeholder Top Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFE8F3ED),
                                Color(0xFFD1E8D9)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Floating status badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .background(Color.White.copy(alpha = 0.85f), shape = RoundedCornerShape(20.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF006D3A))
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Wali Vetted",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF191C1B)
                    )
                }

                // Clean minimal avatar indicator
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profile.name.take(1),
                        color = Color(0xFF006D3A),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp
                    )
                }
            }

            // High contrast detailed info area
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = profile.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = Color(0xFF191C1B)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${profile.age}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF444746)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Verified Profile",
                            tint = Color(0xFF006D3A),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Sect badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFF0F1F0))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = profile.sect,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF191C1B)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = "Location",
                        tint = Color(0xFF444746),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${profile.location} • ${profile.profession}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF444746),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = profile.bio,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = Color(0xFF444746)
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0xFFE1E3E1))
                Spacer(modifier = Modifier.height(12.dp))

                // Islamic and Modesty attributes flow
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IslamicTag(icon = "🕌", label = "Prays: ${profile.prayerFrequency}")
                    IslamicTag(icon = "📖", label = profile.quranConnection)
                    IslamicTag(icon = "🛡️", label = profile.hijabOrBeard)
                    IslamicTag(icon = "💍", label = profile.maritalStatus)
                    IslamicTag(icon = "🎓", label = profile.education)
                    IslamicTag(icon = "🤝", label = profile.waliInvolvement, isWali = true)
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Action controls row mapping directly to the "Clean Minimalism" layout buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // LEFT round button: Pass/Reject state
                    IconButton(
                        onClick = {
                            if (profile.isLiked) {
                                onLikeToggle() // Resets like state so they can toggle back-and-forth
                            }
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFDE7E7))
                            .testTag("pass_btn_${profile.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Pass profile",
                            tint = Color(0xFFBA1A1A),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // CENTER round-pill button: Send Halal Match Interest
                    Button(
                        onClick = onLikeToggle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (profile.isLiked) Color.Gray else Color(0xFF006D3A),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .weight(1f)
                            .testTag("like_btn_${profile.id}"),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (profile.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (profile.isLiked) "Interest Sent" else "Send Interest",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // RIGHT round button: AI Matchmaking Compatibility Explainer
                    IconButton(
                        onClick = onAnalyzeMatch,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F3ED))
                            .testTag("ai_spark_${profile.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "AI Match Matchmaker Explainer",
                            tint = Color(0xFF006D3A),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IslamicTag(icon: String, label: String, isWali: Boolean = false) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isWali) Color(0xFFE8F3ED)
                else Color(0xFFF0F1F0)
            )
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = icon, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isWali) FontWeight.Bold else FontWeight.Medium,
                color = if (isWali) Color(0xFF006D3A) else Color(0xFF444746)
            )
        }
    }
}

// Custom dropdown rendering
@Composable
fun FilterChipDropdown(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().height(42.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown indicator",
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 13.sp) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun AiHelperScreen(
    isGenerating: Boolean,
    generatedBio: String?,
    onSubmitTraits: (String) -> Unit,
    onCopyToProfile: (String) -> Unit,
    onClear: () -> Unit
) {
    var traitsInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "✨ AI Matrimony Bio Assistant",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Let our ethical AI help you draft a high-quality, modest, is sincere matrimony bio outlining your values, profession, and household goals.",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    lineHeight = 18.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = traitsInput,
                    onValueChange = { traitsInput = it },
                    label = { Text("What describe you? (e.g. your deen focus, job, hobbies, values)") },
                    placeholder = { Text("e.g. I am a primary school teacher, dedicated to my Deen, enjoy serving at mosques, baking modern pastries, and value family respect.") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .testTag("bio_assistant_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.LightGray
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onSubmitTraits(traitsInput) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("bio_assistant_generate_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    enabled = traitsInput.isNotBlank() && !isGenerating
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Draft Modest Bio with AI Matchmaker", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Output box
        if (isGenerating || generatedBio != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bio_assistant_output_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Draft Result",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 14.sp
                        )
                        IconButton(onClick = onClear, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Clear bio", tint = Color.Gray, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isGenerating) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Consulting Aasan AI Matchmaker...", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                        }
                    } else if (generatedBio != null) {
                        Text(
                            text = generatedBio,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onCopyToProfile(generatedBio)
                                    // Simulated clipboard
                                    android.widget.Toast.makeText(context, "Copied directly to your live Profile bio!", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f).testTag("bio_assistant_apply_btn"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Apply to My Bio")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchesScreen(
    likedProfiles: List<ProfileEntity>,
    onChatSelect: (ProfileEntity) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Active Halal Chats",
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "These candidates liked you back or matches. Direct families can exchange guard details here.",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (likedProfiles.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text("💌", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Conversations unlock upon liking",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Like compatible candidates in the Discover tab! Once connection is initiated, you can converse in a highly protective, family-involved framework.",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(likedProfiles, key = { it.id }) { profile ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onChatSelect(profile) }
                            .testTag("match_item_${profile.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = profile.name.take(1),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Ready to connect with Wali: ${profile.waliInvolvement}",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                Icons.Default.Email,
                                contentDescription = "Open Chat info",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatScreen(
    profile: ProfileEntity,
    messages: List<com.example.data.MessageEntity>,
    onSendMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Active match brief card at top of chat
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(profile.name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Conversing with ${profile.name}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Wali contact reference: ${profile.waliInvolvement}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            reverseLayout = false,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isMe = msg.isFromMe
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Column(
                        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = if (isMe) 12.dp else 0.dp,
                                        bottomEnd = if (isMe) 0.dp else 12.dp
                                    )
                                )
                                .background(
                                    if (isMe) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isMe) Color.Transparent else Color.LightGray.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = if (isMe) 12.dp else 0.dp,
                                        bottomEnd = if (isMe) 0.dp else 12.dp
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                text = msg.messageText,
                                fontSize = 13.sp,
                                color = if (isMe) Color.White else MaterialTheme.colorScheme.onBackground
                            )
                        }
                        
                        Text(
                            text = if (isMe) "Me" else msg.senderName,
                            fontSize = 10.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                        )
                    }
                }
            }
        }

        // Send input row
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Write a polite, halal response...", fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input"),
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.LightGray
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        onSendMessage(textInput)
                        textInput = ""
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("chat_send_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Send Message",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: ProfileEntity?,
    onSave: (ProfileEntity) -> Unit
) {
    if (profile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Dynamic states for editing user's profile
    var name by remember { mutableStateOf(profile.name) }
    var ageStr by remember { mutableStateOf(profile.age.toString()) }
    var location by remember { mutableStateOf(profile.location) }
    var profession by remember { mutableStateOf(profile.profession) }
    var education by remember { mutableStateOf(profile.education) }
    var sect by remember { mutableStateOf(profile.sect) }
    var prayer by remember { mutableStateOf(profile.prayerFrequency) }
    var connection by remember { mutableStateOf(profile.quranConnection) }
    var modPreference by remember { mutableStateOf(profile.hijabOrBeard) }
    var maritalStatus by remember { mutableStateOf(profile.maritalStatus) }
    var guardianRef by remember { mutableStateOf(profile.waliInvolvement) }
    var bio by remember { mutableStateOf(profile.bio) }
    
    // Auto-update bio state in real-time when the database changes from the AI assistant!
    LaunchedEffect(profile.bio) {
        bio = profile.bio
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "My Islamic Matrimony Profile",
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "This raw information is stored locally on this physical device. Maintain proper respect and let Wali oversee progress.",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_name"),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageStr,
                        onValueChange = { ageStr = it },
                        label = { Text("Age") },
                        modifier = Modifier.weight(1f).testTag("profile_age"),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Location") },
                        modifier = Modifier.weight(2f).testTag("profile_location"),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                OutlinedTextField(
                    value = profession,
                    onValueChange = { profession = it },
                    label = { Text("Profession") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_profession"),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = education,
                    onValueChange = { education = it },
                    label = { Text("Education Degree") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                // Dropdowns/Selectors mapped simple
                OutlinedTextField(
                    value = sect,
                    onValueChange = { sect = it },
                    label = { Text("Sect (e.g. Sunni, Shia, Just Muslim)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = prayer,
                    onValueChange = { prayer = it },
                    label = { Text("Prayer Habits (e.g. Always, Usually)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = connection,
                    onValueChange = { connection = it },
                    label = { Text("Quran Connection (e.g. Daily, Memorizer)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = modPreference,
                    onValueChange = { modPreference = it },
                    label = { Text("Modesty / Beard (e.g. Wears Hijab, Beard state)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = maritalStatus,
                    onValueChange = { maritalStatus = it },
                    label = { Text("Marital Status (e.g. Single, Divorced)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = guardianRef,
                    onValueChange = { guardianRef = it },
                    label = { Text("Wali details (Guardian involvement description)") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_wali"),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio (Write or draft in the AI Bio helper!)") },
                    modifier = Modifier.fillMaxWidth().height(110.dp).testTag("profile_bio"),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val parsedAge = ageStr.toIntOrNull() ?: profile.age
                        val updated = profile.copy(
                            name = name,
                            age = parsedAge,
                            location = location,
                            profession = profession,
                            education = education,
                            sect = sect,
                            prayerFrequency = prayer,
                            quranConnection = connection,
                            hijabOrBeard = modPreference,
                            maritalStatus = maritalStatus,
                            waliInvolvement = guardianRef,
                            bio = bio
                        )
                        onSave(updated)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_save_btn"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

// Dialog explaining compatibility analysis using Gemini
@Composable
fun CompatibilityDialog(
    profileName: String,
    isAnalyzing: Boolean,
    result: String?,
    onClose: () -> Unit
) {
    val loading = isAnalyzing
    val textResult = result

    Dialog(onDismissRequest = onClose) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
                .testTag("ai_compatibility_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Topic header description
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✨", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AI Match Matchmaker",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close dialog")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Halal Compatibility Assessment with $profileName",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (loading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Aasan AI is reviewing religious compatibility, schedule alignment, and family indicators...",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                } else if (!textResult.isNullOrBlank()) {
                    Text(
                        text = textResult!!,
                        fontSize = 13.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                } else {
                    Text(
                        text = "Unable to compute match analysis. Check if your Gemini API key is configured or active.",
                        fontSize = 13.sp,
                        color = Color.Red
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("JazakAllah Khair • Close")
                }
            }
        }
    }
}
