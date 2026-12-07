package com.example.turitmo.domain.model

import java.time.DayOfWeek as JavaDayOfWeek

enum class DayOfWeek(val isoValue: Int, val shortName: String, val fullName: String) {
    MONDAY(1, "L", "Lunes"),
    TUESDAY(2, "M", "Martes"),
    WEDNESDAY(3, "X", "Miércoles"),
    THURSDAY(4, "J", "Jueves"),
    FRIDAY(5, "V", "Viernes"),
    SATURDAY(6, "S", "Sábado"),
    SUNDAY(7, "D", "Domingo");

    companion object {
        fun fromIsoValue(value: Int): DayOfWeek {
            return entries.firstOrNull { it.isoValue == value } ?: MONDAY
        }

        fun fromJavaDayOfWeek(day: JavaDayOfWeek): DayOfWeek {
            return fromIsoValue(day.value)
        }
    }
}