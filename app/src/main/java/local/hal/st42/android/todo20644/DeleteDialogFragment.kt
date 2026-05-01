package local.hal.st42.android.todo20644

import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import local.hal.st42.android.todo20644.data.local.AppDatabase
import local.hal.st42.android.todo20644.data.repository.TaskRepository

class DeleteDialogFragment : DialogFragment() {
    private var idNo: Long = 0
    private lateinit var taskRepository: TaskRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        idNo = arguments?.getLong(ARG_ID_NO) ?: 0
        val db = AppDatabase.getDatabase(requireContext())
        taskRepository = TaskRepository(db)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(activity)
        builder.setTitle(R.string.dlg_delete_title)
        builder.setMessage(R.string.dlg_delete_msg)
        builder.setPositiveButton(R.string.dlg_bt_ok, DialogButtonClickListener())
        builder.setNegativeButton(R.string.dlg_bt_cancel, null)
        return builder.create()
    }

    private inner class DialogButtonClickListener : DialogInterface.OnClickListener {
        override fun onClick(dialog: DialogInterface?, which: Int) {
            if (which == DialogInterface.BUTTON_POSITIVE) {
                lifecycleScope.launch {
                    val deleteResult = taskRepository.deleteTask(idNo)
                    activity?.runOnUiThread {
                        if (deleteResult) {
                            Toast.makeText(activity, R.string.dlg_toast_delete, Toast.LENGTH_SHORT).show()
                            when (activity) {
                                is ToDoEditActivity -> activity?.finish()
                                is MainActivity -> (activity as MainActivity)
                            }
                        } else {
                            Toast.makeText(activity, R.string.msg_delete_error, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else if (which == DialogInterface.BUTTON_NEGATIVE) {
                Toast.makeText(activity, R.string.dlg_toast_cancel, Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val ARG_ID_NO = "idNo"

        fun newInstance(id: Long): DeleteDialogFragment {
            val fragment = DeleteDialogFragment()
            val bundle = Bundle().apply {
                putLong(ARG_ID_NO, id)
            }
            fragment.arguments = bundle
            return fragment
        }
    }
}