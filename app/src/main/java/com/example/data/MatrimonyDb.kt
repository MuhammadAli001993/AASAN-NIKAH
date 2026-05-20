package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val age: Int,
    val gender: String,
    val location: String,
    val profession: String,
    val education: String,
    val sect: String,
    val prayerFrequency: String,
    val quranConnection: String,
    val hijabOrBeard: String,
    val maritalStatus: String,
    val bio: String,
    val waliInvolvement: String,
    val isLiked: Boolean = false,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileId: Int,
    val senderName: String,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromMe: Boolean
)

@Dao
interface MatrimonyDao {
    @Query("SELECT * FROM profiles WHERE isCurrentUser = 0 ORDER BY id ASC")
    fun getDiscoveredProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentUserProfile(): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Int): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Query("UPDATE profiles SET isLiked = :isLiked WHERE id = :id")
    suspend fun updateLikeStatus(id: Int, isLiked: Boolean)

    @Query("SELECT * FROM messages WHERE profileId = :profileId ORDER BY timestamp ASC")
    fun getMessagesForProfile(profileId: Int): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long

    @Query("SELECT * FROM profiles WHERE isLiked = 1 AND isCurrentUser = 0")
    fun getLikedProfiles(): Flow<List<ProfileEntity>>
    
    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun getProfilesCount(): Int
}

@Database(entities = [ProfileEntity::class, MessageEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun matrimonyDao(): MatrimonyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aasan_nikaah_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
