package com.tiveo.mobile.ui

import androidx.compose.runtime.saveable.Saver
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
