package com.ethicalhacking.feature.onboarding

data class OnboardingPage(
    val emoji: String,
    val title: String,
    val body: String,
)

val ONBOARDING_PAGES = listOf(
    OnboardingPage("🎯", "Welcome to EH Academy", "Learn ethical hacking step-by-step,\njust like Duolingo — but for cybersecurity."),
    OnboardingPage("🔥", "Build a Daily Streak", "Study every day to grow your streak.\nMissing a day resets it — stay consistent!"),
    OnboardingPage("⚡", "Earn XP & Rank Up", "Complete lessons, drills, and missions\nto earn Exploit Points and climb the ranks."),
    OnboardingPage("🏆", "Compete in Leagues", "Join weekly leagues — Bronze to Diamond.\nOutscore others to move up each week."),
    OnboardingPage("💎", "Take on Missions", "Real-world hacking scenarios.\nApply what you learn in narrative missions."),
)

data class PlacementQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val topic: String,    // "networking" | "web" | "crypto" etc.
)

val PLACEMENT_QUESTIONS = listOf(
    PlacementQuestion(
        "What does the acronym \"IP\" stand for in networking?",
        listOf("Internet Protocol", "Internal Process", "Instant Ping", "Indexed Packet"),
        0, "networking",
    ),
    PlacementQuestion(
        "Which port does HTTPS use by default?",
        listOf("21", "80", "443", "8080"),
        2, "networking",
    ),
    PlacementQuestion(
        "What is the difference between TCP and UDP?",
        listOf(
            "TCP is connection-oriented, UDP is connectionless",
            "TCP is faster than UDP",
            "UDP guarantees delivery, TCP does not",
            "There is no difference",
        ),
        0, "networking",
    ),
    PlacementQuestion(
        "Which tool is most commonly used for port scanning?",
        listOf("Wireshark", "nmap", "curl", "ssh"),
        1, "pentest",
    ),
    PlacementQuestion(
        "What does a SQL injection attack target?",
        listOf("The network firewall", "The database behind an app", "The DNS server", "The Wi-Fi password"),
        1, "web",
    ),
    PlacementQuestion(
        "In Linux, which command lists files including hidden ones?",
        listOf("ls -la", "dir /all", "show -h", "list --hidden"),
        0, "linux",
    ),
    PlacementQuestion(
        "What is a reverse shell?",
        listOf(
            "A shell that types backwards",
            "A target machine connecting back to the attacker",
            "An encrypted terminal",
            "A backup of /bin/sh",
        ),
        1, "pentest",
    ),
    PlacementQuestion(
        "Which hash algorithm is considered broken for passwords?",
        listOf("bcrypt", "Argon2", "MD5", "scrypt"),
        2, "crypto",
    ),
    PlacementQuestion(
        "What does ARP spoofing let an attacker do on a LAN?",
        listOf(
            "Crack WPA2 handshakes",
            "Intercept traffic between two hosts (MITM)",
            "Bypass a web application firewall",
            "Escalate privileges to root",
        ),
        1, "networking",
    ),
    PlacementQuestion(
        "Which technique hides a payload from signature-based antivirus?",
        listOf("Port knocking", "Obfuscation/encoding of the payload", "Using HTTPS", "Renaming the file to .txt"),
        1, "redteam",
    ),
)

/** Live state of the placement quiz (hoisted to [OnboardingViewModel]). */
data class PlacementState(
    val questions: List<PlacementQuestion> = PLACEMENT_QUESTIONS,
    val current: Int = 0,
    val selected: Int = -1,
    val score: Int = 0,
    val finished: Boolean = false,
)

data class CourseSuggestion(
    val courseId: String,
    val title: String,
    val icon: String,
    val blurb: String,
)

/** Score → suggested starting course: 0–3 pentest, 4–6 network, 7–10 advanced. */
fun suggestCourse(score: Int): CourseSuggestion = when {
    score <= 3 -> CourseSuggestion(
        "pentest", "Penetration Testing", "🛡️",
        "Start with the full pentest methodology from the ground up.",
    )
    score <= 6 -> CourseSuggestion(
        "network", "Network Security", "🌐",
        "You know the basics — go deeper into protocols, scanning, and MITM.",
    )
    else -> CourseSuggestion(
        "redteam", "Red Teaming", "🎯",
        "Strong fundamentals — jump into advanced adversary simulation.",
    )
}

enum class DailyGoalOption(val label: String, val lessons: Int, val subtitle: String) {
    CASUAL("Casual", 1, "1 lesson/day · 5 min"),
    REGULAR("Regular", 3, "3 lessons/day · 15 min"),
    INTENSE("Intense", 5, "5 lessons/day · 25 min"),
}
