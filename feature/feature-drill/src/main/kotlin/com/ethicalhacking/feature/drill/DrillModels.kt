package com.ethicalhacking.feature.drill

data class CommandDrill(
    val id: String,
    val courseId: String,
    val scenario: String,        // "You need to scan all open ports on 192.168.1.1"
    val hint: String,            // shown after 2 wrong attempts
    val answer: String,          // exact command or regex pattern
    val acceptAlternatives: List<String> = emptyList(),  // other valid commands
    val explanation: String,     // shown after completion
    val difficulty: String = "medium",   // easy / medium / hard
    val xpReward: Int = 20,
)

data class DrillSession(
    val drills: List<CommandDrill>,
    val current: Int = 0,
    val heartsLeft: Int = 5,
    val xpEarned: Int = 0,
    val completed: Boolean = false,
)

data class DrillResult(
    val drillId: String,
    val userInput: String,
    val correct: Boolean,
    val xpEarned: Int,
)

/** A worked example session used by the portal capture test + previews. */
val SAMPLE_DRILLS = listOf(
    CommandDrill(
        id = "pt_d01",
        courseId = "pentest",
        scenario = "Start a SYN stealth scan on all 65535 ports of 10.0.0.1",
        hint = "Use nmap with the -sS flag and -p- for all ports.",
        answer = "nmap -sS -p- 10.0.0.1",
        explanation = "-sS is a SYN stealth scan; -p- scans all 65535 ports.",
        difficulty = "easy",
        xpReward = 15,
    ),
    CommandDrill(
        id = "pt_d02",
        courseId = "pentest",
        scenario = "Run an aggressive service-version + OS detection scan on 192.168.1.1",
        hint = "nmap -A enables OS + version detection.",
        answer = "nmap -A 192.168.1.1",
        acceptAlternatives = listOf("nmap -sV -O 192.168.1.1"),
        explanation = "-A turns on OS detection, version detection, scripts, and traceroute.",
        difficulty = "easy",
        xpReward = 15,
    ),
)
