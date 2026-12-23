package af.techhub.fahimassistant.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "conversation_turns", indices = [Index("createdAt")])
data class ConversationTurn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface ConversationDao {
    @Insert suspend fun insert(turn: ConversationTurn)
    @Query("SELECT * FROM conversation_turns ORDER BY createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int = 60): Flow<List<ConversationTurn>>
    @Query("SELECT * FROM conversation_turns ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 20): List<ConversationTurn>
    @Query("DELETE FROM conversation_turns WHERE createdAt < :cutoff")
    suspend fun deleteBefore(cutoff: Long)
    @Query("DELETE FROM conversation_turns")
    suspend fun clear()
}

@Database(entities = [ConversationTurn::class], version = 1, exportSchema = true)
abstract class ConversationDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    companion object {
        @Volatile private var INSTANCE: ConversationDatabase? = null
        fun get(context: Context): ConversationDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, ConversationDatabase::class.java, "fahim_assistant.db")
                .build().also { INSTANCE = it }
        }
    }
}
