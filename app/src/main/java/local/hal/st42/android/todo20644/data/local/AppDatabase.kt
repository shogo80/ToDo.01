package local.hal.st42.android.todo20644.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * ST42 Android課題04 ToDoアプリ
 *
 * データベースオブジェクトクラス。
 *
 * @author Shinzo SAITO
 */
@Database(entities = [Task::class], version = 1)
@TypeConverters(DataTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    /**
     * TaskDAOオブジェクトを生成するメソッド。
     *
     * @return TaskDAOオブジェクト。
     */
    abstract fun createTaskDAO(): TaskDAO

    companion object {
        /**
         * データベースインスタンス。
         */
        private var _instance: AppDatabase? = null

        /**
         * データベースインスタンスを得るメソッド。
         * シングルトンパターンに従ってインスタンスを生成する。
         *
         * @param context コンテキスト。
         * @return データベースインスタンス。
         */
        fun getDatabase(context: Context): AppDatabase {
            if(_instance == null) {
                _instance = Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "todo_db").build()
            }
            return _instance!!
        }
    }
}
