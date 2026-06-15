package com.ethicalhacking.core.common.repository

import android.content.Context
import com.ethicalhacking.core.common.models.CourseData
import com.google.gson.Gson

object CourseLoader {
    private val gson = Gson()

    fun load(context: Context, assetFileName: String): CourseData {
        val json = context.assets.open(assetFileName).bufferedReader().use { it.readText() }
        return gson.fromJson(json, CourseData::class.java)
    }
}
