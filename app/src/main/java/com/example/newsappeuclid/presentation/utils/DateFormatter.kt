package com.example.newsappeuclid.presentation.utils

import java.text.DateFormat
import java.text.SimpleDateFormat

private val formatter= SimpleDateFormat.getDateInstance(DateFormat.SHORT)

fun Long.toFormatDate(): String{
    return formatter.format(this)
}