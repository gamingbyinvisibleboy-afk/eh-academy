# Example Flows

Step-by-step walkthroughs of the three most common extension tasks. Each example uses the real file paths and real code patterns from this codebase.

---

## Example 1: Adding a New Read-Only Block — `TerminalOutputBlock`

**Goal:** A block that displays terminal output with a title, styled differently from the existing `Output` block — it shows line numbers and a command prompt prefix.

### Step 1: Define the block in LessonBlock.kt

Open `feature/feature-lesson/src/main/kotlin/com/ethicalhacking/feature/lesson/engine/LessonBlock.kt`.

Add the new data class alongside the other read-only blocks:

```kotlin
data class TerminalOutput(
    override val id: String,
    val command: String,          // the command that produced this output
    val output: String,           // the raw output text
    val showLineNumbers: Boolean = false,
) : LessonBlock()
```

At this point the build **fails** in `RenderBlock.kt` with: `'when' expression must be exhaustive`. This is expected and correct.

### Step 2: Create the renderer

Create `feature/feature-lesson/src/main/kotlin/com/ethicalhacking/feature/lesson/ui/blocks/read/TerminalOutputBlockRenderer.kt`:

```kotlin
package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.*
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun TerminalOutputBlockRenderer(block: LessonBlock.TerminalOutput) {
    InfoCard(bg = BgCode) {
        LabelText("TERMINAL OUTPUT")
        Text("$ ${block.command}", color = Accent,
            fontSize = 13.sp, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(4.dp))
        val lines = block.output.lines()
        lines.forEachIndexed { i, line ->
            val prefix = if (block.showLineNumbers) "${(i + 1).toString().padStart(3)}  " else ""
            Text("$prefix$line", color = Color(0xFFB0C4D8),
                fontSize = 12.sp, fontFamily = FontFamily.Monospace, lineHeight = 18.sp)
        }
    }
}
```

### Step 3: Add one line to RenderBlock.kt

Open `feature/feature-lesson/src/main/kotlin/com/ethicalhacking/feature/lesson/ui/RenderBlock.kt`.

In the `when(block)` expression under the read-only section:

```kotlin
is LessonBlock.TerminalOutput -> TerminalOutputBlockRenderer(block)
```

Build now passes.

### Step 4 (optional): Add DSL function

Open `feature/feature-lesson/src/main/kotlin/com/ethicalhacking/feature/lesson/engine/LessonDsl.kt`.

In `LessonScope`:

```kotlin
fun terminalOutput(
    id: String,
    command: String,
    output: String,
    showLineNumbers: Boolean = false,
) {
    blocks += LessonBlock.TerminalOutput(
        id              = id,
        command         = command,
        output          = output,
        showLineNumbers = showLineNumbers,
    )
}
```

### Done. Lesson authors can now write:

```kotlin
val MY_LESSON = lesson("nmap-scan", "Scanning a Subnet") {
    commandInput("ci1", "Scan the subnet", "nmap 192.168.1.0/24") { ... }
    terminalOutput("to1",
        command = "nmap 192.168.1.0/24",
        output  = "Starting Nmap...\nHost: 192.168.1.1 Status: Up\nHost: 192.168.1.5 Status: Up",
        showLineNumbers = true,
    )
}
```

**Files changed:** `LessonBlock.kt` (+1 class), `RenderBlock.kt` (+1 line). **Files created:** `TerminalOutputBlockRenderer.kt`. `LessonDsl.kt` (+1 function, optional).

---

## Example 2: Adding a New Course — `Feature Escalation`

**Goal:** A new course teaching privilege escalation, accessible from the home grid and searchable.

### Step 1: Create the module

Create `feature/feature-escalation/` with `build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.eh.android.library)
    alias(libs.plugins.eh.android.compose)
    alias(libs.plugins.eh.android.hilt)
}

android { namespace = "com.ethicalhacking.feature.escalation" }

dependencies {
    implementation(project(":core:core-navigation"))
    implementation(project(":feature:feature-lesson"))
    // other deps
}
```

### Step 2: Create the screen

```kotlin
// feature/feature-escalation/src/.../EscalationScreen.kt
@Composable
fun EscalationScreen(onBack: () -> Unit) {
    // course UI — lesson list, etc.
}
```

### Step 3: Implement CourseEntry

```kotlin
// feature/feature-escalation/src/.../EscalationEntry.kt
class EscalationEntry : CourseEntry {
    override val id       = "escalation"
    override val title    = "Privilege Escalation"
    override val subtitle = "Linux & Windows privesc techniques"
    override val icon     = "⬆️"
    override val route    = "course/escalation"
    override val color    = 0xFFFF5722L

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            EscalationScreen(onBack = { nav.popBackStack() })
        }
    }
}
```

### Step 4: Add to courseEntries

Open `app/src/main/kotlin/com/ethicalhacking/app/navigation/AppNavGraph.kt`:

```kotlin
val courseEntries: List<CourseEntry> = listOf(
    PentestEntry(),
    ReconEntry(),
    EscalationEntry(),   // ← add this
    // ...
)
```

That is the only change in the `app` module.

### What happens next:

- `EthicalHackingApplication.onCreate()` calls `CourseRegistry.register(...)` with the new entry included
- `HomeScreen` renders the escalation card in the grid (reads `CourseRegistry.all`)
- `PathScreen` includes it in the learning path (reads `CourseRegistry.all`)
- `SearchIndex` indexes it (reads `CourseRegistry.all`)
- Navigation to `course/escalation` is registered by `EscalationEntry.registerRoutes()`

**Files changed:** `AppNavGraph.kt` (+1 line), `settings.gradle.kts` (+1 module include). **Files created:** module directory, `EscalationEntry.kt`, `EscalationScreen.kt`.

---

## Example 3: Adding a New Terminal Backend — Docker

**Goal:** Students run commands in a Docker container instead of SSH, for sandboxed exercises.

### Step 1: Extend ConnectionType

```kotlin
// core/core-terminal/src/.../ConnectionType.kt
enum class ConnectionType { SSH, DOCKER }   // add DOCKER
```

### Step 2: Add a ConnectionConfig subclass

```kotlin
// core/core-terminal/src/.../ConnectionConfig.kt
sealed class ConnectionConfig {
    abstract val type: ConnectionType

    data class Ssh(
        val id: String, val host: String, val port: Int,
        val username: String, val password: String,
    ) : ConnectionConfig() {
        override val type = ConnectionType.SSH
    }

    data class Docker(
        val id: String,
        val image: String,
        val containerId: String? = null,
    ) : ConnectionConfig() {
        override val type = ConnectionType.DOCKER   // add this subclass
    }
}
```

### Step 3: Implement TerminalConnectionFactory and TerminalConnection

```kotlin
// core/core-terminal/src/.../docker/DockerConnectionFactory.kt
class DockerConnectionFactory : TerminalConnectionFactory {
    override val supportedType = ConnectionType.DOCKER

    override fun create(config: ConnectionConfig): TerminalConnection {
        config as ConnectionConfig.Docker
        return DockerConnection(config)
    }
}

// core/core-terminal/src/.../docker/DockerConnection.kt
class DockerConnection(private val config: ConnectionConfig.Docker) : TerminalConnection {
    // implement connect(), disconnect(), execute(), isConnected, etc.
    // following the same interface as SshConnection
}
```

### Step 4: Register at startup

```kotlin
// app/src/.../EthicalHackingApplication.kt
override fun onCreate() {
    // existing:
    TerminalConnectionRegistry.register(SshConnectionFactory())
    // add:
    TerminalConnectionRegistry.register(DockerConnectionFactory())
}
```

### Done

`TerminalSessionManager.getOrConnect()` now creates `DockerConnection` instances when given a `ConnectionConfig.Docker`. Lessons that set a Docker config on their connection will automatically use the container. No changes to `TerminalViewModel`, `TerminalPanel`, `LessonEngineScreen`, or any other consumer.

---

## Reading These Examples: The Pattern

Every example above follows the same structure:

```
1. Define the new thing in its appropriate layer
2. Register it (one line in one file)
3. The system integrates it everywhere automatically
```

The only judgment call is step 1 — what the thing is and how it works. Step 2 is mechanical. Step 3 is the system's job.

If you find yourself touching more than two files outside your new module when adding something new, check `Architecture.md` — the work likely belongs somewhere different, or there is an existing pattern you are working around rather than using.
