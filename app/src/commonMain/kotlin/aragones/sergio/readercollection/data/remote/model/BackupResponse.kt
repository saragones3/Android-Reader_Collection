/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 29/9/2026
 */

package aragones.sergio.readercollection.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BackupResponse(
    @SerialName("books")
    val books: List<BookResponse> = emptyList(),
    @SerialName("sagas")
    val sagas: List<SagaResponse> = emptyList(),
)
