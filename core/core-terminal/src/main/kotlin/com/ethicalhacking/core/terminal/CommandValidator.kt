package com.ethicalhacking.core.terminal

// ── Lesson security levels ─────────────────────────────────────────────────
enum class LessonLevel { BEGINNER, INTERMEDIATE, ADVANCED, UNRESTRICTED }

// ── Validation result ──────────────────────────────────────────────────────
sealed class ValidationResult {
    object Allowed : ValidationResult()
    data class BlockedDangerous(val reason: String) : ValidationResult()
    data class BlockedLevel(val reason: String) : ValidationResult()
    data class BlockedCustom(val reason: String) : ValidationResult()
}

val ValidationResult.isAllowed: Boolean get() = this is ValidationResult.Allowed

// ── Central validator — injected everywhere that runs commands ─────────────
object CommandValidator {

    // Always blocked regardless of level
    private val ALWAYS_BLOCKED = listOf(
        "rm -rf /", "rm -fr /",
        "rm -rf ~", "rm -fr ~",
        "dd if=/dev/zero of=/dev/sd",
        "dd if=/dev/urandom of=/dev/sd",
        "mkfs.ext4 /dev/sd", "mkfs /dev/",
        ":(){ :|:& };:", ":(){:|:&};:",     // fork bomb
        "> /dev/sda", "> /dev/sdb",
        "chmod -R 000 /",
        "shred /dev/",
        "mv / /dev/null",
    )

    // Safe prefix list for BEGINNER lessons
    private val BEGINNER_SAFE_PREFIXES = setOf(
        "ls", "pwd", "cd", "cat", "echo", "man", "help",
        "mkdir", "touch", "cp", "mv", "rm",
        "find", "grep", "awk", "sed", "head", "tail", "less", "more", "wc",
        "ps", "top", "htop", "df", "du", "free", "uname", "lsb_release",
        "whoami", "id", "groups", "who", "w",
        "ping", "curl", "wget", "ip", "ifconfig", "netstat", "ss",
        "python", "python3", "pip", "pip3",
        "git",
        "chmod", "chown",
        "ssh", "scp", "sftp",
        "nano", "vim", "vi",
        "exit", "clear", "history", "reset",
        "env", "export", "which", "whereis", "type",
        "tar", "gzip", "gunzip", "zip", "unzip",
        "date", "cal", "uptime",
        "file", "stat", "lsof",
        "sort", "uniq", "tr", "cut", "paste",
        "diff", "patch",
        "curl", "wget",
        "nmap",         // allowed even for beginners — it's an ethical hacking app
        "whois", "dig", "nslookup", "host",
    )

    fun validate(
        raw: String,
        level: LessonLevel,
        customBlocklist: List<String> = emptyList(),
    ): ValidationResult {
        val cmd = raw.trim()

        // 1. Always-blocked patterns
        if (ALWAYS_BLOCKED.any { cmd.contains(it) }) {
            return ValidationResult.BlockedDangerous("Destructive command blocked for safety")
        }

        // 2. Custom blocklist (lesson-specific)
        customBlocklist.firstOrNull { cmd.contains(it) }?.let { match ->
            return ValidationResult.BlockedCustom("Command '$match' is not allowed in this lesson")
        }

        // 3. Level filter
        return when (level) {
            LessonLevel.BEGINNER -> {
                val base = cmd.split(Regex("\\s+")).firstOrNull()?.lowercase() ?: ""
                if (BEGINNER_SAFE_PREFIXES.none { base == it || base.startsWith("$it ") }) {
                    ValidationResult.BlockedLevel("'$base' is not available in beginner mode")
                } else ValidationResult.Allowed
            }
            LessonLevel.INTERMEDIATE,
            LessonLevel.ADVANCED,
            LessonLevel.UNRESTRICTED -> ValidationResult.Allowed
        }
    }
}
