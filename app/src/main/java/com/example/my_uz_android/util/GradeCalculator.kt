package com.example.my_uz_android.util

import com.example.my_uz_android.data.models.GradeEntity

object GradeCalculator {
    fun calculateGPA(grades: List<GradeEntity>): Double {
        grades.find {
            !it.isPoints &&
                    it.grade != -1.0 &&
                    it.weight > 0 &&
                    (it.description?.contains("końcow", ignoreCase = true) == true ||
                            it.comment?.contains("końcow", ignoreCase = true) == true)
        }?.let { return it.grade }
    
        val validGrades = grades.filter {
            !it.isPoints && it.grade != -1.0 && it.weight > 0
        }
    
        if (validGrades.isEmpty()) return 0.0
    
        val sum = validGrades.sumOf { it.grade * it.weight }
        val weightSum = validGrades.sumOf { it.weight }
    
        return if (weightSum > 0) sum / weightSum else 0.0
    }
    
    fun calculateAverage(values: List<Double?>): Double {
        val validValues = values.filterNotNull().filter { it > 0.0 }
        return if (validValues.isEmpty()) 0.0 else validValues.average()
    }
}
