package local.hal.st42.android.todo20644.data.local

import androidx.room.TypeConverter
import java.sql.Date

/**
 * ST42 Android ToDo管理アプリ
 *
 * データベース上のデータ型とKotlinのデータ型を変換するクラス。
 */
class DataTypeConverter {
    @TypeConverter
    fun toDate(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun toLong(value: Date?): Long? {
        return value?.time
    }
}