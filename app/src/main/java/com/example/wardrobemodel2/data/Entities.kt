package com.example.wardrobemodel2.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

enum class ClothingType {
    SHIRT, PANTS, SHOES, ACCESSORIES, JACKET, DRESS, SKIRT, OTHER
}

enum class LaundryStatus {
    READY, TO_WASH, DRYING, FOLDED, OUT
}

@Entity(tableName = "clothing_items")
data class ClothingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val imageUri: String,
    val type: ClothingType,
    val colorHex: String,
    val occasion: String,
    val season: String,
    val wearCount: Int = 0,
    val lastWorn: Long? = null,
    val laundryStatus: LaundryStatus = LaundryStatus.READY
)

@Entity(tableName = "outfits")
data class Outfit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val clothingItemIds: List<Long>,
    val dateCreated: Long = System.currentTimeMillis()
)

class Converters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listLongType = Types.newParameterizedType(List::class.java, java.lang.Long::class.java)
    private val adapter: JsonAdapter<List<Long>> = moshi.adapter(listLongType)

    @TypeConverter
    fun fromList(value: List<Long>?): String? {
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toList(value: String?): List<Long>? {
        return value?.let { adapter.fromJson(it) }
    }
}
