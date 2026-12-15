/*
 * Copyright (c) 2024 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 29/3/2024
 */

package com.aragones.sergio.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book")
data class Book(
    @PrimaryKey
    override val id: String,
    val title: String?,
    val subtitle: String?,
    val authors: List<String>?,
    val publisher: String?,
    val publishedDate: Long?,
    val readingDate: Long?,
    val description: String?,
    val summary: String?,
    val isbn: String?,
    val pageCount: Int,
    val categories: List<String>?,
    val averageRating: Double,
    val ratingsCount: Int,
    val rating: Double,
    val thumbnail: String?,
    val image: String?,
    val format: String?,
    val language: String?,
    var state: String?,
    var priority: Int,
    var sagaId: String?,
    var sagaPosition: Int,
) : BaseEntity<String>