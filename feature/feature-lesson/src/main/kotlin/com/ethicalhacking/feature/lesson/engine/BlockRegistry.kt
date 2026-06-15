package com.ethicalhacking.feature.lesson.engine

/**
 * Runtime index of every [LessonBlock] registered across all lessons.
 *
 * Populated automatically by [LessonRegistry.register] — callers never
 * need to register blocks directly. Query it in developer tools to inspect
 * the full block universe without iterating lessons manually.
 *
 * Stable ID format:
 *   LESSON.{LESSON_ID}.BLOCK.{BLOCK_ID}
 *
 * Example:
 *   LESSON.ENG_PWD.BLOCK.TX03_CMD
 */
object BlockRegistry {

    private val _blocks = mutableMapOf<String, BlockEntry>()
    val all: List<BlockEntry> get() = _blocks.values.toList()

    internal fun registerFromLesson(lesson: Lesson) {
        val courseId = lesson.metadata.courseId
        val lessonKey = lesson.id.uppercase().replace("-", "_").replace(".", "_")
        lesson.blocks.forEachIndexed { orderIndex, block ->
            val blockKey = block.id.uppercase().replace("-", "_").replace(".", "_")
            val platformId = "LESSON.${lessonKey}.BLOCK.${blockKey}"
            _blocks[platformId] = BlockEntry(
                platformId  = platformId,
                blockId     = block.id,
                blockType   = block::class.simpleName ?: "Unknown",
                lessonId    = lesson.id,
                courseId    = courseId,
                isInteractive = block.isInteractive(),
                orderIndex  = orderIndex,
            )
        }
    }

    fun findByLesson(lessonId: String): List<BlockEntry> =
        _blocks.values.filter { it.lessonId == lessonId }.sortedBy { it.orderIndex }

    fun findByCourse(courseId: String): List<BlockEntry> =
        _blocks.values.filter { it.courseId == courseId }

    fun findById(platformId: String): BlockEntry? = _blocks[platformId]

    fun interactiveCount(): Int = _blocks.values.count { it.isInteractive }

    fun totalCount(): Int = _blocks.size

    fun clear() = _blocks.clear()
}

/**
 * Describes one [LessonBlock] instance in the registry.
 *
 * Does NOT hold the original block object to avoid memory concerns at
 * scale — all searchable data is extracted into plain fields.
 */
data class BlockEntry(
    val platformId: String,
    val blockId: String,
    val blockType: String,
    val lessonId: String,
    val courseId: String,
    val isInteractive: Boolean,
    val orderIndex: Int,
)
