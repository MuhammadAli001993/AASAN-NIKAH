package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

class MatrimonyRepository(private val dao: MatrimonyDao) {

    val discoveredProfiles: Flow<List<ProfileEntity>> = dao.getDiscoveredProfiles().distinctUntilChanged()
    val likedProfiles: Flow<List<ProfileEntity>> = dao.getLikedProfiles().distinctUntilChanged()

    fun getMessages(profileId: Int): Flow<List<MessageEntity>> = dao.getMessagesForProfile(profileId).distinctUntilChanged()

    suspend fun getCurrentUserProfile(): ProfileEntity? {
        return dao.getCurrentUserProfile()
    }

    suspend fun updateProfile(profile: ProfileEntity) {
        dao.insertProfile(profile)
    }

    suspend fun setLiked(profileId: Int, isLiked: Boolean) {
        dao.updateLikeStatus(profileId, isLiked)
        if (isLiked) {
            // Seed a welcome message automatically from the match when matched!
            val profile = dao.getProfileById(profileId)
            val messages = dao.getMessagesForProfile(profileId)
            // Insert a greeting message from the match
            val greeting = when (profile?.name) {
                "Tariq Mahmood" -> "Assalamu Alaikum! My name is Tariq. I noticed we share similar preferences for Deen and family values. I'd love to introduce my family to yours if we align. How are you?"
                "Zainab Al-Farsi" -> "Assalamu Alaikum, thank you for liking my profile! I noticed your career goals and Deen focus are very compatible. How is your day going?"
                "Yasmin Al-Saeed" -> "Assalamu Alaikum sister/brother! I read your bio and appreciated your values regarding seeking knowledge. Let's discuss further if you have your Wali involved."
                "Farhan Qureshi" -> "Assalamu Alaikum under the shade of respect. I strive for an honest marriage path. My father or uncle is ready to interact when you are comfortable."
                "Amara Siddiqui" -> "Assalamu Alaikum! Your profile is very respectful. I am a primary school teacher, looking for someone steady. What are your criteria for a spouse?"
                else -> "Assalamu Alaikum! I received your match request and am really pleased to connect in a halal way. Let's chat."
            }
            dao.insertMessage(
                MessageEntity(
                    profileId = profileId,
                    senderName = profile?.name ?: "Match",
                    messageText = greeting,
                    isFromMe = false
                )
            )
        }
    }

    suspend fun sendMessage(profileId: Int, senderName: String, text: String) {
        dao.insertMessage(
            MessageEntity(
                profileId = profileId,
                senderName = senderName,
                messageText = text,
                isFromMe = true
            )
        )
    }

    suspend fun seedDatabaseIfEmpty() {
        val count = dao.getProfilesCount()
        if (count == 0) {
            // 1. Seed Current User (Aisha Khan)
            val currentUser = ProfileEntity(
                name = "Aisha Khan",
                age = 23,
                gender = "Female",
                location = "London",
                profession = "UX / UI Designer",
                education = "Bachelors in Design",
                sect = "Sunni",
                prayerFrequency = "Always",
                quranConnection = "Daily Reading",
                hijabOrBeard = "Wears Hijab",
                maritalStatus = "Single",
                bio = "A practicing, family-oriented Muslimah striving in my Deen. I enjoy graphic elements, baking modern pastries, and reading Islamic history. Seeking a God-conscious, respectful partner.",
                waliInvolvement = "Father actively involved in vetting",
                isCurrentUser = true
            )
            dao.insertProfile(currentUser)

            // 2. Seed Beautiful Matrimony catalog
            val seedData = listOf(
                ProfileEntity(
                    name = "Tariq Mahmood",
                    age = 28,
                    gender = "Male",
                    location = "Birmingham",
                    profession = "Cardiologist",
                    education = "MBChB Medicine",
                    sect = "Sunni",
                    prayerFrequency = "Always",
                    quranConnection = "Regularly Striving",
                    hijabOrBeard = "Well-groomed beard",
                    maritalStatus = "Single",
                    bio = "Dedicated healthcare professional and part-time community volunteer. Active hiker, loves learning Tafseer, and values family evenings. Seeking an understanding practicing partner.",
                    waliInvolvement = "Parents involved directly"
                ),
                ProfileEntity(
                    name = "Zainab Al-Farsi",
                    age = 25,
                    gender = "Female",
                    location = "London",
                    profession = "Aviation Software Engineer",
                    education = "Masters in Computer Science",
                    sect = "Sunni",
                    prayerFrequency = "Always",
                    quranConnection = "Memorizer (Hafizah)",
                    hijabOrBeard = "Wears Hijab",
                    maritalStatus = "Single",
                    bio = "Love technology, aircraft models, and translating classical Arabic poetry. Enthusiastic cook who loves preparing traditional Persian meals. Seeking a gentle soul to stive together.",
                    waliInvolvement = "Uncle and father are guardians"
                ),
                ProfileEntity(
                    name = "Farhan Qureshi",
                    age = 29,
                    gender = "Male",
                    location = "Manchester",
                    profession = "Ethical Finance Officer",
                    education = "Bachelors in Economics",
                    sect = "Sunni",
                    prayerFrequency = "Always",
                    quranConnection = "Daily Tafseer study",
                    hijabOrBeard = "Short beard style",
                    maritalStatus = "Single",
                    bio = "Sports-oriented, focused on Halal microfinance startups, and running charity food drives. Seeking a partner who is compassionate, humble, and ready to establish an Islamic household.",
                    waliInvolvement = "Mother and elder uncle ready to contact"
                ),
                ProfileEntity(
                    name = "Yasmin Al-Saeed",
                    age = 26,
                    gender = "Female",
                    location = "Oxford",
                    profession = "Ph.D. Biotechnology Researcher",
                    education = "Ph.D. in Biological Sciences",
                    sect = "Just Muslim",
                    prayerFrequency = "Usually",
                    quranConnection = "Weekly Halaqas",
                    hijabOrBeard = "Modest dress preference",
                    maritalStatus = "Single",
                    bio = "Academic researcher, plant dad/mom vibes, loves walking along the Thames. Seeking a husband who values sincerity, humor, and respects education as a lifelong journey.",
                    waliInvolvement = "Father ready to converse"
                ),
                ProfileEntity(
                    name = "Amara Siddiqui",
                    age = 24,
                    gender = "Female",
                    location = "Leeds",
                    profession = "Primary Montessori Educator",
                    education = "BA Education",
                    sect = "Sunni",
                    prayerFrequency = "Always",
                    quranConnection = "Teaching Kids Quran",
                    hijabOrBeard = "Wears Abaya & Hijab",
                    maritalStatus = "Single",
                    bio = "Teaching is my calling. Passionate about Montessori styles, custom calligraphy, and clean eating. Striving to build an active, healthy Islamic marriage.",
                    waliInvolvement = "Eldest brother represents me"
                ),
                ProfileEntity(
                    name = "Haroon Rasheed",
                    age = 31,
                    gender = "Male",
                    location = "Cardiff",
                    profession = "Senior Architect",
                    education = "M.Arch Architecture",
                    sect = "Sunni",
                    prayerFrequency = "Usually",
                    quranConnection = "Sincere learner",
                    hijabOrBeard = "Beard observer",
                    maritalStatus = "Divorced (No Kids)",
                    bio = "Calm, thoughtful, passion for sustainable heritage building designs, pottery making, and community mosques. Seeking an open-minded partner who believes in second chances and mutual respect.",
                    waliInvolvement = "Myself and younger sister's husband represent family"
                )
            )

            for (p in seedData) {
                dao.insertProfile(p)
            }
        }
    }
}
