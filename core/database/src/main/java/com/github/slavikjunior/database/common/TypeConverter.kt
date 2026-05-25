package com.github.slavikjunior.database.common

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import javax.inject.Inject

@ProvidedTypeConverter
class TypeConverter
@Inject constructor(
    private val json: Json
) {

    @TypeConverter
    fun fromListOfStringsToJsonString(list: List<String>) = json.encodeToString(list)

    @TypeConverter
    fun fromJsonStringToListOfStrings(string: String): List<String> = json.decodeFromString(string)
}