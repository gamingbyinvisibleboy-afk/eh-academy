package com.ethicalhacking.feature.debuglab

import com.ethicalhacking.feature.lesson.CommandSpec
import com.ethicalhacking.feature.lesson.PracticeLesson

const val DEBUG_COURSE_ID = "debug_lab"

// ── Module 1: Navigation ──────────────────────────────────────────────────

private val mod1Lessons = listOf(
    PracticeLesson(
        id = "nav_pwd",
        title = "Print Working Directory",
        explanation = "The pwd command prints the full path of your current directory. It tells you exactly where you are in the filesystem. This is always the first thing to run when you open a terminal session.",
        syntax = "pwd",
        examples = listOf("pwd  # prints something like /home/user or /data/data/com.termux/files/home"),
        task = "Run the pwd command to print your current working directory.",
        commands = listOf(
            CommandSpec(id = "run_pwd", command = "pwd", description = "Print current directory path"),
        ),
    ),
    PracticeLesson(
        id = "nav_ls",
        title = "List Files and Directories",
        explanation = "The ls command lists files and directories in the current folder. The -la flag shows all files (including hidden ones starting with .) and their permissions, size, and modification time.",
        syntax = "ls\nls -la",
        examples = listOf("ls", "ls -la", "ls /tmp"),
        task = "Run ls to list files in the current directory.",
        commands = listOf(
            CommandSpec(id = "run_ls", command = "ls", description = "List files"),
        ),
    ),
    PracticeLesson(
        id = "nav_cd",
        title = "Change Directory",
        explanation = "The cd command changes your current directory. cd /tmp takes you to the /tmp folder. cd ~ or just cd takes you back to your home directory. cd .. moves up one level.",
        syntax = "cd /path/to/dir\ncd ~\ncd ..",
        examples = listOf("cd /tmp", "cd ~", "cd .."),
        task = "Navigate to the /tmp directory, then run pwd to confirm you are there.",
        commands = listOf(
            CommandSpec(id = "cd_tmp", command = "cd /tmp", description = "Change to /tmp"),
            CommandSpec(id = "verify_pwd", command = "pwd", description = "Confirm current location", expectedOutputContains = listOf("/tmp")),
        ),
        hint = "Run cd /tmp first, then run pwd.",
    ),
)

// ── Module 2: Files & Directories ────────────────────────────────────────

private val mod2Lessons = listOf(
    PracticeLesson(
        id = "files_mkdir",
        title = "Create a Directory",
        explanation = "The mkdir command creates a new directory. You can create nested directories all at once using the -p flag: mkdir -p parent/child/grandchild.",
        syntax = "mkdir directory_name\nmkdir -p parent/child",
        examples = listOf("mkdir debug_test", "mkdir -p projects/linux/lab1"),
        task = "Create a directory named debug_test inside /tmp, then verify it exists with ls.",
        commands = listOf(
            CommandSpec(id = "mk_dir", command = "mkdir /tmp/debug_test", description = "Create /tmp/debug_test"),
            CommandSpec(id = "ls_check", command = "ls /tmp", description = "Verify directory exists", expectedOutputContains = listOf("debug_test")),
        ),
        hint = "mkdir /tmp/debug_test then ls /tmp",
    ),
    PracticeLesson(
        id = "files_touch",
        title = "Create a File with touch",
        explanation = "The touch command creates an empty file if it doesn't exist, or updates its timestamp if it does. It's commonly used to quickly create placeholder files.",
        syntax = "touch filename",
        examples = listOf("touch notes.txt", "touch /tmp/debug_test/test.txt"),
        task = "Create a file named test.txt inside /tmp/debug_test.",
        commands = listOf(
            CommandSpec(id = "touch_file", command = "touch /tmp/debug_test/test.txt", description = "Create test.txt"),
            CommandSpec(id = "ls_verify", command = "ls /tmp/debug_test", description = "Verify file was created", expectedOutputContains = listOf("test.txt")),
        ),
        hint = "touch /tmp/debug_test/test.txt then ls /tmp/debug_test",
    ),
    PracticeLesson(
        id = "files_cat",
        title = "Display File Contents",
        explanation = "The cat command prints the contents of a file to the terminal. To write text into a file, use echo with the > redirect operator.",
        syntax = "cat filename\necho \"text\" > filename",
        examples = listOf("cat /etc/hostname", "echo \"hello\" > /tmp/test.txt", "cat /tmp/test.txt"),
        task = "Write the text 'hello debug' into /tmp/debug_test/test.txt, then display it with cat.",
        commands = listOf(
            CommandSpec(id = "echo_write", command = "echo", description = "Write text to file"),
            CommandSpec(id = "cat_read", command = "cat /tmp/debug_test/test.txt", description = "Display file contents"),
        ),
        hint = "echo \"hello debug\" > /tmp/debug_test/test.txt  then  cat /tmp/debug_test/test.txt",
    ),
)

// ── Module 3: Session Persistence ────────────────────────────────────────

private val mod3Lessons = listOf(
    PracticeLesson(
        id = "session_mkdir",
        title = "Create Persistence Test Folder",
        explanation = "A real SSH session maintains state across commands. If you create a folder now and it still exists in the next lesson, your session is truly persistent. This tests whether the app's SSH session stays alive between commands.",
        syntax = "mkdir /tmp/session_check",
        examples = listOf("mkdir /tmp/session_check", "ls /tmp"),
        task = "Create /tmp/session_check. This folder will be verified in the next lesson.",
        commands = listOf(
            CommandSpec(id = "mk_session", command = "mkdir /tmp/session_check", description = "Create session_check folder"),
        ),
    ),
    PracticeLesson(
        id = "session_verify",
        title = "Verify Session Persisted",
        explanation = "If your SSH connection truly persists, the /tmp/session_check directory from the previous lesson should still exist. Run ls /tmp to verify. If it's gone, the session was reset — that's a bug.",
        syntax = "ls /tmp",
        examples = listOf("ls /tmp | grep session_check"),
        task = "Run ls /tmp and confirm the session_check directory is still there.",
        commands = listOf(
            CommandSpec(id = "check_session", command = "ls /tmp", description = "Verify session_check exists", expectedOutputContains = listOf("session_check")),
        ),
        hint = "If session_check is missing, the SSH session was not persistent between lessons.",
    ),
    PracticeLesson(
        id = "session_env",
        title = "Check Shell Environment",
        explanation = "The env command prints all environment variables for your current shell session. Inspecting env lets you verify which shell you're connected to, what HOME is set to, and whether SSH variables are present.",
        syntax = "env\necho \$HOME\necho \$SHELL",
        examples = listOf("env", "echo \$HOME", "echo \$SHELL"),
        task = "Run env to see your environment variables, then run echo \$HOME to check your home directory.",
        commands = listOf(
            CommandSpec(id = "run_env", command = "env", description = "List environment variables"),
            CommandSpec(id = "echo_home", command = "echo", description = "Print HOME variable"),
        ),
        hint = "Run env first, then echo \$HOME",
    ),
)

// ── Module 4: Permissions ────────────────────────────────────────────────

private val mod4Lessons = listOf(
    PracticeLesson(
        id = "perm_whoami",
        title = "Check Current User",
        explanation = "The whoami command prints the username of the current user. id gives more detail: user ID (uid), group ID (gid), and all groups you belong to. Both are essential for understanding privilege level.",
        syntax = "whoami\nid",
        examples = listOf("whoami", "id"),
        task = "Run whoami to identify the current user.",
        commands = listOf(
            CommandSpec(id = "run_whoami", command = "whoami", description = "Print current username"),
        ),
    ),
    PracticeLesson(
        id = "perm_chmod",
        title = "Change File Permissions",
        explanation = "chmod changes file permissions. The numeric mode uses three digits: owner, group, others. 755 = owner can read/write/execute; group and others can read/execute. 644 = owner can read/write; others read only.",
        syntax = "chmod 755 filename\nchmod 644 filename\nls -la filename",
        examples = listOf("chmod 755 /tmp/debug_test/test.txt", "ls -la /tmp/debug_test/test.txt"),
        task = "Change the permissions of /tmp/debug_test/test.txt to 644, then verify with ls -la.",
        commands = listOf(
            CommandSpec(id = "chmod_file", command = "chmod 644 /tmp/debug_test/test.txt", description = "Set 644 permissions"),
            CommandSpec(id = "ls_perms", command = "ls -la /tmp/debug_test", description = "Verify permissions"),
        ),
        hint = "chmod 644 /tmp/debug_test/test.txt  then  ls -la /tmp/debug_test",
    ),
)

// ── Module 5: Text Processing ─────────────────────────────────────────────

private val mod5Lessons = listOf(
    PracticeLesson(
        id = "text_grep",
        title = "Search with grep",
        explanation = "grep searches for a pattern in text or file contents. grep 'pattern' filename prints all lines matching the pattern. -i makes the search case-insensitive. grep is essential for filtering command output.",
        syntax = "grep 'pattern' filename\ncommand | grep 'pattern'",
        examples = listOf("grep 'root' /etc/passwd", "ls /tmp | grep debug"),
        task = "Use ls and grep to filter the /tmp listing for entries containing 'debug'.",
        commands = listOf(
            CommandSpec(id = "run_ls_tmp", command = "ls /tmp", description = "List /tmp contents"),
            CommandSpec(id = "grep_filter", command = "grep", description = "Filter with grep"),
        ),
        hint = "ls /tmp | grep debug",
    ),
    PracticeLesson(
        id = "text_wc",
        title = "Count Lines and Words",
        explanation = "wc counts lines, words, and characters. wc -l counts only lines. This is useful for counting entries in files, command output, or results of searches.",
        syntax = "wc -l filename\ncommand | wc -l",
        examples = listOf("ls /tmp | wc -l", "cat /etc/passwd | wc -l"),
        task = "Count how many entries are in the output of ls /tmp using wc -l.",
        commands = listOf(
            CommandSpec(id = "wc_count", command = "wc -l", description = "Count lines"),
        ),
        hint = "ls /tmp | wc -l",
    ),
)

// ── Module 6: Network Basics ─────────────────────────────────────────────

private val mod6Lessons = listOf(
    PracticeLesson(
        id = "net_hostname",
        title = "Check Hostname and IP",
        explanation = "hostname prints the device's hostname. hostname -I shows all IP addresses. On Termux you'll typically see a 192.168.x.x LAN address assigned by your router.",
        syntax = "hostname\nhostname -I",
        examples = listOf("hostname", "hostname -I"),
        task = "Run hostname to see the device name, then hostname -I to see the IP address.",
        commands = listOf(
            CommandSpec(id = "run_hostname", command = "hostname", description = "Print hostname"),
            CommandSpec(id = "run_ip", command = "hostname -I", description = "Print IP address"),
        ),
    ),
    PracticeLesson(
        id = "net_ping",
        title = "Test Network Connectivity",
        explanation = "ping sends ICMP echo requests to test whether a host is reachable. ping -c 3 sends exactly 3 packets then stops. The -c flag is critical — without it, ping runs forever.",
        syntax = "ping -c 3 hostname_or_ip",
        examples = listOf("ping -c 3 8.8.8.8", "ping -c 2 127.0.0.1"),
        task = "Ping the loopback address 127.0.0.1 with 3 packets to verify the network stack is working.",
        commands = listOf(
            CommandSpec(id = "ping_lo", command = "ping -c 3 127.0.0.1", description = "Ping loopback address"),
        ),
        hint = "The -c 3 flag limits to exactly 3 ping packets so it doesn't run forever.",
    ),
)

// ── Module 7: Processes ──────────────────────────────────────────────────

private val mod7Lessons = listOf(
    PracticeLesson(
        id = "proc_ps",
        title = "List Running Processes",
        explanation = "ps shows currently running processes. ps aux shows all processes from all users with CPU and memory usage. This is the foundation of process monitoring in security assessments.",
        syntax = "ps\nps aux",
        examples = listOf("ps", "ps aux", "ps aux | grep ssh"),
        task = "Run ps to list running processes, then use grep to find the sshd process.",
        commands = listOf(
            CommandSpec(id = "run_ps", command = "ps", description = "List processes"),
            CommandSpec(id = "grep_ssh", command = "grep", description = "Filter for sshd"),
        ),
        hint = "ps | grep sshd  or  ps aux | grep sshd",
    ),
    PracticeLesson(
        id = "proc_kill",
        title = "View Signal Names with kill -l",
        explanation = "kill sends signals to processes. kill -l lists all available signal names. Understanding signals is essential: SIGTERM (15) asks a process to stop, SIGKILL (9) forces termination immediately.",
        syntax = "kill -l\nkill -15 PID\nkill -9 PID",
        examples = listOf("kill -l", "kill -15 1234"),
        task = "Run kill -l to list all available signal names.",
        commands = listOf(
            CommandSpec(id = "kill_list", command = "kill -l", description = "List signal names"),
        ),
    ),
)

// ── Module 8: Redirects & Pipes ──────────────────────────────────────────

private val mod8Lessons = listOf(
    PracticeLesson(
        id = "pipe_redirect",
        title = "Redirect Output to a File",
        explanation = "The > operator redirects stdout to a file, overwriting it. >> appends to an existing file. Redirecting output is fundamental for saving scan results, logs, and payloads.",
        syntax = "command > output.txt\ncommand >> output.txt",
        examples = listOf("ls /tmp > /tmp/filelist.txt", "echo 'line2' >> /tmp/filelist.txt"),
        task = "Redirect the output of ls /tmp into /tmp/debug_output.txt, then cat that file.",
        commands = listOf(
            CommandSpec(id = "redirect_ls", command = "ls /tmp", description = "List /tmp"),
            CommandSpec(id = "cat_output", command = "cat /tmp/debug_output.txt", description = "Display saved output"),
        ),
        hint = "ls /tmp > /tmp/debug_output.txt  then  cat /tmp/debug_output.txt",
    ),
    PracticeLesson(
        id = "pipe_sort",
        title = "Sort Command Output",
        explanation = "The sort command sorts lines alphabetically or numerically. sort -r reverses the order. sort is commonly piped after ls, cat, or grep to organize data.",
        syntax = "sort filename\ncommand | sort\ncommand | sort -r",
        examples = listOf("ls /tmp | sort", "cat /tmp/debug_output.txt | sort"),
        task = "Pipe the output of ls /tmp through sort to display entries in alphabetical order.",
        commands = listOf(
            CommandSpec(id = "sort_ls", command = "sort", description = "Sort output alphabetically"),
        ),
        hint = "ls /tmp | sort",
    ),
)

// ── Module 9: SSH & Terminal Validation ──────────────────────────────────

private val mod9Lessons = listOf(
    PracticeLesson(
        id = "ssh_uname",
        title = "Check System Information",
        explanation = "uname -a prints the kernel name, hostname, kernel version, architecture, and OS. This confirms exactly which system you're connected to over SSH. In penetration testing, system fingerprinting is always one of the first steps.",
        syntax = "uname -a\nuname -r  # kernel version only",
        examples = listOf("uname -a", "uname -r"),
        task = "Run uname -a to display full system information.",
        commands = listOf(
            CommandSpec(id = "run_uname", command = "uname -a", description = "Print system information"),
        ),
    ),
    PracticeLesson(
        id = "ssh_uptime",
        title = "Check Uptime and Load",
        explanation = "uptime prints how long the system has been running, how many users are logged in, and the load averages for the last 1, 5, and 15 minutes. Low load averages mean the system is mostly idle.",
        syntax = "uptime",
        examples = listOf("uptime"),
        task = "Run uptime to see how long the remote system has been running.",
        commands = listOf(
            CommandSpec(id = "run_uptime", command = "uptime", description = "Show system uptime"),
        ),
    ),
    PracticeLesson(
        id = "ssh_disk",
        title = "Check Disk Space",
        explanation = "df -h shows disk space usage for all mounted filesystems in human-readable format. du -sh /path shows the size of a specific directory. Disk space checks are essential to avoid filling drives during scans.",
        syntax = "df -h\ndu -sh /path",
        examples = listOf("df -h", "du -sh /tmp"),
        task = "Run df -h to see disk space on all filesystems.",
        commands = listOf(
            CommandSpec(id = "run_df", command = "df -h", description = "Show filesystem disk usage"),
        ),
    ),
)

// ── Full module list ──────────────────────────────────────────────────────

val DEBUG_MODULES = listOf(
    DebugModule("nav",     "Navigation",          "🗺️",  0xFF64B5F6L, "pwd, ls, cd",            mod1Lessons),
    DebugModule("files",   "Files & Directories", "📁",  0xFF81C784L, "mkdir, touch, cat",       mod2Lessons),
    DebugModule("session", "Session Persistence", "🔗",  0xFFFFD700L, "State across commands",   mod3Lessons),
    DebugModule("perms",   "Permissions",         "🔑",  0xFFFF8A65L, "whoami, chmod",           mod4Lessons),
    DebugModule("text",    "Text Processing",     "📝",  0xFFBA68C8L, "grep, wc",                mod5Lessons),
    DebugModule("net",     "Network Basics",      "🌐",  0xFF4FC3F7L, "hostname, ping",          mod6Lessons),
    DebugModule("proc",    "Processes",           "⚙️",  0xFFFF7043L, "ps, kill signals",        mod7Lessons),
    DebugModule("pipes",   "Redirects & Pipes",   "⮕",  0xFF26C6DAL, "> | sort",                mod8Lessons),
    DebugModule("ssh",     "SSH Validation",      "🔐",  0xFF00FF88L, "uname, uptime, df",       mod9Lessons),
)

// Flat list for index-based prev/next navigation
val DEBUG_LESSONS: List<PracticeLesson> = DEBUG_MODULES.flatMap { it.lessons }
