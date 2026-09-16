/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 16/9/2026
 */

package aragones.sergio.readercollection.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenLibrarySearchResponse(
    @SerialName("docs")
    val docs: List<OpenLibraryDoc>? = null,
)

@Serializable
data class OpenLibraryDoc(
    @SerialName("cover_i")
    val cover: Long? = null,
    val imageUrl: String? = cover?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" },
)
