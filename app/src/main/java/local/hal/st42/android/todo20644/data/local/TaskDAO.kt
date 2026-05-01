package local.hal.st42.android.todo20644.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

/**
 * ST42 Android ToDo管理アプリ
 *
 * タスク情報を操作するDAOインターフェース。
 */
@Dao
interface TaskDAO {
    /**
     * 全タスク検索メソッド。
     *
     * @return 検索結果のListオブジェクト。
     */
    @Query("SELECT * FROM tasks ORDER BY deadline ASC")
    suspend fun findAll(): List<Task>

    /**
     * 完了/未完了タスク検索メソッド。
     *
     * @param done 完了フラグ（0:未完了、1:完了）。
     * @return 検索結果のListオブジェクト。
     */
    @Query("SELECT * FROM tasks WHERE done = :done ORDER BY deadline ASC")
    suspend fun findAllByDone(done: Int): List<Task>

    /**
     * 主キーによるタスク検索。
     *
     * @param id 主キー値。
     * @return 主キーに対応するタスク。
     */
    @Query("SELECT * FROM tasks WHERE _id = :id")
    suspend fun findById(id: Long): Task?

    /**
     * タスクを新規登録するメソッド。
     *
     * @param task 登録タスク情報。
     * @return 新規登録されたタスクの主キー値。
     */
    @Insert
    suspend fun insert(task: Task): Long

    /**
     * タスクを更新するメソッド。
     *
     * @param task 更新タスク情報。
     * @return 更新件数。
     */
    @Update
    suspend fun update(task: Task): Int

    /**
     * タスクを削除するメソッド。
     *
     * @param task 削除タスク情報。
     * @return 削除件数。
     */
    @Delete
    suspend fun delete(task: Task): Int
}