package com.example.portfolio

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import kotlin.collections.addAll
import kotlin.text.clear
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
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

    private fun reloadList(){
        val selectedTypes = mutableListOf<WorkType>()

        with(binding){
            if (cbProject.isChecked) selectedTypes.add(WorkType.PROJECT)
            if (cbCoursework.isChecked) selectedTypes.add(WorkType.COURSEWORK)
            if (cbDiploma.isChecked) selectedTypes.add(WorkType.DIPLOMA)
            if (cbCertificate.isChecked) selectedTypes.add(WorkType.CERTIFICATE)
        }

        resultList.clear()

        visibleIndex.clear()
        for ((i, work) in workList.withIndex()){
            if (work.type in selectedTypes){
                visibleIndex.add(i)
            }
        }

        resultList.addAll(buildResult(workList, selectedTypes))
        adapter.notifyDataSetChanged()

        val message = when{
            selectedTypes.isEmpty() -> "Тип работ не выбран"
            resultList.isEmpty() -> "Работ данного типа пока нет"
            else -> null
        }

        if (message == null){
            binding.rvResult.visibility = View.VISIBLE
            binding.tvMessage.visibility = View.GONE
        } else {
            binding.rvResult.visibility = View.GONE
            binding.tvMessage.text = message
            binding.tvMessage.visibility = View.VISIBLE
        }
    }

    private fun init(){
        binding.rvResult.layoutManager = GridLayoutManager(this, 2)
        binding.rvResult.adapter = adapter

        val swipe = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or
            ItemTouchHelper.RIGHT) {
            override fun onMove(
                p0: RecyclerView,
                p1: RecyclerView.ViewHolder,
                p2: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return
                adapter.notifyItemChanged(position)
                val intent =Intent(this@MainActivity, EditActivity::class.java)
                editLauncher.launch(intent)
            }
        }
        ItemTouchHelper(swipe).attachToRecyclerView(binding.rvResult)
    }

    private fun buildResult(works: List<StudentWork>, selectedTypes: List<WorkType>): List<StudentWork>{
        val filtered = works.filter { it.type in selectedTypes }
        return filtered
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                        val type = WorkType.values()[data.getIntExtra("type", 0)]
                        val title = data.getStringExtra("title") ?: ""

                        if (index == -1) {
                            workList.add(StudentWork(title, type))
                        } else {
                            workList[index] = StudentWork(title, type)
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
        val realIndex = if (visibleIndex.isNotEmpty()) visibleIndex[position] else position
        val work = workList[realIndex]

        val intent = Intent(this, EditActivity::class.java)
        intent.putExtra("index", realIndex)
        intent.putExtra("title", work.title)
        intent.putExtra("type", work.type.ordinal)
        editLauncher.launch(intent)
    }

    override fun onLongClick(position: Int, view: View) {
        val realIndex = visibleIndex[position]

        val popup = PopupMenu(this,view)
        popup.menuInflater.inflate(R.menu.context_menu, popup.menu)

        popup.setOnMenuItemClickListener(object : PopupMenu.OnMenuItemClickListener{
            override fun onMenuItemClick(item: MenuItem?): Boolean {
                if (item?.itemId == R.id.menuDelete){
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