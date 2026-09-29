/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 28/9/2026
 */

package aragones.sergio.readercollection.domain.model

data class Saga(
    val id: String,
    val name: String,
    val books: List<Book>,
) {
    constructor(id: String) : this(
        id = id,
        name = "",
        books = emptyList(),
    )
}