package local.hal.st42.android.todo20644.data.repository

import local.hal.st42.android.todo20644.TaskFilter
import local.hal.st42.android.todo20644.MODE_INSERT
import local.hal.st42.android.todo20644.data.local.AppDatabase
import local.hal.st42.android.todo20644.data.local.Task
import java.sql.Date

class TaskRepository(private val _db: AppDatabase) {
    private val taskDAO = _db.createTaskDAO()

    /**
     * タスクリストを取得（TaskFilterに基づく）。
     */
    suspend fun getTodoList(taskCategory: TaskFilter): List<Task> {
        return when (taskCategory) {
            TaskFilter.ALL -> taskDAO.findAll()
            TaskFilter.COMPLETED -> taskDAO.findAllByDone(1)
            TaskFilter.INCOMPLETE -> taskDAO.findAllByDone(0)
        }
    }

    /**
     * すべてのタスクを取得。
     */
    suspend fun getAllListData(): List<Task> {
        return taskDAO.findAll()
    }

    /**
     * 特定タスクを取得。
     */
    suspend fun getOneTask(id: Long): Task? {
        return taskDAO.findById(id)
    }

    /**
     * タスクを保存（追加/更新）。
     */
    suspend fun saveMemo(mode: Int, id: Long, name: String, deadline: Date?, done: Boolean, note: String): Boolean {
        val task = Task(
            _id = if (mode == MODE_INSERT) 0 else id,
            name = name,
            deadline = if (deadline?.time == 0L) null else Date(deadline!!.time),
            done = done,
            note = note
        )
        return if (mode == MODE_INSERT) {
            taskDAO.insert(task) > 0
        } else {
            taskDAO.update(task) > 0
        }
    }

    /**
     * タスクを削除。
     */
    suspend fun deleteTask(id: Long): Boolean {
        val task = taskDAO.findById(id) ?: return false
        return taskDAO.delete(task) > 0
    }

    /**
     * 完了タスクを取得。
     */
    suspend fun findCompleted(): List<Task> {
        return taskDAO.findAllByDone(1)
    }

    /**
     * 未完了タスクを取得。
     */
    suspend fun findIncomplete(): List<Task> {
        return taskDAO.findAllByDone(0)
    }

    /**
     * 完了フラグを更新。
     */
    suspend fun updateDone(taskId: Long, done: Boolean): Boolean {
        val task = taskDAO.findById(taskId) ?: return false
        val updatedTask = task.copy(done = done)
        return taskDAO.update(updatedTask) > 0
    }
}