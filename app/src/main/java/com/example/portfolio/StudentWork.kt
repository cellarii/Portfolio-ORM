package com.example.portfolio

class StudentWork(
    val title: String,
    val type: WorkType,
    val attachments: MutableList<Attachment> = mutableListOf())

class Attachment(
    val name: String,
    val type: AttachmentType,
    val uri: String
)

enum class AttachmentType {
    TXT,
    XLS,
    PDF
}