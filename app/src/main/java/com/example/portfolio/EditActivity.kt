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
import com.example.portfolio.databinding.ActivityEditBinding
import com.example.portfolio.databinding.ActivityMainBinding

class EditActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditBinding
    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        binding = ActivityEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val workIndex = intent.getIntExtra("index", -1)
        with(binding){
            val typeNames = WorkType.values().map { it.displayName }
            spType.adapter = ArrayAdapter(this@EditActivity, android.R.layout.simple_spinner_item, typeNames)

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
                val title = binding.etTitle.text
                if (title.isEmpty()){
                    Toast.makeText(this@EditActivity, "Введите название работы", Toast.LENGTH_SHORT).show()
                } else {
                    val resultIntent = Intent()
                    resultIntent.putExtra("index", workIndex)
                    resultIntent.putExtra("title", etTitle.text.toString())
                    resultIntent.putExtra("type", spType.selectedItemPosition)
                    setResult(RESULT_OK, resultIntent)
                    finish()
                }
            }

            binding.btnDelete.setOnClickListener {
                val resultIntent = Intent()
                resultIntent.putExtra("index", workIndex)
                resultIntent.putExtra("delete", true)
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        }
    }
}