package com.ethicalhacking.core.billing.model

enum class CourseAccess { FREE, PREVIEW, LOCKED, UNLOCKED }

data class CoursePricing(
    val courseId: String,
    val skuId: String,
    val access: CourseAccess,
    val priceDisplay: String = "$4.99",
    val freeTopicsCount: Int = 1,
)
