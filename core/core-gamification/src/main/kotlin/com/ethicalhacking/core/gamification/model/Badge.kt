package com.ethicalhacking.core.gamification.model

data class Badge(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val xpReward: Int,
)

object Badges {
    val ALL = listOf(
        Badge("first_lesson",     "First Step",        "Complete your first lesson",              "🎯", 10),
        Badge("first_course",     "Course Starter",    "Start any course",                        "📚", 25),
        Badge("pentest_complete", "Pentester",          "Complete the Penetration Testing course", "🎯", 200),
        Badge("recon_complete",   "Ghost Intel",        "Complete Reconnaissance & OSINT",         "🔍", 200),
        Badge("network_complete", "Network Ninja",      "Complete Network Security",               "🌐", 200),
        Badge("webapp_complete",  "Web Warden",         "Complete Web App Security",               "🕷", 200),
        Badge("wireless_complete","Air Hacker",         "Complete Wireless Security",              "📡", 200),
        Badge("redteam_complete", "Red Operator",       "Complete Red Teaming",                    "🔴", 200),
        Badge("forensics_complete","Forensicator",      "Complete Digital Forensics",              "🔬", 200),
        Badge("malware_complete", "Malware Hunter",     "Complete Malware Analysis",               "🦠", 200),
        Badge("crypto_complete",  "Cryptographer",      "Complete Cryptography",                   "🔐", 200),
        Badge("social_complete",  "Mind Reader",        "Complete Social Engineering",             "🎭", 200),
        Badge("all_courses",      "Elite Hacker",       "Complete all 10 courses",                 "🏆", 1000),
        Badge("streak_7",         "Week Warrior",       "Maintain a 7-day study streak",           "🔥", 50),
        Badge("streak_30",        "Month Master",       "Maintain a 30-day study streak",          "⚡", 200),
        Badge("quiz_ace",         "Quiz Ace",           "Score 100% on any quiz",                  "🎓", 30),
        Badge("speed_learner",    "Speed Learner",      "Complete 10 lessons in one day",          "⚡", 75),
        Badge("note_taker",       "Note Taker",         "Write your first lesson note",            "📝", 15),
        Badge("bookworm",         "Bookworm",           "Bookmark 10 lessons",                     "🔖", 20),
        Badge("xp_500",           "Rising Hacker",      "Earn 500 XP",                             "⭐", 0),
        Badge("xp_2000",          "Veteran",            "Earn 2000 XP",                            "🌟", 0),
        Badge("xp_5000",          "Legend",             "Earn 5000 XP",                            "💎", 0),
    )

    fun forId(id: String) = ALL.firstOrNull { it.id == id }
}
