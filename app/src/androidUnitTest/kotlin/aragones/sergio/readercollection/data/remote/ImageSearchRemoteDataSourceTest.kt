/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 16/9/2026
 */

@file:Suppress("ktlint:standard:max-line-length")

package aragones.sergio.readercollection.data.remote

import aragones.sergio.readercollection.data.remote.model.OpenLibraryDoc
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json

class ImageSearchRemoteDataSourceTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `GIVEN success response WHEN searchImages THEN returns list of docs`() = runTest {
        val mockEngine = MockEngine {
            respond(
                content = """{"docs": [{"title":"Don Quijote","cover_i":12345},{"title":"Don Quijote de la mancha","cover_i":54321}]}""",
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    ContentType.Application.Json.toString(),
                ),
            )
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(json, contentType = ContentType.Any)
            }
        }
        val dataSource = ImageSearchRemoteDataSource(client)
        val result = dataSource.searchImages("Don Quijote")

        assertTrue(result.isSuccess)
        assertEquals(
            listOf(
                OpenLibraryDoc(12345),
                OpenLibraryDoc(54321),
            ),
            result.getOrNull(),
        )
    }

    @Test
    fun `GIVEN success response with null and repeated values WHEN searchImages THEN returns filtered list of docs`() =
        runTest {
            val mockEngine = MockEngine {
                respond(
                    content = """{"docs": [{"title":"Don Quijote","cover_i":12345},{"title":"Don Quijote de la mancha","cover_i":null},{"title":"Don Quijote de la mancha","cover_i":54321},{"title":"Don Quijote de la mancha","cover_i":12345}]}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        HttpHeaders.ContentType,
                        ContentType.Application.Json.toString(),
                    ),
                )
            }
            val client = HttpClient(mockEngine) {
                install(ContentNegotiation) {
                    json(json, contentType = ContentType.Any)
                }
            }
            val dataSource = ImageSearchRemoteDataSource(client)
            val result = dataSource.searchImages("Don Quijote")

            assertTrue(result.isSuccess)
            assertEquals(
                listOf(
                    OpenLibraryDoc(12345),
                    OpenLibraryDoc(54321),
                ),
                result.getOrNull(),
            )
        }

    @Test
    fun `GIVEN failure status response WHEN searchImages THEN returns failure result`() = runTest {
        val mockEngine = MockEngine {
            respond(
                content = "Internal Error",
                status = HttpStatusCode.InternalServerError,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Text.Plain.toString()),
            )
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(json, contentType = ContentType.Any)
            }
        }
        val dataSource = ImageSearchRemoteDataSource(client)
        val result = dataSource.searchImages("Don Quijote")

        assertTrue(result.isFailure)
    }
}
