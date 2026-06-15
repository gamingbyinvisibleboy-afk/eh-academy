package com.ethicalhacking.feature.home

import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.navigation.CourseEntry
import com.ethicalhacking.core.ui.components.HexLessonItem
import com.ethicalhacking.core.ui.components.HexModuleItem
import com.ethicalhacking.core.ui.components.SectionCard
import com.ethicalhacking.core.ui.components.hexLessonPath
import com.ethicalhacking.core.ui.components.LessonStartDialog
import com.ethicalhacking.feature.terminal.ConnectionBottomSheet
import com.ethicalhacking.feature.terminal.GlobalConnectionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    courses: List<CourseEntry>,
    onCourseSelected: (CourseEntry) -> Unit,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBookmarksClick: () -> Unit,
    onNotesClick: () -> Unit,
    onTermuxSetupClick: () -> Unit = {},
    onOpenLesson: (courseId: String, lessonId: String) -> Unit = { _, _ -> },
    authoredLessonIds: Set<String> = emptySet(),
    modifier: Modifier = Modifier,
    vm: HomeViewModel = viewModel(),
    connVm: GlobalConnectionViewModel = hiltViewModel(),
) {
    val activeCourse by vm.activeCourse.collectAsState()
    val pathState by vm.pathState.collectAsState()
    var showSwitcher by remember { mutableStateOf(false) }
    var showConnectionSheet by remember { mutableStateOf(false) }

    val connState by connVm.connectionState.collectAsState()
    val connForm by connVm.form.collectAsState()
    val savedProfiles by connVm.savedProfiles.collectAsState()

    if (showConnectionSheet) {
        ConnectionBottomSheet(
            connectionState = connState,
            form = connForm,
            savedProfiles = savedProfiles,
            onDismiss = { showConnectionSheet = false },
            onConnect = { connVm.connect() },
            onDisconnect = { connVm.disconnect() },
            onSetName = connVm::setName,
            onSetHost = connVm::setHost,
            onSetPort = connVm::setPort,
            onSetUsername = connVm::setUsername,
            onSetPassword = connVm::setPassword,
            onLoadProfile = connVm::loadProfile,
            onFillTermux = connVm::fillTermux,
        )
    }

    if (showSwitcher) {
        CourseSwitcherSheet(
            courses = courses,
            activeCourseId = activeCourse?.id ?: "pentest",
            onSelect = { course ->
                // Switch IN PLACE: update the active course so the home path +
                // section card adopt it. We do NOT navigate away.
                showSwitcher = false
                vm.setActiveCourse(course.id)
            },
            onDismiss = { showSwitcher = false },
        )
    }

    val courseAccent = activeCourse?.let { Color(it.color) } ?: Color(0xFF00FF88)
    val ps = pathState
    var pending by remember { mutableStateOf<PendingHomeLesson?>(null) }

    // The active course's hex lesson path (topics → hex modules) — already
    // exposed by HomeViewModel.pathState, so it updates on every course switch.
    val modules = ps?.courseData?.topics.orEmpty().map { topic ->
        HexModuleItem(
            id = topic.id,
            title = topic.title,
            lessons = topic.lessons.map { l ->
                HexLessonItem(id = l.id, title = l.title, type = l.type, durationMin = l.durationMin)
            },
        )
    }
    val completedLessons = ps?.completedLessons.orEmpty()
    val currentLessonId = ps?.currentLessonId

    // HOME.SECTION_CARD names the CURRENT module — the topic that owns the next
    // unfinished lesson (e.g. "MODULE 2 · Files & Directories").
    val topics = ps?.courseData?.topics.orEmpty()
    val currentTopicIndex = topics
        .indexOfFirst { topic -> topic.lessons.any { it.id == currentLessonId } }
        .takeIf { it >= 0 } ?: 0
    val currentTopic = topics.getOrNull(currentTopicIndex)
    val cardTitle = currentTopic?.title
        ?: ps?.courseData?.title ?: activeCourse?.title ?: "Select a course"
    val cardSubtitle = if (currentTopic != null) {
        val done = currentTopic.lessons.count { it.id in completedLessons }
        "MODULE ${currentTopicIndex + 1} · $done/${currentTopic.lessons.size} lessons"
    } else {
        "Tap the switcher to choose a course"
    }

    HomeScreenContent(
        courseIcon = activeCourse?.icon ?: "🎯",
        courseAccent = courseAccent,
        connState = connState,
        cardTitle = cardTitle,
        cardSubtitle = cardSubtitle,
        modules = modules,
        completedLessons = completedLessons,
        currentLessonId = currentLessonId,
        onSwitcherClick = { showSwitcher = true },
        onConnectionClick = { showConnectionSheet = true },
        onSearchClick = onSearchClick,
        onSettingsClick = onSettingsClick,
        onCardJump = { activeCourse?.let(onCourseSelected) },
        onCardNotes = onNotesClick,
        onLessonClick = { id ->
            val topic = topics.firstOrNull { t -> t.lessons.any { it.id == id } }
            val l = topic?.lessons?.firstOrNull { it.id == id }
            if (topic != null && l != null) {
                pending = PendingHomeLesson(
                    id = id, title = l.title, module = topic.title,
                    xp = 20 + l.durationMin * 5,
                    registered = id in authoredLessonIds,
                    typeLabel = lessonTypeLabel(l.type),
                )
            }
        },
        modifier = modifier,
    )

    pending?.let { p ->
        val courseId = ps?.courseData?.id ?: activeCourse?.id ?: ""
        LessonStartDialog(
            moduleName = p.module,
            lessonTitle = p.title,
            xp = p.xp,
            accent = courseAccent,
            locked = !p.registered,
            typeLabel = p.typeLabel,
            onStart = { val id = p.id; pending = null; onOpenLesson(courseId, id) },
            onDismiss = { pending = null },
        )
    }
}

/** The lesson a tapped home-path node is about to start. */
private data class PendingHomeLesson(
    val id: String, val title: String, val module: String, val xp: Int,
    val registered: Boolean, val typeLabel: String = "",
)

/** Friendly chip label for a curriculum lesson type. */
internal fun lessonTypeLabel(type: String): String = when (type.lowercase()) {
    "theory", "concept" -> "📖 Concept"
    "lab", "practice"   -> "⌨️ Practice"
    "demo"              -> "👁 Demo"
    "quiz"             -> "❓ Quiz"
    "drill"            -> "⏱ Drill"
    "boss", "challenge" -> "🏆 Boss"
    else               -> ""
}

/** Stateless Home UI — tagged "SCREEN.HOME" for real capture. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    courseIcon: String,
    courseAccent: Color,
    connState: com.ethicalhacking.core.terminal.GlobalConnectionState,
    cardTitle: String,
    cardSubtitle: String,
    modules: List<HexModuleItem>,
    completedLessons: Set<String>,
    currentLessonId: String?,
    onSwitcherClick: () -> Unit,
    onConnectionClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onCardJump: () -> Unit,
    onCardNotes: () -> Unit,
    onLessonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            HomeTopBar(
                courseIcon = courseIcon,
                courseAccent = courseAccent,
                connState = connState,
                onSwitcherClick = onSwitcherClick,
                onConnectionClick = onConnectionClick,
                onSearchClick = onSearchClick,
                onSettingsClick = onSettingsClick,
            )
        },
        containerColor = Color(0xFF0A0E1A),
        modifier = modifier.stableId("SCREEN.HOME"),
    ) { padding ->
        // The home body IS the active course's lesson path. The ONE section card
        // is PINNED below the top bar (outside the scrolling list) so both stay
        // always visible, and it UPDATES to whichever module is currently on
        // screen as you scroll the hexagon "snake" (Duolingo-style). A course
        // switch still updates everything in place via pathState — no navigation.
        val listState = rememberLazyListState()

        // hexLessonPath emits item keys "hexmod_<id>" / "hex_<lessonId>" /
        // "hexboss_<id>"; map every key back to its module index so we can tell
        // which module the topmost visible item belongs to.
        val keyToModule = remember(modules) {
            buildMap {
                modules.forEachIndexed { mi, m ->
                    put("hexmod_${m.id}", mi)
                    put("hexboss_${m.id}", mi)
                    m.lessons.forEach { put("hex_${it.id}", mi) }
                }
            }
        }
        val visibleModuleIndex by remember(keyToModule) {
            derivedStateOf {
                listState.layoutInfo.visibleItemsInfo
                    .firstNotNullOfOrNull { keyToModule[it.key as? String] } ?: 0
            }
        }
        val activeModule = modules.getOrNull(visibleModuleIndex)
        val pinnedTitle = activeModule?.title ?: cardTitle
        val pinnedSubtitle = if (activeModule != null) {
            val done = activeModule.lessons.count { it.id in completedLessons }
            "MODULE ${visibleModuleIndex + 1} · $done/${activeModule.lessons.size} lessons"
        } else {
            cardSubtitle
        }

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            SectionCard(
                title = pinnedTitle,
                subtitle = pinnedSubtitle,
                accentColor = courseAccent,
                onJump = onCardJump,
                onOpenNotes = onCardNotes,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .stableId("HOME.SECTION_CARD"),
                jumpModifier = Modifier
                    .stableId("HOME.SECTION_CARD.JUMP")
                    .opensId("HOME.SECTION_CARD"),
                guidebookModifier = Modifier
                    .stableId("HOME.SECTION_CARD.GUIDEBOOK")
                    .opensId("SCREEN.NOTES"),
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (modules.isEmpty()) {
                    item(key = "empty_path") {
                        Text(
                            text = "Choose a course from the switcher to see its path.",
                            color = Color(0xFF8FA3C4),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                        )
                    }
                } else {
                    hexLessonPath(
                        modules = modules,
                        completedLessons = completedLessons,
                        currentLessonId = currentLessonId,
                        accent = courseAccent,
                        onLessonClick = onLessonClick,
                        // Tag each module/lesson so the portal shows them by their
                        // REAL name (e.g. "The Shell") with their own screenshot.
                        idPrefix = "SCREEN.HOME",
                    )
                }

                item(key = "path_bottom_spacer") { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

