package local.hal.st42.android.todo20644.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.sql.Date

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "_id")
    val _id: Long = 0,
    val name: String,
    val deadline: Date?,
    val done: Boolean,
    val note: String
)
