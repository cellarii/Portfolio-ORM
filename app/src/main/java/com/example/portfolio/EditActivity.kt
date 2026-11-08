package com.example.portfolio

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EditActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit)

        var tvEditTitle = findViewById<TextView>(R.id.tvEditTitle)
        var etTitle = findViewById<EditText>(R.id.etTitle)
        var spType = findViewById<Spinner>(R.id.spType)
        var btnSave = findViewById<Button>(R.id.btnSave)
        var btnDelete = findViewById<Button>(R.id.btnDelete)
        var btnCancel = findViewById<Button>(R.id.btnCancel)

        val typeNames = WorkType.values().map { it.displayName }
        spType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, typeNames)

        val workIndex = intent.getIntExtra("index", -1)
        if (workIndex == -1){
            tvEditTitle.text = "Добавление работы"
            btnDelete.visibility = View.GONE
        } else {
            tvEditTitle.text = "Редактирование работы"
            etTitle.setText(intent.getStringExtra("title"))
            spType.setSelection(intent.getIntExtra("type", 0))
        }

        btnCancel.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        btnSave.setOnClickListener {
            val title = etTitle.text
            if (title.isEmpty()){
                Toast.makeText(this, "Введите название работы", Toast.LENGTH_SHORT).show()
            } else {
                val resultIntent = Intent()
                resultIntent.putExtra("index", workIndex)
                resultIntent.putExtra("title", etTitle.text.toString())
                resultIntent.putExtra("type", spType.selectedItemPosition)
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        }

        btnDelete.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("index", workIndex)
            resultIntent.putExtra("delete", true)
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }
}