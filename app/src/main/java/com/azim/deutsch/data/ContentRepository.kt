@file:OptIn(ExperimentalSerializationApi::class)

package com.azim.deutsch.data

import android.content.Context
import com.azim.deutsch.data.model.ListeningContent
import com.azim.deutsch.data.model.ListeningLoad
import com.azim.deutsch.data.model.Topic
import com.azim.deutsch.data.model.TopicLoad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

/**
 * Reads all learning content from assets/content. Any file named topic_NN.json is picked up
 * automatically, so adding or replacing files never needs a code change.
 */
class ContentRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
        allowTrailingComma = true
        allowComments = true
    }

    private val topicFile = Regex("""topic_(\d+)\.json""")

    suspend fun loadTopics(): List<TopicLoad> = withContext(Dispatchers.IO) {
        val files = context.assets.list(CONTENT_DIR).orEmpty()
            .mapNotNull { name -> topicFile.matchEntire(name)?.let { name to it.groupValues[1].toInt() } }
            .sortedBy { it.second }
        files.map { (name, number) ->
            try {
                val topic = json.decodeFromString<Topic>(readAsset("$CONTENT_DIR/$name"))
                TopicLoad(name, number, topic, null)
            } catch (e: Exception) {
                TopicLoad(name, number, null, "${e::class.simpleName}: ${e.message}")
            }
        }
    }

    suspend fun loadListening(): ListeningLoad = withContext(Dispatchers.IO) {
        try {
            val content = json.decodeFromString<ListeningContent>(readAsset("$CONTENT_DIR/$LISTENING_FILE"))
            ListeningLoad(content.tracks, null)
        } catch (e: Exception) {
            ListeningLoad(emptyList(), "$LISTENING_FILE: ${e::class.simpleName}: ${e.message}")
        }
    }

    fun assetExists(path: String): Boolean = try {
        context.assets.open(normalizeAssetPath(path)).close()
        true
    } catch (_: Exception) {
        false
    }

    private fun readAsset(path: String): String =
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }

    companion object {
        const val CONTENT_DIR = "content"
        const val LISTENING_FILE = "horen_a2.json"
        fun normalizeAssetPath(path: String) = path.trim().removePrefix("/").removePrefix("assets/")
    }
}
