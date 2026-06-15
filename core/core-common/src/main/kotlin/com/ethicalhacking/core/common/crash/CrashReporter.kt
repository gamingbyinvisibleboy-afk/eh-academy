package com.ethicalhacking.core.common.crash

import com.google.firebase.crashlytics.FirebaseCrashlytics

object CrashReporter {

    private val crashlytics by lazy { FirebaseCrashlytics.getInstance() }

    fun setUserId(userId: String) = crashlytics.setUserId(userId)

    fun setCustomKey(key: String, value: String) = crashlytics.setCustomKey(key, value)

    fun log(message: String) = crashlytics.log(message)

    fun recordException(throwable: Throwable) = crashlytics.recordException(throwable)

    fun setUserLevel(level: Int) = setCustomKey("user_level", level.toString())

    fun setCurrentCourse(courseId: String) = setCustomKey("current_course", courseId)
}
