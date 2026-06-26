package com.example.random

object NumberGenerator {

    const val MIN_COUNT = 1
    const val MAX_COUNT = 10000

    // Генерируем уникальные числа используя HashSet — O(1) проверка уникальности
    fun generate(count: Int, min: Int, max: Int): List<Int> {
        val rangeSize = max - min + 1
        val result = HashSet<Int>(count * 2)
        while (result.size < count) {
            result.add((min..max).random())
        }
        return result.toList()
    }

    // Проверяем: можно ли вообще сгенерировать count уникальных чисел в диапазоне
    fun isGenerationPossible(count: Int, min: Int, max: Int): Boolean {
        val rangeSize = max - min + 1
        return rangeSize >= count
    }

    fun validateInputs(countText: String, minText: String, maxText: String): ValidationResult {
        val count = countText.toIntOrNull()
        val min = minText.toIntOrNull()
        val max = maxText.toIntOrNull()

        if (count == null) return ValidationResult.Error("Введите количество чисел")
        if (min == null) return ValidationResult.Error("Введите минимальное значение")
        if (max == null) return ValidationResult.Error("Введите максимальное значение")

        if (count < MIN_COUNT || count > MAX_COUNT) {
            return ValidationResult.Error("Количество должно быть от $MIN_COUNT до $MAX_COUNT")
        }
        if (min > max) {
            return ValidationResult.Error("Минимум не может быть больше максимума")
        }
        if (!isGenerationPossible(count, min, max)) {
            val rangeSize = max - min + 1
            return ValidationResult.Error(
                "Диапазон содержит только $rangeSize чисел, а нужно $count уникальных"
            )
        }

        return ValidationResult.Ok(count, min, max)
    }
}

sealed class ValidationResult {
    data class Ok(val count: Int, val min: Int, val max: Int) : ValidationResult()
    data class Error(val message: String) : ValidationResult()
}
