package com.pinktune.app.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

// One DataStore file ("pinktune.preferences_pb") inside the app's private storage.
private val Context.pinkStore by preferencesDataStore(name = "pinktune")

/**
 * Local persistence with Jetpack DataStore (Preferences).
 * Lists are saved as small JSON strings. Nothing is lost when the app is closed.
 */
class Store(private val context: Context) {
    private val FAVS = stringPreferencesKey("favorites")
    private val RECENTS = stringPreferencesKey("recents")
    private val PLAYLISTS = stringPreferencesKey("playlists")
    private val HISTORY = stringPreferencesKey("search_history")
    private val NAME = stringPreferencesKey("username")
    private val AVATAR = intPreferencesKey("avatar")
    private val SAVE_HISTORY = booleanPreferencesKey("save_history")
    private val SPARKLES = booleanPreferencesKey("sparkles")

    /** Emits a new UserData every time anything is saved. */
    val userData: Flow<UserData> = context.pinkStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { p ->
            UserData(
                loaded = true,
                // If a key was never saved yet, we show the starter demo data.
                favorites = p[FAVS]?.let(::decodeList) ?: DemoData.defaultFavorites,
                recents = p[RECENTS]?.let(::decodeList) ?: DemoData.defaultRecents,
                playlists = p[PLAYLISTS]?.let(::decodePlaylists) ?: DemoData.defaultPlaylists,
                searchHistory = p[HISTORY]?.let(::decodeList) ?: emptyList(),
                username = p[NAME] ?: "Pinky",
                avatar = p[AVATAR] ?: 0,
                saveHistory = p[SAVE_HISTORY] ?: true,
                sparkles = p[SPARKLES] ?: true
            )
        }

    suspend fun saveFavorites(v: List<String>) { context.pinkStore.edit { it[FAVS] = encodeList(v) } }
    suspend fun saveRecents(v: List<String>) { context.pinkStore.edit { it[RECENTS] = encodeList(v) } }
    suspend fun savePlaylists(v: List<Playlist>) { context.pinkStore.edit { it[PLAYLISTS] = encodePlaylists(v) } }
    suspend fun saveHistory(v: List<String>) { context.pinkStore.edit { it[HISTORY] = encodeList(v) } }
    suspend fun saveName(v: String) { context.pinkStore.edit { it[NAME] = v } }
    suspend fun saveAvatar(v: Int) { context.pinkStore.edit { it[AVATAR] = v } }
    suspend fun saveSaveHistory(v: Boolean) { context.pinkStore.edit { it[SAVE_HISTORY] = v } }
    suspend fun saveSparkles(v: Boolean) { context.pinkStore.edit { it[SPARKLES] = v } }
    suspend fun clearAll() { context.pinkStore.edit { it.clear() } }

    // ---- tiny JSON helpers (org.json is built into Android) ----
    private fun encodeList(list: List<String>): String = JSONArray(list).toString()

    private fun decodeList(json: String): List<String> = try {
        val a = JSONArray(json); List(a.length()) { a.getString(it) }
    } catch (e: Exception) { emptyList() }

    private fun encodePlaylists(list: List<Playlist>): String {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().put("id", p.id).put("name", p.name)
                .put("style", p.styleIndex).put("songs", JSONArray(p.songIds)))
        }
        return arr.toString()
    }

    private fun decodePlaylists(json: String): List<Playlist> = try {
        val a = JSONArray(json)
        List(a.length()) { i ->
            val o = a.getJSONObject(i)
            val s = o.getJSONArray("songs")
            Playlist(o.getString("id"), o.getString("name"), List(s.length()) { s.getString(it) }, o.getInt("style"))
        }
    } catch (e: Exception) { DemoData.defaultPlaylists }
}
