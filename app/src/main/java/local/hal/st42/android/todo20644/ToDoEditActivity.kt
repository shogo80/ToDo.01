package local.hal.st42.android.todo20644

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import local.hal.st42.android.todo20644.data.local.AppDatabase
import local.hal.st42.android.todo20644.data.repository.TaskRepository
import local.hal.st42.android.todo20644.databinding.ActivityToDoEditBinding
import java.sql.Date
import java.util.Calendar

class ToDoEditActivity : AppCompatActivity() {
    private var mode = MODE_INSERT
    private var idNo: Long = 0
    private lateinit var binding: ActivityToDoEditBinding
    private lateinit var taskRepository: TaskRepository
    private var deadline: Date? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityToDoEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = AppDatabase.getDatabase(applicationContext)
        taskRepository = TaskRepository(db)
        binding.tbEdit.setNavigationOnClickListener { finish() }
        binding.tbEdit.setOnMenuItemClickListener(ToolbarMenuItemClickListener())
        binding.tvDeadlineText.setOnClickListener { showDatePickerDialog() }

        mode = intent.getIntExtra("mode", MODE_INSERT)
        if (mode == MODE_INSERT) {
            binding.tbEdit.title = getString(R.string.tv_title_insert)
            binding.tilName.hint = getString(R.string.tv_input_name)
            binding.tilNote.hint = getString(R.string.tv_input_note)
            binding.tvDeadlineText.text = getString(R.string.tv_deadline_text)
            deadline = Date(0L)
            binding.tbEdit.menu.findItem(R.id.menuDelete)?.isVisible = false
        } else {
            idNo = intent.getLongExtra("idNo", 0)
            binding.tbEdit.title = getString(R.string.tv_title_edit)
            binding.tilName.hint = getString(R.string.tv_input_name)
            binding.tilNote.hint = getString(R.string.tv_input_note)
            lifecycleScope.launch {
                taskRepository.getOneTask(idNo)?.let { task ->
                    binding.etInputName.setText(task.name)
                    binding.etInputNote.setText(task.note)
                    val cal = Calendar.getInstance()
                    deadline = task.deadline ?: Date(0L)
                    if (deadline?.time != 0L) {
                        cal.timeInMillis = deadline?.time!!
                        val year = cal.get(Calendar.YEAR)
                        val month = cal.get(Calendar.MONTH)
                        val day = cal.get(Calendar.DAY_OF_MONTH)
                        binding.tvDeadlineText.text = "${year}年${month + 1}月${day}日"
                    } else {
                        binding.tvDeadlineText.text = getString(R.string.tv_deadline_text)
                    }
                } ?: run {
                    Toast.makeText(this@ToDoEditActivity, R.string.msg_task_not_found, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    private inner class ToolbarMenuItemClickListener : Toolbar.OnMenuItemClickListener {
        override fun onMenuItemClick(item: MenuItem?): Boolean {
            return when (item?.itemId) {
                R.id.menuSave -> {
                    val inputName = binding.etInputName.text?.toString() ?: ""
                    if (inputName.isEmpty()) {
                        binding.tilName.error = getString(R.string.msg_validation_name)
                        false
                    } else {
                        binding.tilName.error = null
                        val inputNote = binding.etInputNote.text?.toString() ?: ""
                        lifecycleScope.launch {
                            val result = taskRepository.saveMemo(mode, idNo, inputName, deadline, false, inputNote)
                            if (result) {
                                Toast.makeText(this@ToDoEditActivity, R.string.dlg_toast_save, Toast.LENGTH_SHORT).show()
                                finish()
                            } else {
                                Toast.makeText(this@ToDoEditActivity, R.string.msg_save_error, Toast.LENGTH_SHORT).show()
                            }
                        }
                        true
                    }
                }
                R.id.menuDelete -> {
                    DeleteDialogFragment.newInstance(idNo).show(supportFragmentManager, "delete")
                    true
                }
                else -> false
            }
        }
    }

    private fun showDatePickerDialog() {
        val cal = Calendar.getInstance()
        if (deadline?.time != 0L) cal.timeInMillis = deadline!!.time
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        DatePickerDialog(this, { _, y, m, d ->
            binding.tvDeadlineText.text = "${y}年${m + 1}月${d}日"
            cal.set(y, m, d, 0, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
            deadline!!.time = cal.timeInMillis
        }, year, month, day).show()
    }

    companion object {
        const val MODE_INSERT = 1
        const val MODE_EDIT = 2
    }
}