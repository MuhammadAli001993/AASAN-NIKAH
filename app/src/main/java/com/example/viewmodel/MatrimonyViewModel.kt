package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.GeminiApiClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MatrimonyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MatrimonyRepository

    val genderFilter = MutableStateFlow("All")
    val sectFilter = MutableStateFlow("All")
    val prayerFilter = MutableStateFlow("All")
    val locationFilter = MutableStateFlow("All")

    val currentUserProfile = MutableStateFlow<ProfileEntity?>(null)

    val filteredDiscoveredProfiles: StateFlow<List<ProfileEntity>>

    val likedProfiles: StateFlow<List<ProfileEntity>>

    val activeChatProfile = MutableStateFlow<ProfileEntity?>(null)
    private val _activeChatMessages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val activeChatMessages: StateFlow<List<MessageEntity>> = _activeChatMessages.asStateFlow()

    // AI Bio Generating flow
    val isGeneratingBio = MutableStateFlow(false)
    val generatedBio = MutableStateFlow<String?>(null)

    // AI Compatibility Explainer flow
    val isAnalyzingCompatibility = MutableStateFlow(false)
    val compatibilityResult = MutableStateFlow<String?>(null)
    val selectedCompatibilityId = MutableStateFlow<Int?>(null)

    init {
        val database = AppDatabase.getDatabase(application)
        val dao = database.matrimonyDao()
        repository = MatrimonyRepository(dao)

        likedProfiles = repository.likedProfiles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        filteredDiscoveredProfiles = combine(
            repository.discoveredProfiles,
            genderFilter,
            sectFilter,
            prayerFilter,
            locationFilter
        ) { profiles, gender, sect, prayer, loc ->
            profiles.filter { profile ->
                val matchGender = gender == "All" || profile.gender.equals(gender, ignoreCase = true)
                val matchSect = sect == "All" || profile.sect.equals(sect, ignoreCase = true)
                val matchPrayer = prayer == "All" || profile.prayerFrequency.equals(prayer, ignoreCase = true)
                val matchLoc = loc == "All" || profile.location.equals(loc, ignoreCase = true)
                matchGender && matchSect && matchPrayer && matchLoc
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed initial items and profile
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
            loadUser()
        }

        // Reactively stream messages for the active profile
        viewModelScope.launch {
            activeChatProfile.collectLatest { profile ->
                if (profile == null) {
                    _activeChatMessages.value = emptyList()
                } else {
                    repository.getMessages(profile.id).collect { messages ->
                        _activeChatMessages.value = messages
                    }
                }
            }
        }
    }

    private suspend fun loadUser() {
        val user = repository.getCurrentUserProfile()
        currentUserProfile.value = user
    }

    fun updateProfile(p: ProfileEntity) {
        viewModelScope.launch {
            repository.updateProfile(p)
            currentUserProfile.value = p
        }
    }

    fun toggleLike(profile: ProfileEntity) {
        viewModelScope.launch {
            val newLikedStatus = !profile.isLiked
            repository.setLiked(profile.id, newLikedStatus)
        }
    }

    fun sendChatMessage(text: String) {
        val profile = activeChatProfile.value ?: return
        val user = currentUserProfile.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            repository.sendMessage(profile.id, user.name, text)
        }
    }

    fun generateBio(promptTraits: String) {
        if (promptTraits.isBlank()) return
        isGeneratingBio.value = true
        generatedBio.value = null

        viewModelScope.launch {
            val prompt = """
                You are "Aasan Nikaah" AI Profile assistant. Write an exquisite, highly polite, and modest (Halal-friendly) matrimony bio for a user based on these user-specified traits and background: "$promptTraits".
                
                The bio should be written in first-person ("I..."), highlighting sincerity, Deen focus, professional aspirations, hobbies, and family values. Avoid generic fluff. Make it warm, honest, and humble. Keep it between 80 to 110 words. Do not include any tags, labels, headers, or bullet points. Just output the clean text paragraph directly.
            """.trimIndent()

            val result = GeminiApiClient.generateContent(prompt)
            generatedBio.value = result
            isGeneratingBio.value = false
        }
    }

    fun analyzeCompatibility(profile: ProfileEntity) {
        val user = currentUserProfile.value ?: return
        selectedCompatibilityId.value = profile.id
        isAnalyzingCompatibility.value = true
        compatibilityResult.value = null

        viewModelScope.launch {
            val prompt = """
                You are Aasan Nikaah's expert Islamic Matchmaking Advisor. Your goal is to analyze compatibility between two profiles in a respectful, supportive, and halal manner.
                
                User Profile (A):
                Name: ${user.name}
                Age: ${user.age}
                Location: ${user.location}
                Profession: ${user.profession}
                Sect: ${user.sect}
                Prayer Frequency: ${user.prayerFrequency}
                Quran Connection: ${user.quranConnection}
                Hijab/Beard preference: ${user.hijabOrBeard}
                Bio: ${user.bio}
                
                Candidate Profile (B):
                Name: ${profile.name}
                Age: ${profile.age}
                Location: ${profile.location}
                Profession: ${profile.profession}
                Sect: ${profile.sect}
                Prayer Frequency: ${profile.prayerFrequency}
                Quran Connection: ${profile.quranConnection}
                Hijab/Beard preference: ${profile.hijabOrBeard}
                Bio: ${profile.bio}
                
                Provide a professional, concise, 3-paragraph Islamic compatibility assessment:
                1. "Deen & Values Alignment": Compare their sectarian preference, prayer routine, and Quran connection. Highlight common ground and spiritual compatibility.
                2. "Life & Career Harmony": Reflect on their ages, locations, and professions. Explain how they can match.
                3. "Advisor Recommendation & Next Steps": Give a warm concluding advice on how to respectfully initiate contact, recommending including the Wali (guardian) early as a blessed path towards a simple (Aasan) Nikaah.
                
                Keep it encouraging, and under 240 words total. Do not output markdown lists, just plain text paragraphs with headings.
            """.trimIndent()

            val result = GeminiApiClient.generateContent(prompt)
            compatibilityResult.value = result
            isAnalyzingCompatibility.value = false
        }
    }

    fun clearCompatibility() {
        compatibilityResult.value = null
        selectedCompatibilityId.value = null
    }

    fun clearGeneratedBio() {
        generatedBio.value = null
    }
}
