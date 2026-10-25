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

class MainActivity : AppCompatActivity() {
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
            StudentWork("Олимпиада по программированию", WorkType.CERTIFICATE),
        )

        val resultList = mutableListOf<String>()
        val adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_list_item_1, resultList)
        lvResult.adapter = adapter

        button.setOnClickListener {
            val selectedTypes = mutableListOf<WorkType>()

            if (cbProject.isChecked) selectedTypes.add(WorkType.PROJECT)
            if (cbCoursework.isChecked) selectedTypes.add(WorkType.COURSEWORK)
            if (cbDiploma.isChecked) selectedTypes.add(WorkType.DIPLOMA)
            if (cbCertificate.isChecked) selectedTypes.add(WorkType.CERTIFICATE)

            resultList.clear()
            resultList.addAll(buildResult(workList, selectedTypes))
            adapter.notifyDataSetChanged()

        }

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