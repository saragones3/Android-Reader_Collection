/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 16/9/2026
 */

package aragones.sergio.readercollection.data.remote

import aragones.sergio.readercollection.data.remote.model.OpenLibraryDoc
import aragones.sergio.readercollection.data.remote.model.OpenLibrarySearchResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode

class ImageSearchRemoteDataSource(
    private val client: HttpClient,
) {

    suspend fun searchImages(query: String): Result<List<OpenLibraryDoc>> = try {
        val response = client.get("https://openlibrary.org/search.json") {
            parameter("q", query)
            parameter("fields", "cover_i")
        }
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }.mapCatching { response ->
        when (response.status) {
            HttpStatusCode.OK -> {
                response
                    .body<OpenLibrarySearchResponse>()
                    .docs
                    ?.filter { it.cover != null }
                    ?.distinctBy { it.cover }
                    .orEmpty()
            }
            else -> {
                throw IllegalStateException(
                    "Unexpected status code response ${response.status}",
                )
            }
        }
    }
}
