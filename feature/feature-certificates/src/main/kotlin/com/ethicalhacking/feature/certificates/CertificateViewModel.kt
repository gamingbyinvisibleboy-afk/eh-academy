package com.ethicalhacking.feature.certificates

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import java.text.SimpleDateFormat
import java.util.*

data class CertificateData(
    val courseTitle: String,
    val courseId: String,
    val userName: String,
    val completionDate: String,
    val totalLessons: Int,
    val totalHours: Int,
)

class CertificateViewModel(
    app: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(app) {

    val courseId: String = savedStateHandle["courseId"] ?: ""
    val courseTitle: String = savedStateHandle["courseTitle"] ?: "Unknown Course"

    val certificate = CertificateData(
        courseTitle = courseTitle,
        courseId = courseId,
        userName = "Ethical Hacker",
        completionDate = SimpleDateFormat("MMMM dd, yyyy", Locale.US).format(Date()),
        totalLessons = 35,
        totalHours = 14,
    )
}
