package com.artikos.videosave.core.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Long.toFormattedDate(): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("es", "CL"))
    return formatter.format(Date(this))
}
