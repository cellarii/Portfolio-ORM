package com.example.portfolio

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.ActivityResultLauncher
import androidx.recyclerview.widget.GridLayoutManager
import com.example.portfolio.databinding.ActivityMainBinding
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import android.widget.PopupMenu

class MainActivity : AppCompatActivity(), WorkAdapter.Listener {
    private lateinit var editLauncher: ActivityResultLauncher<Intent>
    private lateinit var binding: ActivityMainBinding
    private val resultList = mutableListOf<StudentWork>()
    private val visibleIndex = mutableListOf<Int>()
    private val adapter = WorkAdapter(resultList, this)
    private val workList = mutableListOf(
        StudentWork("КР по Базам данных, 3 семестр", WorkType.COURSEWORK),
        StudentWork("КР по ООП, 4 семестр", WorkType.COURSEWORK),
        StudentWork("Разработка мобильного приложения", WorkType.PROJECT),
        StudentWork("Курс по Python", WorkType.CERTIFICATE),
        StudentWork("Олимпиада по программированиююююююююююююююююююююююююююю", WorkType.CERTIFICATE)
    )
    private lateinit var storage: AttachmentStorage

    private fun reloadList() = with(binding){
        val selectedTypes = mutableListOf<WorkType>()

        if (cbProject.isChecked) selectedTypes.add(WorkType.PROJECT)
        if (cbCoursework.isChecked) selectedTypes.add(WorkType.COURSEWORK)
        if (cbDiploma.isChecked) selectedTypes.add(WorkType.DIPLOMA)
        if (cbCertificate.isChecked) selectedTypes.add(WorkType.CERTIFICATE)

        resultList.clear()

        visibleIndex.clear()
        for ((i, work) in workList.withIndex()){
            if (work.type in selectedTypes){
                visibleIndex.add(i)
            }
        }

        resultList.addAll(buildResult(workList, selectedTypes))
        adapter.notifyDataSetChanged()

        val message: String?
        if (selectedTypes.isEmpty()){
            message = "Тип работ не выбран"
        } else if (resultList.isEmpty()){
            message = "Работ данного типа пока нет"
        } else {
            message = null
        }

        if (message == null){
            rvResult.visibility = View.VISIBLE
            tvMessage.visibility = View.GONE
        } else {
            rvResult.visibility = View.GONE
            tvMessage.text = message
            tvMessage.visibility = View.VISIBLE
        }
    }

    private fun buildResult(works: List<StudentWork>, selectedTypes: List<WorkType>): List<StudentWork>{
        return works.filter { it.type in selectedTypes }
    }

    private fun init() = with(binding){
        rvResult.layoutManager = GridLayoutManager(this@MainActivity, 2)
        rvResult.adapter = adapter

        val swipe = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                p0: RecyclerView,
                p1: RecyclerView.ViewHolder,
                p2: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                adapter.notifyItemChanged(position)
                val intent =Intent(this@MainActivity, EditActivity::class.java)
                editLauncher.launch(intent)
            }
        }
        ItemTouchHelper(swipe).attachToRecyclerView(binding.rvResult)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        storage = AttachmentStorage(this)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val left = binding.root.paddingLeft
        val right = binding.root.paddingRight
        val top = binding.root.paddingTop
        val bottom = binding.root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left + left, systemBars.top + top, systemBars.right + right, systemBars.bottom + bottom)
            insets
        }

        init()
        reloadList()

        editLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){result ->
            if (result.resultCode == RESULT_OK){
                val data = result.data
                if (data != null){
                    val index = data.getIntExtra("index", -1)
                    val isDelete = data.getBooleanExtra("delete", false)

                    if (isDelete) {
                        workList.removeAt(index)
                    } else {
                        // что-то новое по файлам
                        val type = WorkType.values()[data.getIntExtra("type", 0)]
                        val title = data.getStringExtra("title") ?: ""

                        val names = data.getStringArrayListExtra("attachments_names")
                        val types = data.getStringArrayListExtra("attachments_types")
                        val uris = data.getStringArrayListExtra("attachments_uris")

                        val attachments = mutableListOf<Attachment>()

                        if (names != null && types != null && uris != null) {
                            for (i in names.indices) {
                                attachments.add(
                                    Attachment(
                                        name = names[i],
                                        type = AttachmentType.valueOf(types[i]),
                                        uri = uris[i]
                                    )
                                )
                            }
                        }

                        val work = StudentWork(title, type, attachments)

                        if (index == -1) {
                            workList.add(work)
                        } else {
                            workList[index] = work
                        }
                    }

                    reloadList()
                }
            }
        }

        binding.btnShow.setOnClickListener {
            reloadList()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.menuAdd){
            val intent = Intent(this, EditActivity::class.java)
            editLauncher.launch(intent)
            return true
        }

        if (item.itemId == R.id.menuProfile){
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onClick(position: Int) {
        val realIndex = visibleIndex[position]
        val work = workList[realIndex]

        val intent = Intent(this, EditActivity::class.java)
        intent.putExtra("index", realIndex)
        intent.putExtra("title", work.title)
        intent.putExtra("type", work.type.ordinal)

        intent.putStringArrayListExtra("attachments_names", ArrayList(work.attachments.map { it.name }))
        intent.putStringArrayListExtra("attachments_types", ArrayList(work.attachments.map { it.type.name }))
        intent.putStringArrayListExtra("attachments_uris", ArrayList(work.attachments.map { it.uri }))

        editLauncher.launch(intent)
    }

    override fun onLongClick(position: Int, view: View) {
        val realIndex = visibleIndex[position]

        val popup = PopupMenu(this,view)
        popup.menuInflater.inflate(R.menu.context_menu, popup.menu)

        popup.setOnMenuItemClickListener(object : PopupMenu.OnMenuItemClickListener{
            override fun onMenuItemClick(item: MenuItem): Boolean {
                if (item.itemId == R.id.menuDelete){
                    for (attachment in workList[realIndex].attachments){
                        storage.delete(attachment)
                    }
                    workList.removeAt(realIndex)
                    reloadList()
                    return true
                }
                return false
            }
        })
        popup.show()
    }
}