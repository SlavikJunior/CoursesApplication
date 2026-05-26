package com.github.slavikjunior.api.domain.model

import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Serializable
@JvmInline
value class ID(val value: String) {

    init {

        require(value.isNotBlank()) { "ID cannot be empty" }
    }

    companion object {
        fun random(): ID {
            return ID(
                value = Uuid.random().toString()
            )
        }
    }
}