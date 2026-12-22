package com.example.my_uz_android

import com.example.my_uz_android.data.models.GradeEntity
import com.example.my_uz_android.util.GradeCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class GradeCalculatorTest {

    @Test
    fun `calculateGPA returns 0 for empty list`() {
        assertEquals(
            0.0,
            GradeCalculator.calculateGPA(emptyList()),
            0.001
        )
    }

    @Test
    fun `calculateGPA calculates weighted average`() {
        val grades = listOf(
            createMockGrade(grade = 5.0, weight = 1),
            createMockGrade(grade = 4.0, weight = 2),
            createMockGrade(grade = 3.0, weight = 3)
        )

        val result = GradeCalculator.calculateGPA(grades)

        assertEquals(3.666666, result, 0.001)
    }

    @Test
    fun `final grade replaces calculated average for given grade group`() {
        val grades = listOf(
            createMockGrade(grade = 5.0, weight = 1),
            createMockGrade(grade = 3.0, weight = 2),
            createMockGrade(
                grade = 4.0,
                weight = 1,
                description = "Ocena końcowa"
            )
        )

        val result = GradeCalculator.calculateGPA(grades)

        assertEquals(4.0, result, 0.001)
    }

    @Test
    fun `points activities and non positive weights are ignored`() {
        val grades = listOf(
            createMockGrade(grade = 4.0, weight = 1),
            createMockGrade(grade = 5.0, weight = 1),
            createMockGrade(grade = 20.0, weight = 0, isPoints = true),
            createMockGrade(grade = -1.0, weight = 0),
            createMockGrade(grade = 2.0, weight = 0),
            createMockGrade(grade = 2.0, weight = -1)
        )

        val result = GradeCalculator.calculateGPA(grades)

        assertEquals(4.5, result, 0.001)
    }

    @Test
    fun `points record cannot act as final grade`() {
        val grades = listOf(
            createMockGrade(grade = 4.0, weight = 1),
            createMockGrade(
                grade = 20.0,
                weight = 0,
                isPoints = true,
                description = "Wynik końcowy"
            )
        )

        val result = GradeCalculator.calculateGPA(grades)

        assertEquals(4.0, result, 0.001)
    }

    @Test
    fun `calculateAverage ignores null and non positive values`() {
        val result = GradeCalculator.calculateAverage(
            listOf(4.0, null, 0.0, -1.0, 5.0)
        )

        assertEquals(4.5, result, 0.001)
    }

    @Test
    fun `higher level averages use results of lower levels`() {
        val lecture = GradeCalculator.calculateGPA(
            listOf(
                createMockGrade(grade = 5.0, weight = 1),
                createMockGrade(
                    grade = 4.0,
                    weight = 1,
                    description = "Ocena końcowa"
                )
            )
        )

        val laboratory = GradeCalculator.calculateGPA(
            listOf(
                createMockGrade(grade = 4.0, weight = 1),
                createMockGrade(grade = 5.0, weight = 1)
            )
        )

        val firstSubject = GradeCalculator.calculateAverage(
            listOf(lecture, laboratory)
        )

        val secondSubject = GradeCalculator.calculateGPA(
            listOf(
                createMockGrade(grade = 3.0, weight = 1),
                createMockGrade(grade = 4.0, weight = 1)
            )
        )

        val semesterAverage = GradeCalculator.calculateAverage(
            listOf(firstSubject, secondSubject)
        )

        assertEquals(4.0, lecture, 0.001)
        assertEquals(4.5, laboratory, 0.001)
        assertEquals(4.25, firstSubject, 0.001)
        assertEquals(3.5, secondSubject, 0.001)
        assertEquals(3.875, semesterAverage, 0.001)
    }

    private fun createMockGrade(
        grade: Double,
        weight: Int,
        isPoints: Boolean = false,
        description: String = "Test Grade"
    ): GradeEntity {
        return GradeEntity(
            id = 0,
            subjectName = "Test Subject",
            classType = "Wykład",
            grade = grade,
            weight = weight,
            description = description,
            comment = null,
            date = System.currentTimeMillis(),
            semester = 1,
            isPoints = isPoints
        )
    }
}
