package com.example.portfolio

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.portfolio.databinding.ActivityEditBinding
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager

class EditActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditBinding
    private val attachments = mutableListOf<Attachment>()
    private val filesAdapter = FileAdapter(
        attachments,
        onOpen = { openAttachment(it) },
        onDelete = { deleteAttachment(it) }
    )

    private val addedFiles = mutableListOf<Attachment>()
    private val removedFiles = mutableListOf<Attachment>()

    private lateinit var storage: AttachmentStorage
    private var pendingUri: Uri? = null
    private var pendingName: String = ""
    private var pendingType: AttachmentType? = null

    private val filePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()){
        uri ->
        if (uri != null){
            addAttachment(uri)
    }
    }

    private val folderPicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()){
        treeUri ->
        val uri = pendingUri
        val type = pendingType
        pendingUri = null
        pendingType = null
        if (treeUri == null){
            Toast.makeText(this, "Папка не выбрана, файл не сохранен", Toast.LENGTH_SHORT).show()
            return@registerForActivityResult
        }

        storage.setSharedFolder(treeUri)
        if (uri != null && type != null){
            saveAttachment(uri, pendingName, type)
    }
    }

    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        storage = AttachmentStorage(this)
        enableEdgeToEdge()
        binding = ActivityEditBinding.inflate(layoutInflater)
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

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                cancelEditing()
            }
        })

        binding.rvFiles.layoutManager = LinearLayoutManager(this)
        binding.rvFiles.adapter = filesAdapter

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

                val names = intent.getStringArrayListExtra("attachments_names")
                val types = intent.getStringArrayListExtra("attachments_types")
                val uris = intent.getStringArrayListExtra("attachments_uris")

                if (names != null && types != null && uris != null) {
                    var i = 0

                    while (i < names.size) {
                        val attachment = Attachment(
                            name = names[i],
                            type = AttachmentType.valueOf(types[i]),
                            uri = uris[i]
                        )

                        attachments.add(attachment)

                        i++
                    }
                }
            }

            updateFilesText()

            btnCancel.setOnClickListener {
                cancelEditing()
            }

            btnUploadFile.setOnClickListener {
                filePicker.launch(
                    arrayOf(
                        "text/plain",
                        "application/vnd.ms-excel",
                        "application/pdf"
                    )
                )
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

                    resultIntent.putStringArrayListExtra(
                        "attachments_names",
                        ArrayList(attachments.map { it.name })
                    )

                    resultIntent.putStringArrayListExtra(
                        "attachments_types",
                        ArrayList(attachments.map { it.type.name })
                    )

                    resultIntent.putStringArrayListExtra(
                        "attachments_uris",
                        ArrayList(attachments.map { it.uri })
                    )

                    removedFiles.forEach { storage.delete(it) }
                    setResult(RESULT_OK, resultIntent)
                    finish()
                }
            }

            btnDelete.setOnClickListener {
                attachments.forEach { storage.delete(it) }
                removedFiles.forEach { storage.delete(it) }
                val resultIntent = Intent()
                resultIntent.putExtra("index", workIndex)
                resultIntent.putExtra("delete", true)
                setResult(RESULT_OK, resultIntent)
                finish()
            }

        }
    }

    private fun getFileName(uri: Uri): String {
        val cursor = contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)

        if (cursor == null) {
            return "Неизвестный файл"
        }
        cursor.use{
            if (!it.moveToFirst()){
                return "Неизвестный файл"
            }
            return it.getString(0) ?: "Неизвестный файл"
        }
    }

    // принимает выбранный пользователем файл, определяет его тип т решает, куда его сохранить
    private fun addAttachment(uri: Uri) {
        val fileName = getFileName(uri)
        // достаем расширениеи переводим в нижний регистр
        val extension = fileName.substringAfterLast('.', "").lowercase()

        val type = when (extension) {
            "txt" -> AttachmentType.TXT
            "xls" -> AttachmentType.XLS
            "pdf" -> AttachmentType.PDF
            else -> null // получит jpg, png и тп
        }

        if (type == null) {
            Toast.makeText(this, "Неподдерживаемый файл", Toast.LENGTH_SHORT).show()
            return
        }

        // определяем, нужна ли папка дл сохранения
        val needsFolder = type != AttachmentType.PDF
        // если нужна папка и она еще не выбрана (для txt и xls)
        if (needsFolder && !storage.hasSharedFolder()) {
            pendingUri = uri
            pendingName = fileName
            pendingType = type
            Toast.makeText(this, "Выберите папку для хранения файлов", Toast.LENGTH_LONG).show()
            folderPicker.launch(null)
            return
        }

        saveAttachment(uri, fileName, type)
    }

    private fun saveAttachment(uri: Uri, name: String, type: AttachmentType) {
        try {
            val attachment = storage.save(uri, name, type)
            attachments.add(attachment)
            addedFiles.add(attachment)
            updateFilesText()
        } catch (e: Exception) {
            Toast.makeText(this, "Не удалось сохранить файл: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openAttachment(attachment: Attachment) {
        val uri = try {
            storage.uriForOpening(attachment)
        } catch (e: Exception) {
            Toast.makeText(this, "Файл недоступен: ${e.message}", Toast.LENGTH_SHORT).show()
            return
        }
        val mime = storage.mimeType(attachment)

        // хотим передать файл внешнему приложению для редактирования
        // ACTION_EDIT - найти любое приложение, которое умеет редактировать данные такого типа
        // при этом ACTION_EDIT не гарантирует, что изменения будут записаны
        // это зависит от конкретного внешнего приложения
        val editIntent = Intent(Intent.ACTION_EDIT)

        // устанавливает, какой файл надо открыть, и какого типа этот файл
        editIntent.setDataAndType(uri, mime)
        // предоставляем вешнему приложению разрешения на работу с файлом
        editIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

        try {
            startActivity(editIntent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Нет приложения для открытия этого файла", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateFilesText() {
        filesAdapter.notifyDataSetChanged()
        binding.tvFiles.visibility = if (attachments.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun deleteAttachment(position: Int) {
        // удаляем файл из вложений (списка), но не физически из хранилища
        val attachment = attachments.removeAt(position)

        // удаляем файл из списка файлов, добавленных в данной сессии
        if (addedFiles.remove(attachment)) {
            // если файл добавили в текущей сесии, то удаляем физически
            storage.delete(attachment)
        } else {
            // если файлы не с текущей сессии, то удалятся при "сохранить"
            removedFiles.add(attachment)
        }

        filesAdapter.notifyItemRemoved(position)
        binding.tvFiles.visibility = if (attachments.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun cancelEditing() {
        addedFiles.forEach { storage.delete(it) }
        setResult(RESULT_CANCELED)
        finish()
    }
}