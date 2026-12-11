/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 28/9/2026
 */

package com.aragones.sergio.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saga")
data class Saga(
    @PrimaryKey
    override val id: String,
    val name: String,
) : BaseEntity<String>
