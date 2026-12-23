package af.techhub.fahimassistant.data

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AssistantApi(baseUrl: String) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()
    private val endpoint = baseUrl.trimEnd('/') + "/v1/chat"
    fun ask(message: String, history: List<Pair<String, String>>): String {
        val messages = org.json.JSONArray()
        history.forEach { (role, content) -> messages.put(JSONObject().put("role", role).put("content", content)) }
        messages.put(JSONObject().put("role", "user").put("content", message))
        val body = JSONObject().put("messages", messages).toString()
            .toRequestBody("application/json".toMediaType())
        val request = Request.Builder().url(endpoint).post(body).build()
        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IllegalStateException("Backend ${response.code}: $text")
            return JSONObject(text).getString("reply")
        }
    }
}
