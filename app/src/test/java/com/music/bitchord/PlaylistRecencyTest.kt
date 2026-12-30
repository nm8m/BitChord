package com.music.bitchord

import com.music.bitchord.data.PlaylistRecency
import com.music.bitchord.data.model.UserPlaylist
import org.junit.Assert.assertEquals
import org.junit.Test

/** The picker's ordering: what someone adds to often should be at the top. */
class PlaylistRecencyTest {
    private fun playlist(id: String) = UserPlaylist(
        playlistId = id,
        title = id,
        subtitle = "",
        thumbnailUrl = null,
    )

    @Test
    fun mostRecentlyAddedToComesFirst() {
        val order = PlaylistRecency.order(
            listOf(playlist("a"), playlist("b"), playlist("c")),
            mapOf("a" to 100L, "b" to 300L, "c" to 200L),
        )
        assertEquals(listOf("b", "c", "a"), order.map { it.playlistId })
    }

    @Test
    fun playlistsWithNoRecordedAddKeepTheirOrderAtTheEnd() {
        val order = PlaylistRecency.order(
            listOf(playlist("x"), playlist("y"), playlist("a")),
            mapOf("a" to 100L),
        )
        assertEquals(listOf("a", "x", "y"), order.map { it.playlistId })
    }

    @Test
    fun equalTimesKeepTheOrderTheyArrivedIn() {
        val order = PlaylistRecency.order(
            listOf(playlist("a"), playlist("b")),
            mapOf("a" to 50L, "b" to 50L),
        )
        assertEquals(listOf("a", "b"), order.map { it.playlistId })
    }

    @Test
    fun withNothingRecordedTheListIsUntouched() {
        val given = listOf(playlist("a"), playlist("b"))
        assertEquals(given, PlaylistRecency.order(given, emptyMap()))
    }
}
