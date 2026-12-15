/*
 * Copyright (c) 2024 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 29/3/2024
 */

package aragones.sergio.readercollection.domain

import aragones.sergio.readercollection.data.remote.model.ALL_GENRES
import aragones.sergio.readercollection.data.remote.model.BookResponse
import aragones.sergio.readercollection.data.remote.model.FORMATS
import aragones.sergio.readercollection.data.remote.model.GENRES
import aragones.sergio.readercollection.data.remote.model.GenreResponse
import aragones.sergio.readercollection.data.remote.model.GoogleBookResponse
import aragones.sergio.readercollection.data.remote.model.STATES
import aragones.sergio.readercollection.data.remote.model.SagaResponse
import aragones.sergio.readercollection.data.remote.model.UserResponse
import aragones.sergio.readercollection.domain.model.Book
import aragones.sergio.readercollection.domain.model.Saga
import aragones.sergio.readercollection.domain.model.User

fun Book.toRemoteData(): BookResponse = BookResponse(
    id = id,
    title = title,
    subtitle = subtitle,
    authors = authors,
    publisher = publisher,
    publishedDate = publishedDate,
    readingDate = readingDate,
    description = description,
    summary = summary,
    isbn = isbn,
    pageCount = pageCount,
    categories = categories?.map { it.id },
    averageRating = averageRating,
    ratingsCount = ratingsCount,
    rating = rating,
    thumbnail = thumbnail,
    image = image,
    format = format,
    language = language,
    state = state,
    priority = priority,
    sagaId = sagaId,
    sagaPosition = sagaPosition,
)

fun BookResponse.toDomain(): Book = Book(
    id = id,
    title = title,
    subtitle = subtitle,
    authors = authors,
    publisher = publisher,
    publishedDate = publishedDate,
    readingDate = readingDate,
    description = description,
    summary = summary,
    isbn = isbn,
    pageCount = pageCount,
    categories = categories
        ?.filter { it.isNotEmpty() }
        ?.map { it.toGenre() }
        ?.distinct(),
    averageRating = averageRating,
    ratingsCount = ratingsCount,
    rating = rating,
    thumbnail = thumbnail,
    image = image,
    format = format,
    language = language,
    state = state,
    priority = priority,
    sagaId = sagaId,
    sagaPosition = sagaPosition,
)

fun GoogleBookResponse.toDomain(): Book = Book(
    id = id,
    title = StringBuilder()
        .append(volumeInfo.title ?: "")
        .append(" ")
        .append(volumeInfo.subtitle ?: "")
        .toString(),
    subtitle = null,
    authors = volumeInfo.authors,
    publisher = volumeInfo.publisher,
    publishedDate = volumeInfo.publishedDate,
    readingDate = null,
    description = volumeInfo.description,
    summary = null,
    isbn = getGoogleBookIsbn(),
    pageCount = volumeInfo.pageCount ?: 0,
    categories = getCategories(),
    averageRating = volumeInfo.averageRating ?: 0.0,
    ratingsCount = volumeInfo.ratingsCount ?: 0,
    rating = 0.0,
    thumbnail = getGoogleBookThumbnail(),
    image = getGoogleBookImage(),
    format = FORMATS.firstOrNull()?.id,
    language = volumeInfo.language,
    state = STATES.firstOrNull()?.id,
    priority = -1,
    sagaId = null,
    sagaPosition = -1,
)

fun String.toGenre(): GenreResponse {
    var genre: GenreResponse? = null
    for (genres in ALL_GENRES.values) {
        genre = genre ?: genres
            .toSet()
            .run {
                firstOrNull {
                    it.name.equals(this@toGenre, true)
                } ?: firstOrNull {
                    val regex = "\\b${Regex.escape(it.name)}".toRegex(RegexOption.IGNORE_CASE)
                    regex.containsMatchIn(this@toGenre)
                }
            }?.let { selectedGenre ->
                GENRES.firstOrNull { it.id == selectedGenre.id }
            }
    }
    return genre ?: GenreResponse(this.uppercase(), this)
}

fun UserResponse.toDomain(): User = User(
    id = id,
    username = username,
    status = status,
)

fun User.toRemoteData(): UserResponse = UserResponse(
    id = id,
    username = username,
    status = status,
)

fun Saga.toRemoteData(): SagaResponse = SagaResponse(
    id = id,
    name = name,
)

fun SagaResponse.toDomain(): Saga = Saga(
    id = id,
    name = name,
    books = emptyList(),
)
