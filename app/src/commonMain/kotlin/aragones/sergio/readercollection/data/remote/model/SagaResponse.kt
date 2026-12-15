/*
 * Copyright (c) 2026 Sergio Aragonés. All rights reserved.
 * Created by Sergio Aragonés on 29/9/2026
 */

package aragones.sergio.readercollection.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SagaResponse(
    @SerialName("id")
    override val id: String,
    @SerialName("name")
    val name: String,
) : BaseModel<String>
