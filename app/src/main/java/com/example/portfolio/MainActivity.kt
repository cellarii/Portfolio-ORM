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
import androidx.activity.result.ActivityResultLauncher

class MainActivity : AppCompatActivity() {
    lateinit var editLauncher: ActivityResultLauncher<Intent>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.main)
        val left = root.paddingLeft
        val right = root.paddingRight
        val top = root.paddingTop
        val bottom = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left + left, systemBars.top + top, systemBars.right + right, systemBars.bottom + bottom)
            insets
        }

        var button = findViewById<Button>(R.id.btnShow)
        var lvResult = findViewById<ListView>(R.id.lvResult)
        var cbProject = findViewById<CheckBox>(R.id.cbStudentProject)
        var cbCoursework = findViewById<CheckBox>(R.id.cbCoursework)
        var cbDiploma = findViewById<CheckBox>(R.id.cbDiploma)
        var cbCertificate = findViewById<CheckBox>(R.id.cbCertificate)

        val workList = mutableListOf(
            StudentWork("КР по Базам данных, 3 семестр", WorkType.COURSEWORK),
            StudentWork("КР по ООП, 4 семестр", WorkType.COURSEWORK),
            StudentWork("Разработка мобильного приложения", WorkType.PROJECT),
            StudentWork("Курс по Python", WorkType.CERTIFICATE),
            StudentWork("Олимпиада по программированию", WorkType.CERTIFICATE)
        )

        val resultList = mutableListOf<String>()

        val adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_list_item_1, resultList)
        lvResult.adapter = adapter

        val visibleIndex = mutableListOf<Int>()

        fun reloadList(){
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
        }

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

        button.setOnClickListener {
            reloadList()
        }

        lvResult.setOnItemClickListener{parent, view, position, id ->
            if (visibleIndex.isNotEmpty()){
                val index = visibleIndex[position]
                val work = workList[index]

                val intent = Intent(this, EditActivity::class.java)
                intent.putExtra("index", index)
                intent.putExtra("title", work.title)
                intent.putExtra("type", work.type.ordinal)
                editLauncher.launch(intent)
            }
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
}

fun buildResult(works: List<StudentWork>, selectedTypes: List<WorkType>): List<String>{
    if (selectedTypes.isEmpty()) return listOf("Тип работ не выбран")

    val filtered = works.filter { it.type in selectedTypes }

    if (filtered.isEmpty()) return listOf("Работ данного типа пока нет")

    return filtered.map { "${it.title} (${it.type.displayName})" }
}

data class StudentWork(val title: String, val type: WorkType)

enum class WorkType(val displayName:String){
    PROJECT("Студенческий проект"),
    COURSEWORK("Курсовая"),
    DIPLOMA("Диплом"),
    CERTIFICATE("Сертификат")
}