package com.music.bitchord.data

import com.music.bitchord.data.model.Song
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A downloaded track is still a YouTube upload: the download only adds a
 * [Song.localUri] to the row, and Song Info must keep working for it (#2751).
 */
class SongInfoLookupTest {
    private fun song(videoId: String, localUri: String? = null) = Song(
        videoId = videoId,
        title = "Love Me Harder",
        artist = "Ariana Grande, The Weeknd",
        thumbnailUrl = null,
        localUri = localUri,
    )

    @Test fun looksUpAStreamedTrack() {
        assertTrue(hasYoutubeUpload(song("abcdefghijk")))
    }

    @Test fun looksUpADownloadedTrack() {
        assertTrue(hasYoutubeUpload(song("abcdefghijk", "content://media/external/audio/media/42")))
    }

    @Test fun skipsAnImportedFile() {
        assertFalse(hasYoutubeUpload(song("content://media/external/audio/media/42")))
        assertFalse(hasYoutubeUpload(song("file:///storage/emulated/0/Music/track.mp3")))
    }

    @Test fun skipsARemoteStream() {
        assertFalse(hasYoutubeUpload(song("https://example.com/track.flac", "https://example.com/track.flac")))
    }
}
