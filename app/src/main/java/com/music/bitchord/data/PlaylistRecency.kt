package com.music.bitchord.data

import android.content.Context
import android.content.SharedPreferences
import com.music.bitchord.data.model.UserPlaylist
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * When a playlist last had a track added, so the picker can offer the ones in
 * use at the top.
 *
 * Neither list the picker draws states this itself: YouTube's playlist rows
 * carry no modified date, and the device's own playlists are a flat file. So
 * the time is remembered here, keyed by the same playlist id the picker holds,
 * and applied to whatever it was given.
 *
 * Nothing is read back out except for ordering, so the record is a plain
 * `id:millis` per line rather than a document.
 */
object PlaylistRecency {
    private const val PREF_NAME = "bitchord_playlist_recency"
    private const val KEY_TIMES = "times"

    private var prefs: SharedPreferences? = null
    private val _times = MutableStateFlow<Map<String, Long>>(emptyMap())

    /** The last add per playlist id, empty until one is recorded. */
    val times: StateFlow<Map<String, Long>> = _times.asStateFlow()

    fun init(context: Context) {
        val store = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs = store
        _times.value = read(store.getString(KEY_TIMES, null))
    }

    /** Records that [playlistIds] just took a track. */
    fun record(playlistIds: Collection<String>, at: Long = System.currentTimeMillis()) {
        if (playlistIds.isEmpty()) return
        val next = _times.value.toMutableMap()
        playlistIds.forEach { next[it] = at }
        _times.value = next
        prefs?.edit()?.putString(KEY_TIMES, write(next))?.apply()
    }

    /** [playlists] with the most recently added-to first. */
    fun sort(playlists: List<UserPlaylist>): List<UserPlaylist> = order(playlists, _times.value)

    /**
     * [playlists] ordered by [times], newest first.
     *
     * Playlists with no recorded add go after the rest, in the order they came
     * in: the sort is stable, so the feed's own order survives among them.
     */
    fun order(playlists: List<UserPlaylist>, times: Map<String, Long>): List<UserPlaylist> {
        if (times.isEmpty()) return playlists
        return playlists.sortedWith(
            compareByDescending { times[it.playlistId] ?: Long.MIN_VALUE },
        )
    }

    private fun read(raw: String?): Map<String, Long> {
        if (raw.isNullOrEmpty()) return emptyMap()
        return raw.lineSequence().mapNotNull { line ->
            val cut = line.lastIndexOf(':')
            if (cut <= 0) return@mapNotNull null
            val id = line.substring(0, cut)
            val at = line.substring(cut + 1).toLongOrNull() ?: return@mapNotNull null
            id to at
        }.toMap()
    }

    private fun write(times: Map<String, Long>): String =
        times.entries.joinToString("\n") { "${it.key}:${it.value}" }
}
