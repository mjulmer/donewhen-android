package com.donewhen.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun userReadableDateFormatter(date: LocalDate): String {
    // TODO also support "today", "yesterday"
    val formatter = DateTimeFormatter.ofPattern("LLLL d, yyyy")
    return date.format(formatter)
}