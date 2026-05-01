package local.hal.st42.android.todo20644

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import local.hal.st42.android.todo20644.data.local.AppDatabase
import local.hal.st42.android.todo20644.data.local.Task
import local.hal.st42.android.todo20644.data.repository.TaskRepository
import local.hal.st42.android.todo20644.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * ST42 課題4 ToDo管理アプリ
 *
 * 第1画面表示用アクティビティクラス。
 * タスクリストを表示する。
 *
 * @author Shinzo SAITO
 */
class MainActivity : AppCompatActivity() {
    /**
     * ビューバインディングオブジェクト。
     */
    private lateinit var _activityMainBinding: ActivityMainBinding
    /**
     * タスク情報に関するリポジトリオブジェクト。
     */
    private lateinit var _taskRepository: TaskRepository
    /**
     * リストビューに表示するメニューリストの種類を表すフィールド。
     */
    private var _taskCategory: TaskFilter = TaskFilter.ALL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        _activityMainBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(_activityMainBinding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = AppDatabase.getDatabase(this@MainActivity)
        _taskRepository = TaskRepository(db)
        _taskCategory = loadFilterFromPreferences()

        _activityMainBinding.tbMain.setOnMenuItemClickListener(ToolbarMenuClickListener())
        _activityMainBinding.fabAdd.setOnClickListener(FabAddClickListener())

        val layout = LinearLayoutManager(this@MainActivity)
        _activityMainBinding.rvTask.setLayoutManager(layout)
        val decoration = DividerItemDecoration(this@MainActivity, layout.orientation)
        _activityMainBinding.rvTask.addItemDecoration(decoration)

        createRecyclerView()
    }

    /**
     * リサイクラービューを生成するメソッド。
     */
    private fun createRecyclerView() {
        lifecycleScope.launch {
            val todoList = _taskRepository.getTodoList(_taskCategory)
            val adapter = ToDoListAdapter(todoList)
            _activityMainBinding.rvTask.adapter = adapter
        }
    }

    /**
     * リサイクラービューで利用するビューホルダクラス。
     *
     * @param itemView リスト1行分の画面部品。
     */
    private class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        /**
         * タスク名表示用TextViewプロパティ。
         */
        val tvTaskNameRow: TextView = itemView.findViewById(R.id.tvName)

        /**
         * 期限表示用TextViewプロパティ。
         */
        val tvTaskDeadlineRow: TextView = itemView.findViewById(R.id.tvDeadline)

        /**
         * チェックボックス表示用プロパティ。
         */
        val cbCompleteRow: CheckBox = itemView.findViewById(R.id.cbDone)
    }

    /**
     * リサイクラービューで利用するアダプタクラス。
     *
     * @property _listData リストデータ。
     */
    private inner class ToDoListAdapter(
        private val _listData: List<Task>
    ) : RecyclerView.Adapter<TaskViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
            val inflater = LayoutInflater.from(this@MainActivity)
            val row = inflater.inflate(R.layout.row_task, parent, false)
            return TaskViewHolder(row)
        }

        override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
            val item = _listData[position]
            holder.tvTaskNameRow.text = item.name
            holder.tvTaskNameRow.tag = item._id
            val id = item._id
            val name = item.name
            val deadline = item.deadline
            val done = item.done

            val deadlineMs = deadline?.time ?: 0L
            val textView = holder.tvTaskDeadlineRow
            val sdf = SimpleDateFormat(getString(R.string.date_format), Locale.JAPAN)
            val deadlineText: String = if (deadlineMs == 0L) {
                textView.setTextAppearance(R.style.DeadlineText_Unset)
                getString(R.string.tv_row_text2, getString(R.string.unset_deadline))
            } else {
                val deadlineCal = Calendar.getInstance().apply {
                    timeInMillis = deadlineMs
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                val todayCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                when {
                    deadlineCal.before(todayCal) -> {
                        textView.setTextAppearance(R.style.DeadlineText_Expired)
                        getString(R.string.tv_row_text2, sdf.format(deadlineCal.time))
                    }
                    deadlineCal.timeInMillis == todayCal.timeInMillis -> {
                        textView.setTextAppearance(R.style.DeadlineText_Today)
                        getString(R.string.tv_row_text2, getString(R.string.today_deadline))
                    }
                    else -> {
                        textView.setTextAppearance(R.style.DeadlineText_Upcoming)
                        getString(R.string.tv_row_text2, sdf.format(deadlineCal.time))
                    }
                }
            }
            textView.text = deadlineText
            holder.cbCompleteRow.setOnCheckedChangeListener(null)
            holder.cbCompleteRow.isChecked = done == true

            holder.cbCompleteRow.setOnCheckedChangeListener { _, isChecked ->
                val newDoneValue = if (isChecked) true else false
                lifecycleScope.launch {
                    _taskRepository.updateDone(id, newDoneValue)
                    createRecyclerView()
                }
            }

            holder.itemView.setOnClickListener {
                val intent = Intent(this@MainActivity, ToDoEditActivity::class.java)
                intent.putExtra("mode", MODE_EDIT)
                intent.putExtra("idNo", id)
                intent.putExtra("name", name)
                startActivity(intent)
            }
        }

        override fun getItemCount(): Int {
            return _listData.size
        }
    }

    override fun onResume() {
        super.onResume()
        createRecyclerView()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_options_activity_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_filter_all -> {
                _taskCategory = TaskFilter.ALL
                findViewById<TextView>(R.id.menuFilter).text = getString(R.string.menu_list_all)
                saveFilterToPreferences(_taskCategory)
                createRecyclerView()
                true
            }
            R.id.menu_filter_completed -> {
                _taskCategory = TaskFilter.COMPLETED
                findViewById<TextView>(R.id.menuFilter).text = getString(R.string.menu_list_complete)
                saveFilterToPreferences(_taskCategory)
                createRecyclerView()
                true
            }
            R.id.menu_filter_incomplete -> {
                _taskCategory = TaskFilter.INCOMPLETE
                findViewById<TextView>(R.id.menu_filter_incomplete).text = getString(R.string.menu_list_incomplete)
                saveFilterToPreferences(_taskCategory)
                createRecyclerView()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * ツールバーのメニューがタップされた時のリスナクラス。
     */
    private inner class ToolbarMenuClickListener : Toolbar.OnMenuItemClickListener {
        override fun onMenuItemClick(item: MenuItem?): Boolean {
            var returnVal = true
            if (item?.itemId == R.id.menu_filter_all) {
                _taskCategory = TaskFilter.ALL
                findViewById<TextView>(R.id.menuFilter).text = getString(R.string.menu_list_all)
                saveFilterToPreferences(_taskCategory)
                createRecyclerView()
            } else if (item?.itemId == R.id.menu_filter_completed) {
                _taskCategory = TaskFilter.COMPLETED
                findViewById<TextView>(R.id.menuFilter).text = getString(R.string.menu_list_complete)
                saveFilterToPreferences(_taskCategory)
                createRecyclerView()
            } else if (item?.itemId == R.id.menu_filter_incomplete) {
                _taskCategory = TaskFilter.INCOMPLETE
                findViewById<TextView>(R.id.menu_filter_incomplete).text = getString(R.string.menu_list_incomplete)
                saveFilterToPreferences(_taskCategory)
                createRecyclerView()
            } else {
                returnVal = false
            }
            return returnVal
        }
    }

    /**
     * FABがタップされた時のリスナクラス。
     */
    private inner class FabAddClickListener : View.OnClickListener {
        override fun onClick(view: View?) {
            if (view != null) {
                val intent = Intent(this@MainActivity, ToDoEditActivity::class.java)
                intent.putExtra("mode", MODE_INSERT)
                startActivity(intent)
            }
        }
    }

    private fun saveFilterToPreferences(category: TaskFilter) {
        val prefs = getPreferences(MODE_PRIVATE)
        prefs.edit().putString("task_filter", category.name).apply()
    }

    private fun loadFilterFromPreferences(): TaskFilter {
        val prefs = getPreferences(MODE_PRIVATE)
        val name = prefs.getString("task_filter", TaskFilter.ALL.name) ?: TaskFilter.ALL.name
        return TaskFilter.valueOf(name)
    }
}