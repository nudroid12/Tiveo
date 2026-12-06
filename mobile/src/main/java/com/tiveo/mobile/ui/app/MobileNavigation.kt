package com.tiveo.mobile.ui

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.Saver
import com.tiveo.mobile.core.storage.LibraryPlaybackEntry
import com.tiveo.shared.core.search.MediaEntityKind
import com.tiveo.shared.core.search.MediaEntityTarget
import com.tiveo.mobile.core.model.MediaItem

internal val MobileDetailSaver = Saver<MediaItem?, ArrayList<String>>(
    save = { ArrayList(MobileNavigationSnapshot.media(it)) },
    restore = { MobileNavigationSnapshot.restoreMedia(it) },
)
internal val MobileDetailStackSaver = Saver<List<MediaItem>, ArrayList<String>>(
    save = { ArrayList(MobileNavigationSnapshot.stack(it)) },
    restore = { MobileNavigationSnapshot.restoreStack(it) },
)
internal val MobileEntitySaver = Saver<MediaEntityTarget?, ArrayList<String>>(
    save = { target ->
        arrayListOf(target?.kind?.name.orEmpty(), target?.name?.take(512).orEmpty(),
            target?.tmdbId?.toString().orEmpty())
    },
    restore = { fields ->
        if (fields.size != 3 || fields[1].isBlank() || fields[1].length > 512) null
        else MediaEntityKind.entries.firstOrNull { it.name == fields[0] }?.let {
            MediaEntityTarget(it, fields[1], fields[2].toLongOrNull())
        }
    },
)

internal class MobileNavigation(
    mediaState: MutableState<MediaItem?>,
    entityState: MutableState<MediaEntityTarget?>,
    libraryEntryState: MutableState<LibraryPlaybackEntry?>,
    backStackState: MutableState<List<MediaItem>>,
    playFeaturedState: MutableState<Boolean>,
) {
    private var media by mediaState
    private var entity by entityState
    private var libraryEntry by libraryEntryState
    private var backStack by backStackState
    private var playFeatured by playFeaturedState

    fun openDetails(item: MediaItem) {
        backStack = emptyList()
        libraryEntry = null
        media = item
    }

    fun openFeatured(item: MediaItem) {
        backStack = emptyList()
        libraryEntry = null
        playFeatured = true
        media = item
    }

    fun openPlaybackDetails(entry: LibraryPlaybackEntry) {
        backStack = emptyList()
        libraryEntry = entry
        media = entry.media
    }

    fun openRelated(item: MediaItem) {
        media?.let { backStack = backStack + it }
        libraryEntry = null
        media = item
    }

    fun openEntityResult(item: MediaItem) {
        openRelated(item)
        entity = null
    }

    fun closeDetails() {
        playFeatured = false
        val previous = backStack.lastOrNull()
        if (previous == null) {
            media = null
            libraryEntry = null
        } else {
            media = previous
            backStack = backStack.dropLast(1)
        }
    }
}
