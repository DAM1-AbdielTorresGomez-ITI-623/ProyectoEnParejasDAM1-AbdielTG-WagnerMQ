package cr.ac.utn.rota.data.local

import androidx.room.TypeConverter
import cr.ac.utn.rota.domain.model.ItemCategory
import cr.ac.utn.rota.domain.model.ItemStatus
import cr.ac.utn.rota.domain.model.RequestStatus
import java.time.Instant
import org.json.JSONArray

class Converters {
    @TypeConverter
    fun fromInstant(value: Instant?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toInstant(value: String?): Instant? {
        return value?.let { Instant.parse(it) }
    }

    @TypeConverter
    fun fromItemStatus(value: ItemStatus?): String? {
        return value?.name
    }

    @TypeConverter
    fun toItemStatus(value: String?): ItemStatus? {
        return value?.let { ItemStatus.valueOf(it) }
    }

    @TypeConverter
    fun fromItemCategory(value: ItemCategory?): String? {
        return value?.name
    }

    @TypeConverter
    fun toItemCategory(value: String?): ItemCategory? {
        return value?.let { ItemCategory.valueOf(it) }
    }

    @TypeConverter
    fun fromRequestStatus(value: RequestStatus?): String? {
        return value?.name
    }

    @TypeConverter
    fun toRequestStatus(value: String?): RequestStatus? {
        return value?.let { RequestStatus.valueOf(it) }
    }

    @TypeConverter
    fun fromImageUris(value: List<String>): String {
        return JSONArray(value).toString()
    }

    @TypeConverter
    fun toImageUris(value: String): List<String> {
        val array = JSONArray(value)
        return List(array.length()) { array.getString(it) }
    }
}
