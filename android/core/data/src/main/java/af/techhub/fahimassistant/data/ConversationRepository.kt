package af.techhub.fahimassistant.data

import kotlinx.coroutines.flow.Flow

class ConversationRepository(private val dao: ConversationDao) {
    fun observe(limit: Int = 60): Flow<List<ConversationTurn>> = dao.observeRecent(limit)
    suspend fun add(role: String, content: String) = dao.insert(ConversationTurn(role=role, content=content))
    suspend fun recentForPrompt(limit: Int = 12): List<ConversationTurn> = dao.getRecent(limit).reversed()
    suspend fun clear() = dao.clear()
    suspend fun pruneOlderThan(days: Int = 90) = dao.deleteBefore(System.currentTimeMillis() - days * 86_400_000L)
}
