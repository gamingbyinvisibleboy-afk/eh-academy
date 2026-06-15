package com.ethicalhacking.core.capture

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import com.ethicalhacking.core.ui.semantics.OpensIdKey
import com.ethicalhacking.core.ui.semantics.StableIdKey
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import kotlin.math.roundToInt

/**
 * Shared portal layout-capture. Walks the ENTIRE Compose semantics tree of a
 * rendered composable and emits, for every element, its REAL measured bounds —
 * not just the hand-tagged ones. This is what lets the portal drill down all
 * the way to the leaves, like the real APK view tree.
 *
 * For each node:
 *   <dir>/layout/<ID>.json   — bounds in portal schema (+ rootId/rel for highlight)
 *   <dir>/previews/<ID>.png  — real Compose pixels (TAGGED nodes only)
 *
 * IDs: a node tagged with [StableIdKey] (Modifier.stableId) keeps that exact ID.
 * An untagged node gets a derived ID `<parentId>.<KIND>_<n>` (KIND from its role
 * or text), so the whole subtree is drillable. Derived IDs are volatile and are
 * NOT added to the locked ID contract.
 *
 * Untagged nodes have no own screenshot; the portal shows them highlighted
 * inside their nearest tagged ancestor's screenshot (rootId + rel bounds).
 *
 * Lives in :core:core-capture so every module's capture test reuses one copy.
 */
object LayoutCapture {

    private const val MAX_DEPTH = 8
    // High enough to emit a whole deep course path (the longest course ~39
    // lessons ≈ 490 nodes) so every lesson hexagon becomes a real drillable node,
    // not just the first ~20. Per-capture cap; most screens stay well under it.
    private const val MAX_NODES = 800

    private class Node(
        val id: String,
        val name: String,
        val tagged: Boolean,
        val x: Int, val y: Int, val w: Int, val h: Int,
        val parentId: String?,
        // nearest tagged ancestor (has a PNG) + this node's bounds relative to it
        val rootId: String?,
        val relX: Int, val relY: Int, val rootW: Int, val rootH: Int,
        // interaction graph: stable ID this node opens on tap (Modifier.opensId)
        val opens: String?,
    )

    private val baseDir: String =
        System.getProperty("portal.capture.dir") ?: "build/portal-capture"

    fun capture(rule: ComposeContentTestRule) {
        val root = rule.onRoot(useUnmergedTree = true).fetchSemanticsNode()
        val nodes = mutableListOf<Node>()
        val counters = HashMap<String, Int>()
        walk(root, depth = 0, parentId = null,
            taggedAncestor = null, taggedX = 0, taggedY = 0, taggedW = 0, taggedH = 0,
            counters = counters, out = nodes)

        val pngDir = File(baseDir, "previews").apply { mkdirs() }
        val jsonDir = File(baseDir, "layout").apply { mkdirs() }

        // screenshot only the tagged nodes (they have a unique matchable ID)
        for (n in nodes) if (n.tagged) {
            rule.onNode(hasStableId(n.id), useUnmergedTree = true)
                .captureRoboImage(File(pngDir, "${n.id}.png").absolutePath)
        }

        val byParent = nodes.groupBy { it.parentId }
        for (n in nodes) {
            val kids = byParent[n.id].orEmpty()
            val siblings = byParent[n.parentId].orEmpty().sortedBy { it.y }
            File(jsonDir, "${n.id}.json").writeText(toJson(n, kids, siblings))
        }
    }

    private fun walk(
        node: SemanticsNode, depth: Int, parentId: String?,
        taggedAncestor: String?, taggedX: Int, taggedY: Int, taggedW: Int, taggedH: Int,
        counters: HashMap<String, Int>, out: MutableList<Node>,
    ) {
        if (depth > MAX_DEPTH || out.size >= MAX_NODES) return
        val b = node.boundsInRoot
        val w = b.width.roundToInt()
        val h = b.height.roundToInt()
        if (w <= 0 || h <= 0) {
            // skip this node but keep descending (a 0-size wrapper may hold real children)
            for (c in node.children)
                walk(c, depth + 1, parentId, taggedAncestor, taggedX, taggedY, taggedW, taggedH, counters, out)
            return
        }

        val stable = node.config.getOrNull(StableIdKey)
        val x = b.left.roundToInt()
        val y = b.top.roundToInt()

        val id: String
        val tagged: Boolean
        if (stable != null) {
            id = stable; tagged = true
        } else if (parentId == null) {
            // untagged root container — descend without emitting
            for (c in node.children)
                walk(c, depth + 1, null, taggedAncestor, taggedX, taggedY, taggedW, taggedH, counters, out)
            return
        } else {
            val kind = kindOf(node)
            val key = "$parentId|$kind"
            val n = (counters[key] ?: 0) + 1
            counters[key] = n
            id = "$parentId.${kind}_${"%02d".format(n)}"
            tagged = false
        }

        // nearest tagged ancestor (the one that owns a screenshot)
        val rootId: String?; val rootX: Int; val rootY: Int; val rootW: Int; val rootH: Int
        if (tagged) { rootId = id; rootX = x; rootY = y; rootW = w; rootH = h }
        else { rootId = taggedAncestor; rootX = taggedX; rootY = taggedY; rootW = taggedW; rootH = taggedH }

        out.add(Node(id, nameOf(node, id), tagged, x, y, w, h, parentId,
            rootId, x - rootX, y - rootY, rootW, rootH,
            opens = node.config.getOrNull(OpensIdKey)))

        for (c in node.children)
            walk(c, depth + 1, id, rootId, rootX, rootY, rootW, rootH, counters, out)
    }

    private fun kindOf(node: SemanticsNode): String {
        node.config.getOrNull(SemanticsProperties.Role)?.let {
            return when (it) {
                Role.Button -> "BUTTON"; Role.Checkbox -> "CHECKBOX"; Role.Switch -> "SWITCH"
                Role.RadioButton -> "RADIO"; Role.Tab -> "TAB"; Role.Image -> "IMAGE"
                Role.DropdownList -> "DROPDOWN"; else -> "CONTROL"
            }
        }
        if (node.config.getOrNull(SemanticsProperties.Text)?.isNotEmpty() == true) return "TEXT"
        if (node.config.getOrNull(SemanticsProperties.ContentDescription)?.isNotEmpty() == true) return "ICON"
        return "NODE"
    }

    private fun nameOf(node: SemanticsNode, id: String): String {
        ownLabel(node)?.let { return it }
        // Container with no own text: name it after its first real text label
        // (skips "1", "★", "+60 XP" — needs a letter and length >= 3), so the
        // portal shows "Group · LINUX BASICS" instead of the bare "NODE_01".
        firstLabel(node, depth = 0)?.let { return "Group · $it" }
        return when {
            id.substringAfterLast('.').startsWith("ICON") -> "Icon"
            id.substringAfterLast('.').startsWith("TEXT") -> "Text"
            else -> "Group"
        }
    }

    /** This node's own text / content-description label, if any. */
    private fun ownLabel(node: SemanticsNode): String? {
        node.config.getOrNull(SemanticsProperties.Text)
            ?.joinToString(" ") { it.text }?.takeIf { it.isNotBlank() }
            ?.let { return it.trim().take(60) }
        node.config.getOrNull(SemanticsProperties.ContentDescription)
            ?.joinToString(" ")?.takeIf { it.isNotBlank() }
            ?.let { return it.trim().take(60) }
        return null
    }

    /** First descendant text that looks like a real label (has a letter, len >= 3). */
    private fun firstLabel(node: SemanticsNode, depth: Int): String? {
        if (depth > MAX_DEPTH) return null
        for (c in node.children) {
            ownLabel(c)?.takeIf { it.length >= 3 && it.any(Char::isLetter) }?.let { return it }
            firstLabel(c, depth + 1)?.let { return it }
        }
        return null
    }

    private fun hasStableId(id: String) =
        SemanticsMatcher("stableId == $id") { it.config.getOrNull(StableIdKey) == id }

    private fun esc(s: String) =
        s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\t", " ")

    private fun toJson(n: Node, kids: List<Node>, siblings: List<Node>): String {
        val pad = if (kids.isEmpty()) intArrayOf(0, 0, 0, 0) else intArrayOf(
            (kids.minOf { it.y } - n.y).coerceAtLeast(0),
            (n.y + n.h - kids.maxOf { it.y + it.h }).coerceAtLeast(0),
            (kids.minOf { it.x } - n.x).coerceAtLeast(0),
            (n.x + n.w - kids.maxOf { it.x + it.w }).coerceAtLeast(0),
        )
        val idx = siblings.indexOfFirst { it.id == n.id }
        val mTop = if (idx > 0) (n.y - siblings[idx - 1].let { it.y + it.h }).coerceAtLeast(0) else 0
        val mBot = if (idx in 0 until siblings.size - 1) (siblings[idx + 1].y - (n.y + n.h)).coerceAtLeast(0) else 0

        val children = kids.joinToString(",") {
            """{"id":"${esc(it.id)}","x":${it.x},"y":${it.y},"width":${it.w},"height":${it.h}}"""
        }
        val rootPart = if (n.rootId != null)
            """"rootId":"${esc(n.rootId)}","rootWidth":${n.rootW},"rootHeight":${n.rootH},""" +
                """"rel":{"x":${n.relX},"y":${n.relY},"width":${n.w},"height":${n.h}},""" else ""
        return """{"id":"${esc(n.id)}","name":"${esc(n.name)}","source":"compose",""" +
            """"tagged":${n.tagged},""" +
            (if (n.opens != null) """"opens":"${esc(n.opens)}",""" else "") +
            """"width":${n.w},"height":${n.h},""" +
            """"padding":{"top":${pad[0]},"bottom":${pad[1]},"left":${pad[2]},"right":${pad[3]}},""" +
            """"margin":{"top":$mTop,"bottom":$mBot},""" +
            """"position":{"x":${n.x},"y":${n.y}},""" +
            (if (n.parentId != null) """"parentId":"${esc(n.parentId)}",""" else "") +
            rootPart +
            """"children":[$children]}"""
    }
}
