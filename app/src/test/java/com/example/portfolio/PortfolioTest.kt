package com.example.portfolio

import org.junit.Assert.assertEquals
import org.junit.Test

class PortfolioTest {

    val works = listOf(
        StudentWork("КР по Базам данных, 3 семестр", WorkType.COURSEWORK),
        StudentWork("КР по ООП, 4 семестр", WorkType.COURSEWORK),
        StudentWork("Разработка мобильного приложения", WorkType.PROJECT),
        StudentWork("Курс по Python", WorkType.CERTIFICATE),
        StudentWork("Олимпиада по программированию", WorkType.CERTIFICATE),
    )

    @Test
    fun typeNotSelected() {
        val result = buildResult(works, emptyList())
        assertEquals(listOf("Тип работ не выбран"), result)
    }

    @Test
    fun typeNotSelectedAndEmptyWorkList() {
        val result = buildResult(emptyList(), emptyList())
        assertEquals(listOf("Тип работ не выбран"), result)
    }

    @Test
    fun typeWithoutWorks() {
        val result = buildResult(works, listOf(WorkType.DIPLOMA))
        assertEquals(listOf("Работ данного типа пока нет"), result)
    }

    @Test
    fun emptyWorkListWithSelectedType() {
        val result = buildResult(emptyList(), listOf(WorkType.PROJECT))
        assertEquals(listOf("Работ данного типа пока нет"), result)
    }

    @Test
    fun singleTypeProject() {
        val result = buildResult(works, listOf(WorkType.PROJECT))
        assertEquals(listOf("Разработка мобильного приложения (Студенческий проект)"), result)
    }

    @Test
    fun singleTypeCoursework() {
        val result = buildResult(works, listOf(WorkType.COURSEWORK))
        assertEquals(
            listOf("КР по Базам данных, 3 семестр (Курсовая)", "КР по ООП, 4 семестр (Курсовая)"),
            result
        )
    }

    @Test
    fun singleTypeCertificate() {
        val result = buildResult(works, listOf(WorkType.CERTIFICATE))
        assertEquals(
            listOf("Курс по Python (Сертификат)", "Олимпиада по программированию (Сертификат)"),
            result
        )
    }

    @Test
    fun multipleTypes() {
        val result = buildResult(works, listOf(WorkType.PROJECT, WorkType.CERTIFICATE))
        assertEquals(3, result.size)
        assertEquals("Разработка мобильного приложения (Студенческий проект)", result[0])
        assertEquals("Курс по Python (Сертификат)", result[1])
        assertEquals("Олимпиада по программированию (Сертификат)", result[2])
    }

    @Test
    fun allTypesSelected() {
        val result = buildResult(works, WorkType.values().toList())
        assertEquals(works.size, result.size)
    }

    @Test
    fun selectedTypeWithoutWorksAndTypeWithWorks() {
        val result = buildResult(works, listOf(WorkType.DIPLOMA, WorkType.PROJECT))
        assertEquals(listOf("Разработка мобильного приложения (Студенческий проект)"), result
        )
    }
}