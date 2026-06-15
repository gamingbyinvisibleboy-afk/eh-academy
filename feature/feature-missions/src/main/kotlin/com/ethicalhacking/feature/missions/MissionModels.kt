package com.ethicalhacking.feature.missions

data class MissionStep(
    val id: String,
    val type: String,         // "story" | "quiz" | "drill" | "choice"
    val text: String,         // narrative text or question
    val options: List<String> = emptyList(),
    val correctOption: Int = -1,
    val hint: String = "",
    val xpReward: Int = 0,
)

data class Mission(
    val id: String,
    val title: String,
    val description: String,
    val difficulty: String,   // "beginner" | "intermediate" | "advanced"
    val courseId: String,
    val icon: String,
    val xpReward: Int,
    val steps: List<MissionStep>,
    val unlockXp: Int = 0,    // XP required to unlock
)

data class MissionsState(
    val missions: List<Mission> = emptyList(),
    val completedIds: Set<String> = emptySet(),
    val activeMission: Mission? = null,
    val currentStep: Int = 0,
    /** true once the final step is passed — drives the XP-reveal screen. */
    val completed: Boolean = false,
    /** running XP earned across the active mission's steps. */
    val xpEarned: Int = 0,
)

/** A worked example mission used by the portal capture test + previews. */
val SAMPLE_MISSION = Mission(
    id = "mission_recon_01",
    title = "The Forgotten Subdomain",
    description = "A client forgot to decommission a staging server. Find it before an attacker does.",
    difficulty = "beginner",
    courseId = "recon",
    icon = "🛰️",
    xpReward = 120,
    steps = listOf(
        MissionStep(
            id = "s1", type = "story",
            text = "Your client, Aurora Tech, hires you to map their public attack surface. " +
                "They swear everything lives on aurora.example. You're not so sure.",
            xpReward = 10,
        ),
        MissionStep(
            id = "s2", type = "choice",
            text = "Where do you begin your reconnaissance?",
            options = listOf(
                "Brute-force the login page",
                "Enumerate subdomains passively (crt.sh, DNS)",
                "Launch an aggressive nmap scan on the main site",
            ),
            correctOption = 1,
            hint = "Stay quiet and legal — passive first.",
            xpReward = 30,
        ),
        MissionStep(
            id = "s3", type = "quiz",
            text = "You find staging-old.aurora.example resolving to an internal IP. " +
                "What does this most likely indicate?",
            options = listOf(
                "A honeypot set up to catch you",
                "A forgotten, possibly unpatched staging server",
                "A typo in the DNS records",
            ),
            correctOption = 1,
            xpReward = 40,
        ),
    ),
)
