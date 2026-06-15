#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  generate_ui_map.sh
#
#  Parses every *Screen.kt, *Entry.kt, and AppNavGraph.kt in the project
#  and generates preview/ui_map.html.
#
#  What auto-updates every run:
#    - Every button label (read from Text("...") in Kotlin source)
#    - Every icon name (read from Icons.Default.X)
#    - Every colour swatch (read from Color(0xFF...) calls)
#    - Element counts per screen
#    - Navigation connections (read from navController.navigate(...) calls)
#    - Course list, accent colours (read from *Entry.kt + *_course.json)
#    - Shared components list (read from core-ui/components/)
#    - "Last generated" timestamp
#
#  Usage:
#    ./scripts/generate_ui_map.sh
#    Then open:  preview/ui_map.html  in Chrome/Firefox
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
OUT="$ROOT/preview/ui_map.html"
DATE="$(date '+%Y-%m-%d %H:%M')"
mkdir -p "$ROOT/preview"

require_tool() { command -v "$1" &>/dev/null || { echo "ERROR: $1 required"; exit 1; }; }
require_tool python3

python3 - "$ROOT" "$OUT" "$DATE" << 'PYEOF'
import re, os, sys, json
from pathlib import Path

ROOT = Path(sys.argv[1])
OUT  = Path(sys.argv[2])
DATE = sys.argv[3]

# ─── helpers ──────────────────────────────────────────────────────────────────

def readf(p):
    try: return Path(p).read_text('utf-8')
    except: return ''

def to_hex(raw_digits):
    """8 or 6 hex digits (no 0x) → #RRGGBB"""
    h = raw_digits.upper().lstrip('0X').rstrip('L')
    return '#' + h[-6:]

def luminance(h):
    h = h.lstrip('#')
    if len(h) < 6: return 0.5
    r,g,b = int(h[0:2],16), int(h[2:4],16), int(h[4:6],16)
    return (0.299*r + 0.587*g + 0.114*b) / 255

def fg(hex_col):
    return '#000000' if luminance(hex_col) > 0.55 else '#FFFFFF'

def icon_words(name):
    return re.sub(r'([A-Z])', r' \1', name).strip()

def esc(s):
    return str(s).replace('&','&amp;').replace('<','&lt;').replace('>','&gt;').replace('"','&quot;')

# ─── accent map (from Entry.kt files + known platform screens) ─────────────

ACCENT_MAP = {
    'home':         '#00FF88',
    'pentest':      '#00FF88',
    'recon':        '#00B4D8',
    'network':      '#4D79FF',
    'webapp':       '#FF9F43',
    'wireless':     '#BD93F9',
    'redteam':      '#FF4D4D',
    'forensics':    '#1DE9B6',
    'malware':      '#FF79C6',
    'crypto':       '#FFD700',
    'social':       '#CCD6F6',
    'quiz':         '#00FF88',
    'search':       '#00B4D8',
    'profile':      '#00FF88',
    'leaderboard':  '#FFD700',
    'bookmarks':    '#FFD700',
    'notes':        '#00FF88',
    'allnotes':     '#00FF88',
    'settings':     '#00FF88',
    'certificates': '#FFD700',
    'webview':      '#0A0E1A',
}

# Read real accent colours from Entry.kt files
for entry_file in sorted(ROOT.glob('feature/*/src/main/kotlin/**/*Entry.kt')):
    content = readf(entry_file)
    m_id    = re.search(r'override val id\s*=\s*"([^"]+)"', content)
    m_color = re.search(r'override val color\s*=\s*0x([0-9A-Fa-f]{8,10})L', content)
    if m_id and m_color:
        ACCENT_MAP[m_id.group(1)] = to_hex(m_id.group(1) + m_color.group(1))
        # Fix: colour is just the hex digits
        ACCENT_MAP[m_id.group(1)] = '#' + m_color.group(1)[-6:].upper()

# ─── element parser ────────────────────────────────────────────────────────

TYPE_META = {
    'IconButton': {'badge': 'ICON',    'bg': '#1C2537', 'fg': '#00B4D8'},
    'Button':     {'badge': 'BTN',     'bg': '#003319', 'fg': '#00FF88'},
    'TextButton': {'badge': 'TXT BTN', 'bg': '#1a1040', 'fg': '#BD93F9'},
    'Switch':     {'badge': 'TOGGLE',  'bg': '#1C1000', 'fg': '#FF9F43'},
    'TextField':  {'badge': 'INPUT',   'bg': '#001622', 'fg': '#00B4D8'},
    'Dialog':     {'badge': 'DIALOG',  'bg': '#2D0000', 'fg': '#FF4444'},
    'ActionRow':  {'badge': 'ROW →',   'bg': '#111827', 'fg': '#CCD6F6'},
    'Card':       {'badge': 'CARD',    'bg': '#1C2537', 'fg': '#8892B0'},
}

def parse_file(filepath):
    content = readf(filepath)
    lines   = content.split('\n')
    elements   = []
    colors_set = set()
    nav_calls  = []

    for m in re.finditer(r'Color\s*\(0x([0-9A-Fa-f]{6,8})L?\)', content):
        colors_set.add('#' + m.group(1)[-6:].upper())
    for m in re.finditer(r'navController\.navigate\s*\(([^)]+)\)', content):
        nav_calls.append(m.group(1).strip())

    i = 0
    while i < len(lines):
        ln = lines[i]
        s  = ln.strip()

        # ── IconButton ─────────────────────────────────────────────────────
        if 'IconButton(' in s:
            el = {'type': 'IconButton', 'icon': None, 'tint': None,
                  'action': '—', 'label': 'Icon button', 'line': i+1}
            for j in range(i, min(i+6, len(lines))):
                m = re.search(r'Icons\.[A-Za-z]+\.([A-Za-z]+)', lines[j])
                if m:
                    el['icon']  = m.group(1)
                    el['label'] = icon_words(m.group(1)) + ' icon'
                    break
            m = re.search(r'onClick\s*=\s*(\w+)', s)
            if m: el['action'] = m.group(1)
            for j in range(i, min(i+5, len(lines))):
                m = re.search(r'tint\s*=\s*Color\(0x([0-9A-Fa-f]{6,8})L?\)', lines[j])
                if m: el['tint'] = '#' + m.group(1)[-6:].upper(); break
            elements.append(el)

        # ── Button (not Icon/Text prefix) ──────────────────────────────────
        elif re.search(r'(?<!\w)Button\s*\(', s) and 'onClick' in s:
            el = {'type': 'Button', 'label': '—', 'action': '—',
                  'bg': None, 'line': i+1}
            m = re.search(r'onClick\s*=\s*\{([^{}]+)\}', s)
            if m: el['action'] = m.group(1).strip()[:60]
            for j in range(i, min(i+10, len(lines))):
                m = re.search(r'Text\s*\(\s*(?:if\s*\([^)]+\)\s*"[^"]*"\s*else\s*)?"([^"]+)"', lines[j])
                if m: el['label'] = m.group(1); break
            for j in range(i, min(i+6, len(lines))):
                m = re.search(r'containerColor\s*=\s*Color\(0x([0-9A-Fa-f]{6,8})L?\)', lines[j])
                if m: el['bg'] = '#' + m.group(1)[-6:].upper(); break
            elements.append(el)

        # ── TextButton ─────────────────────────────────────────────────────
        elif 'TextButton(' in s:
            el = {'type': 'TextButton', 'label': '—', 'action': '—', 'line': i+1}
            m = re.search(r'onClick\s*=\s*\{([^{}]+)\}', s)
            if m: el['action'] = m.group(1).strip()[:60]
            for j in range(i, min(i+5, len(lines))):
                m = re.search(r'Text\s*\(\s*"([^"]+)"', lines[j])
                if m: el['label'] = m.group(1); break
            elements.append(el)

        # ── Switch ─────────────────────────────────────────────────────────
        elif re.search(r'(?<!\w)Switch\s*\(', s):
            el = {'type': 'Switch', 'label': '—', 'action': '—', 'line': i+1}
            for j in range(max(0, i-20), i):
                m = re.search(r'Text\s*\(\s*"([^"]+)"', lines[j])
                if m: el['label'] = m.group(1)
            m = re.search(r'onCheckedChange\s*=\s*(\S+)', s)
            if m: el['action'] = m.group(1).rstrip(')')
            elements.append(el)

        # ── OutlinedTextField ──────────────────────────────────────────────
        elif 'OutlinedTextField(' in s:
            el = {'type': 'TextField', 'label': 'Text input', 'action': 'User types', 'line': i+1}
            for j in range(i, min(i+15, len(lines))):
                m = re.search(r'[Pp]laceholder.*?Text\s*\(\s*"([^"]+)"', lines[j])
                if m: el['label'] = '"' + m.group(1) + '"'; break
            elements.append(el)

        # ── ToggleRow (Settings helper composable call) ────────────────────
        elif 'ToggleRow(' in s:
            m_lbl  = re.search(r'ToggleRow\s*\(\s*"([^"]+)"', s)
            m_icon = re.search(r'Icons\.[A-Za-z]+\.([A-Za-z]+)', s)
            m_vm   = re.search(r'vm::(\w+)\s*\)', s)
            if m_lbl:
                elements.append({'type': 'Switch',
                                  'label': m_lbl.group(1),
                                  'icon': m_icon.group(1) if m_icon else None,
                                  'action': 'vm::' + m_vm.group(1) if m_vm else 'DataStore',
                                  'line': i+1})

        # ── ActionRow (Settings helper composable call) ────────────────────
        elif 'ActionRow(' in s:
            m_lbl  = re.search(r'ActionRow\s*\(\s*"([^"]+)"', s)
            m_icon = re.search(r'Icons\.[A-Za-z]+\.([A-Za-z]+)', s)
            m_act  = re.search(r'\)\s*\{([^}]+)\}', s)
            if m_lbl:
                elements.append({'type': 'ActionRow',
                                  'label': m_lbl.group(1),
                                  'icon': m_icon.group(1) if m_icon else None,
                                  'action': m_act.group(1).strip()[:60] if m_act else '—',
                                  'line': i+1})

        # ── AlertDialog ────────────────────────────────────────────────────
        elif 'AlertDialog(' in s:
            dlg_title = '—'
            for j in range(i, min(i+8, len(lines))):
                m = re.search(r'title\s*=.*?Text\s*\(\s*"([^"]+)"', lines[j])
                if m: dlg_title = m.group(1); break
            elements.append({'type': 'Dialog', 'label': dlg_title,
                              'action': 'Modal — contains own buttons', 'line': i+1})

        # ── QuickAction (Home quick-action chip) ───────────────────────────
        elif re.search(r'QuickAction\s*\(', s) and 'fun ' not in s:
            m_emoji = re.search(r'QuickAction\s*\(\s*"([^"]+)"', s)
            m_label = re.search(r'QuickAction\s*\(\s*"[^"]+"\s*,\s*"([^"]+)"', s)
            m_act   = re.search(r'\)\s*\{([^}]+)\}', s)
            label   = (m_emoji.group(1) if m_emoji else '') + (' ' + m_label.group(1) if m_label else ' chip')
            elements.append({'type': 'Button', 'label': label.strip(),
                              'action': m_act.group(1).strip()[:60] if m_act else '—',
                              'bg': None, 'line': i+1})

        # ── CourseCard (tappable card on Home) ─────────────────────────────
        elif re.search(r'CourseCard\s*\(', s) and 'fun ' not in s:
            m_act = re.search(r'onClick\s*=\s*\{([^}]+)\}', ''.join(lines[i:i+8]))
            elements.append({'type': 'Card', 'label': 'Course card',
                              'icon': None, 'tint': None,
                              'action': m_act.group(1).strip()[:60] if m_act else 'Opens course screen',
                              'line': i+1})

        # ── TopicRow (course screen expandable topic) ──────────────────────
        elif re.search(r'TopicRow\s*\(', s) and 'fun ' not in s:
            m_act = re.search(r'onClick\s*=\s*\{([^}]+)\}', ''.join(lines[i:i+10]))
            elements.append({'type': 'Card', 'label': 'Topic row (tap to expand/collapse)',
                              'icon': None, 'tint': None,
                              'action': m_act.group(1).strip()[:60] if m_act else 'Expand/collapse lesson list',
                              'line': i+1})

        # ── LessonItem (individual lesson row in course screen) ────────────
        elif re.search(r'LessonItem\s*\(', s) and 'fun ' not in s:
            m_act = re.search(r'onClick\s*=\s*\{([^}]+)\}', ''.join(lines[i:i+8]))
            elements.append({'type': 'ActionRow', 'label': 'Lesson item (tap to toggle complete)',
                              'icon': None,
                              'action': m_act.group(1).strip()[:60] if m_act else 'Toggle lesson complete',
                              'line': i+1})

        # ── Generic .clickable with inline lambda ──────────────────────────
        elif '.clickable {' in s or '.clickable(' in s:
            # Only capture if it's on a container (Row/Column/Box) with a meaningful action
            ctx = s[:s.find('.clickable')]
            m_act = re.search(r'\.clickable\s*\{([^}]+)\}', s)
            if m_act:
                act = m_act.group(1).strip()
                # Skip trivial onClick lambdas already captured above
                if act and act != 'onClick()' and len(act) > 3:
                    # look back a few lines for a Text label
                    lbl = '—'
                    for j in range(max(0, i-5), i):
                        m = re.search(r'Text\s*\(\s*"([^"]+)"', lines[j])
                        if m: lbl = m.group(1); break
                    elements.append({'type': 'Card', 'label': f'Tappable container ({lbl})',
                                      'action': act[:60], 'icon': None, 'tint': None, 'line': i+1})

        i += 1

    return elements, sorted(colors_set), nav_calls

# ─── auto-discover screens ─────────────────────────────────────────────────
# No hardcoded lists. Everything is read from the filesystem.
# Adding a new *Screen*.kt or *Entry.kt is picked up automatically.

def feat_id_from_path(fpath):
    """feature/feature-home/… → 'home'"""
    for part in Path(fpath).parts:
        if part.startswith('feature-'):
            return part[len('feature-'):]
    return 'unknown'

def display_name_from_stem(stem):
    """'AllNotesScreen' → 'All Notes'  |  'HomeScreen' → 'Home'"""
    name = stem.replace('Screen', '')
    return re.sub(r'([A-Z])', r' \1', name).strip()

# Which feature modules are course modules? Any that have a *_course.json asset.
course_feat_ids = set()
for jf in ROOT.glob('feature/*/src/main/assets/*_course.json'):
    for part in jf.parts:
        if part.startswith('feature-'):
            course_feat_ids.add(part[len('feature-'):])
            break

# ── Collect course entries from ALL *Entry.kt files (fully dynamic) ────────
course_entries = []
seen_entry_ids = set()
for entry_file in sorted(ROOT.glob('feature/*/src/main/kotlin/**/*Entry.kt')):
    if 'build' in str(entry_file): continue
    content = readf(entry_file)
    m_id    = re.search(r'override val id\s*=\s*"([^"]+)"', content)
    m_title = re.search(r'override val title\s*=\s*"([^"]+)"', content)
    m_icon  = re.search(r'override val icon\s*=\s*"([^"]+)"', content)
    m_color = re.search(r'override val color\s*=\s*0x([0-9A-Fa-f]{8,10})L', content)
    m_sub   = re.search(r'override val subtitle\s*=\s*"([^"]+)"', content)
    if not (m_id and m_title): continue
    cid = m_id.group(1)
    if cid in seen_entry_ids: continue
    seen_entry_ids.add(cid)
    entry = {
        'id':       cid,
        'title':    m_title.group(1),
        'icon':     m_icon.group(1)  if m_icon  else '📚',
        'accent':   '#' + m_color.group(1)[-6:].upper() if m_color else ACCENT_MAP.get(cid, '#00FF88'),
        'subtitle': m_sub.group(1)   if m_sub   else '',
        'topics': 0, 'lessons': 0, 'minutes': 0,
    }
    # Update ACCENT_MAP so platform screens that nav into this course get right colour
    ACCENT_MAP[cid] = entry['accent']
    # Load course stats from JSON
    json_path = ROOT / f'feature/feature-{cid}/src/main/assets/{cid}_course.json'
    if json_path.exists():
        data = json.loads(json_path.read_text('utf-8'))
        entry['topics']  = len(data.get('topics', []))
        entry['lessons'] = sum(len(t['lessons']) for t in data.get('topics', []))
        entry['minutes'] = sum(l.get('durationMin',0) for t in data.get('topics',[]) for l in t['lessons'])
    course_entries.append(entry)

# ── Collect all *Screen*.kt files (fully dynamic) ──────────────────────────
all_screen_files = sorted(
    [f for f in ROOT.rglob('*Screen*.kt') if 'build' not in str(f)],
    key=lambda f: (feat_id_from_path(f) in course_feat_ids, feat_id_from_path(f), f.name)
)

screens_data = []
course_template_added = False

for filepath in all_screen_files:
    fid       = feat_id_from_path(filepath)
    is_course = fid in course_feat_ids

    if is_course:
        if not course_template_added:
            # Use the first discovered course screen as the structural template
            course_template_added = True
            elements, colors, navs = parse_file(filepath)
            screens_data.append({
                'id':             'course_template',
                'name':           f'Course Screen (×{len(course_entries)})',
                'accent':         'multi',
                'file':           'feature/feature-{id}/src/main/kotlin/…/{Name}Screen.kt',
                'elements':       elements,
                'colors':         colors,
                'navs':           navs,
                'is_course':      True,
                'course_entries': course_entries,
            })
        # Every other course screen is intentionally skipped — same structure
        continue

    # Platform screen
    elements, colors, navs = parse_file(filepath)
    screens_data.append({
        'id':        fid + '_' + filepath.stem.lower(),
        'name':      display_name_from_stem(filepath.stem),
        'accent':    ACCENT_MAP.get(fid, '#00FF88'),
        'file':      str(filepath.relative_to(ROOT)),
        'elements':  elements,
        'colors':    colors,
        'navs':      navs,
        'is_course': False,
    })

# Number after sorting (platform first, then course template)
for idx, s in enumerate(screens_data):
    s['num'] = idx + 1

# ─── auto-discover shared components ───────────────────────────────────────
# Any .kt file in core/ that defines @Composable functions is included.

components = []
seen_comp_names = set()
for kt in sorted(ROOT.rglob('core/*/src/main/kotlin/**/*.kt')):
    if 'build' in str(kt): continue
    content = readf(kt)
    if '@Composable' not in content: continue
    # Skip ViewModel, DAO, entity, repository, engine files — UI only
    skip_stems = {'ViewModel','Dao','Entity','Repository','Database','Module',
                  'Engine','System','Registry','Application','Migration'}
    if any(s in kt.stem for s in skip_stems): continue
    if kt.stem in seen_comp_names: continue
    seen_comp_names.add(kt.stem)
    els, clrs, _ = parse_file(kt)
    params    = re.findall(r'fun \w+\([^)]+\)', content)
    sig       = params[0] if params else ''
    param_names = re.findall(r'(\w+)\s*:', sig)
    components.append({
        'name':     kt.stem,
        'file':     str(kt.relative_to(ROOT)),
        'params':   param_names,
        'elements': els,
        'colors':   clrs,
    })

# ─── parse navigation graph ────────────────────────────────────────────────

navgraph_path = ROOT / 'app/src/main/kotlin/com/ethicalhacking/app/navigation/AppNavGraph.kt'
navgraph_content = readf(navgraph_path)

routes = {}
for m in re.finditer(r'const val (\w+)\s*=\s*"([^"]+)"', navgraph_content):
    routes[m.group(1)] = m.group(2)
for m in re.finditer(r'fun (\w+)\([^)]+\)\s*=\s*"([^"]+)', navgraph_content):
    routes[m.group(1) + '(…)'] = m.group(2) + '…'

# ─── HTML generation ──────────────────────────────────────────────────────

def swatch(hex_col, size=14):
    return f'<span class="swatch" style="background:{esc(hex_col)};width:{size}px;height:{size}px" title="{esc(hex_col)}"></span>'

def type_badge(t):
    meta = TYPE_META.get(t, {'badge': t.upper(), 'bg': '#1C2537', 'fg': '#8892B0'})
    return (f'<span class="badge" style="background:{meta["bg"]};color:{meta["fg"]}">'
            f'{esc(meta["badge"])}</span>')

def icon_chip(name):
    if not name: return ''
    return f'<code class="icon-chip">{esc(name)}</code>'

def color_palette(colors, accent):
    if not colors: return '<span style="color:#4a5568">none detected</span>'
    out = []
    for c in colors:
        border = '2px solid #fff' if c.upper() == accent.upper() else '1px solid #233554'
        out.append(f'<span class="swatch-wrap"><span class="swatch" style="background:{esc(c)};border:{border}" title="{esc(c)}"></span>'
                   f'<span class="swatch-hex">{esc(c)}</span></span>')
    return ' '.join(out)

def nav_tags(navs):
    if not navs: return '<span style="color:#4a5568">—</span>'
    parts = []
    for n in navs[:8]:
        parts.append(f'<span class="nav-tag">{esc(n)}</span>')
    if len(navs) > 8:
        parts.append(f'<span style="color:#4a5568">+{len(navs)-8} more</span>')
    return ' '.join(parts)

def elements_table(elements, file_rel, screen_num):
    if not elements:
        return '<p class="empty">No interactive elements detected in this file.</p>'

    rows = []
    for idx, el in enumerate(elements, 1):
        t = el.get('type','?')
        lbl = esc(el.get('label','—'))
        act = esc(str(el.get('action','—')))
        line = el.get('line', '?')
        icon = el.get('icon')
        tint = el.get('tint')
        bg   = el.get('bg')

        # colour column
        swatches_html = ''
        if tint:  swatches_html += swatch(tint) + ' '
        if bg:    swatches_html += swatch(bg) + ' '
        if not swatches_html: swatches_html = '<span style="color:#4a5568">—</span>'

        # label display
        lbl_html = f'<strong>{lbl}</strong>'
        if icon:
            lbl_html += ' ' + icon_chip(icon)

        # file link with line number
        file_link = f'<a class="file-link" href="#">{esc(file_rel.split("/")[-1])}:{line}</a>'

        rows.append(
            f'<tr>'
            f'<td class="id-col">#{screen_num}.{idx}</td>'
            f'<td>{type_badge(t)}</td>'
            f'<td>{lbl_html}</td>'
            f'<td>{swatches_html}</td>'
            f'<td class="action-col">{act}</td>'
            f'<td>{file_link}</td>'
            f'</tr>'
        )
    return (
        '<table class="elem-table">'
        '<thead><tr><th>ID</th><th>Type</th><th>Label / Icon</th>'
        '<th>Colour</th><th>Action / Connects to</th><th>File:Line</th></tr></thead>'
        '<tbody>' + ''.join(rows) + '</tbody>'
        '</table>'
    )

# ─── Build full HTML ───────────────────────────────────────────────────────

sidebar_items = []
for s in screens_data:
    acc = s['accent'] if s['accent'] != 'multi' else '#CCD6F6'
    cnt = len(s['elements'])
    sidebar_items.append(
        f'<li onclick="show(\'{esc(s["id"])}\')" id="nav-{esc(s["id"])}" class="nav-item">'
        f'<span class="nav-dot" style="background:{esc(acc)}"></span>'
        f'<span class="nav-label">#{s["num"]} {esc(s["name"])}</span>'
        f'<span class="nav-cnt">{cnt}</span>'
        f'</li>'
    )
sidebar_items.append('<li class="nav-sep">SHARED COMPONENTS</li>')
for comp in components:
    sidebar_items.append(
        f'<li onclick="show(\'comp-{esc(comp["name"])}\')" id="nav-comp-{esc(comp["name"])}" class="nav-item">'
        f'<span class="nav-dot" style="background:#4a5568"></span>'
        f'<span class="nav-label">{esc(comp["name"])}</span>'
        f'<span class="nav-cnt">{len(comp["elements"])}</span>'
        f'</li>'
    )

# Build screen sections
sections_html = []
for s in screens_data:
    acc = s['accent'] if s['accent'] != 'multi' else '#CCD6F6'
    swatch_html = '' if s['accent'] == 'multi' else (
        f'Accent&nbsp;{swatch(acc, 16)}&nbsp;<code>{esc(s["accent"])}</code>')

    header_extra = ''
    if s.get('is_course') and s.get('course_entries'):
        rows = []
        for ce in s['course_entries']:
            rows.append(
                f'<tr>'
                f'<td>{esc(ce["icon"])}</td>'
                f'<td><strong style="color:{esc(ce["accent"])}">{esc(ce["title"])}</strong></td>'
                f'<td><code>{esc(ce["id"])}</code></td>'
                f'<td>{swatch(ce["accent"])}&nbsp;<code>{esc(ce["accent"])}</code></td>'
                f'<td>{ce.get("topics",0)} topics</td>'
                f'<td>{ce.get("lessons",0)} lessons</td>'
                f'<td>{ce.get("minutes",0)//60}h {ce.get("minutes",0)%60}m</td>'
                f'</tr>'
            )
        header_extra = (
            '<h3 style="color:#8892B0;margin:20px 0 8px">All 10 Course Modules</h3>'
            '<table class="elem-table"><thead><tr><th></th><th>Course</th><th>ID</th>'
            '<th>Accent</th><th>Topics</th><th>Lessons</th><th>Time</th></tr></thead>'
            '<tbody>' + ''.join(rows) + '</tbody></table>'
        )

    section = (
        f'<section id="{esc(s["id"])}" class="screen-section" style="display:none">'
        f'<div class="screen-header">'
        f'<div class="screen-title">'
        f'<span class="screen-num">#{s["num"]}</span>'
        f'<span class="screen-name">{esc(s["name"])}</span>'
        f'</div>'
        f'<div class="screen-meta">'
        f'<span class="file-path">📁 {esc(s["file"])}</span>'
        f'{"&nbsp;&nbsp;" + swatch_html if swatch_html else ""}'
        f'</div>'
        f'</div>'
        + header_extra +
        f'<div class="info-row">'
        f'<div class="info-box"><span class="info-label">Elements detected</span>'
        f'<span class="info-val">{len(s["elements"])}</span></div>'
        f'<div class="info-box"><span class="info-label">Colours in file</span>'
        f'<span class="info-val">{len(s["colors"])}</span></div>'
        f'<div class="info-box"><span class="info-label">Navigate calls</span>'
        f'<span class="info-val">{len(s["navs"])}</span></div>'
        f'</div>'
        f'<h3 class="sub-heading">Colour Palette</h3>'
        f'<div class="palette">{color_palette(s["colors"], acc)}</div>'
        f'<h3 class="sub-heading">Navigation Targets</h3>'
        f'<div class="palette">{nav_tags(s["navs"])}</div>'
        f'<h3 class="sub-heading">Interactive Elements <span class="badge-count">{len(s["elements"])}</span></h3>'
        + elements_table(s['elements'], s['file'], s['num']) +
        f'</section>'
    )
    sections_html.append(section)

# Shared component sections
for comp in components:
    sig_params = ', '.join(esc(p) for p in comp['params'][:6])
    section = (
        f'<section id="comp-{esc(comp["name"])}" class="screen-section" style="display:none">'
        f'<div class="screen-header">'
        f'<div class="screen-title">'
        f'<span class="screen-num comp">COMP</span>'
        f'<span class="screen-name">{esc(comp["name"])}</span>'
        f'</div>'
        f'<div class="screen-meta"><span class="file-path">📁 {esc(comp["file"])}</span></div>'
        f'</div>'
        f'<h3 class="sub-heading">Parameters</h3>'
        f'<code class="param-sig">({sig_params}{',...' if len(comp["params"]) > 6 else ""})</code>'
        f'<h3 class="sub-heading">Colour Palette</h3>'
        f'<div class="palette">{color_palette(comp["colors"], "#00FF88")}</div>'
        f'<h3 class="sub-heading">Internal Elements <span class="badge-count">{len(comp["elements"])}</span></h3>'
        + elements_table(comp['elements'], comp['file'], 'C') +
        f'</section>'
    )
    sections_html.append(section)

# Routes section
route_rows = ''.join(
    f'<tr><td><code>Routes.{esc(k)}</code></td><td><code>"{esc(v)}"</code></td></tr>'
    for k, v in sorted(routes.items())
)
sections_html.append(
    f'<section id="routes" style="display:none">'
    f'<div class="screen-header"><div class="screen-title">'
    f'<span class="screen-num comp">NAV</span>'
    f'<span class="screen-name">Route Constants</span>'
    f'</div><div class="screen-meta"><span class="file-path">📁 app/…/AppNavGraph.kt</span></div></div>'
    f'<table class="elem-table"><thead><tr><th>Constant</th><th>Route string</th></tr></thead>'
    f'<tbody>{route_rows}</tbody></table>'
    f'</section>'
)

total_elements = sum(len(s['elements']) for s in screens_data)
total_colors   = len(set(c for s in screens_data for c in s['colors']))

html_out = f"""<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1.0">
<title>EH Academy — UI Map</title>
<style>
*,*::before,*::after{{box-sizing:border-box;margin:0;padding:0}}
html,body{{height:100%;font-family:'Courier New',monospace;background:#0A0E1A;color:#CCD6F6;overflow:hidden}}
#app{{display:flex;flex-direction:column;height:100vh}}

/* ── Top bar ── */
#topbar{{display:flex;align-items:center;gap:12px;padding:10px 16px;
  background:#0A0E1A;border-bottom:1px solid #233554;flex-shrink:0;z-index:10}}
.logo{{font-size:16px;font-weight:bold;color:#00FF88;letter-spacing:2px;white-space:nowrap}}
.subtitle{{font-size:11px;color:#8892B0;white-space:nowrap}}
#search{{flex:1;max-width:360px;background:#1C2537;border:1px solid #233554;border-radius:6px;
  padding:5px 10px;color:#CCD6F6;font-family:inherit;font-size:12px}}
#search:focus{{outline:none;border-color:#00B4D8}}
#search::placeholder{{color:#4a5568}}
.gen-time{{margin-left:auto;font-size:11px;color:#4a5568;white-space:nowrap}}
.stats-bar{{display:flex;gap:12px}}
.stat{{font-size:11px;color:#8892B0}}.stat b{{color:#CCD6F6}}

/* ── Layout ── */
#main{{display:flex;flex:1;overflow:hidden}}

/* ── Sidebar ── */
#sidebar{{width:260px;flex-shrink:0;overflow-y:auto;border-right:1px solid #233554;
  background:#090D18;display:flex;flex-direction:column}}
.nav-sep{{padding:10px 14px 4px;font-size:10px;color:#4a5568;letter-spacing:2px;
  border-top:1px solid #233554;margin-top:8px}}
.nav-item{{display:flex;align-items:center;gap:8px;padding:8px 14px;cursor:pointer;
  border-bottom:1px solid #111827;transition:background .1s;user-select:none}}
.nav-item:hover{{background:#1C2537}}
.nav-item.active{{background:#1C2537;border-left:2px solid #00FF88}}
.nav-dot{{width:8px;height:8px;border-radius:50%;flex-shrink:0}}
.nav-label{{font-size:11px;flex:1;color:#8892B0}}
.nav-item.active .nav-label{{color:#CCD6F6}}
.nav-cnt{{font-size:10px;color:#4a5568;background:#1C2537;border-radius:10px;
  padding:1px 6px;flex-shrink:0}}
.routes-btn{{margin:8px 14px;padding:6px 10px;background:#1C2537;border:1px solid #233554;
  border-radius:6px;cursor:pointer;font-size:11px;color:#8892B0;text-align:center}}
.routes-btn:hover{{background:#233554;color:#CCD6F6}}

/* ── Content ── */
#content{{flex:1;overflow-y:auto;padding:24px 28px}}
#welcome{{display:flex;flex-direction:column;align-items:center;justify-content:center;
  height:100%;gap:12px;color:#8892B0;text-align:center}}
#welcome h2{{color:#CCD6F6;font-size:18px}}
#welcome p{{max-width:420px;line-height:1.7;font-size:13px}}

/* ── Screen section ── */
.screen-section{{max-width:1000px}}
.screen-header{{padding-bottom:16px;border-bottom:1px solid #233554;margin-bottom:20px}}
.screen-title{{display:flex;align-items:center;gap:12px;margin-bottom:8px}}
.screen-num{{background:#233554;color:#8892B0;font-size:11px;font-weight:bold;
  padding:2px 8px;border-radius:4px;flex-shrink:0}}
.screen-num.comp{{background:#1a1040;color:#BD93F9}}
.screen-name{{font-size:22px;font-weight:bold;color:#CCD6F6}}
.screen-meta{{font-size:12px;color:#8892B0;display:flex;align-items:center;gap:16px;flex-wrap:wrap}}
.file-path{{color:#4a5568}}

.info-row{{display:flex;gap:12px;margin:16px 0;flex-wrap:wrap}}
.info-box{{background:#111827;border:1px solid #233554;border-radius:8px;padding:12px 16px;
  flex:1;min-width:120px}}
.info-label{{display:block;font-size:10px;color:#4a5568;letter-spacing:1px;margin-bottom:4px}}
.info-val{{font-size:24px;font-weight:bold;color:#CCD6F6}}

.sub-heading{{font-size:12px;color:#8892B0;letter-spacing:2px;margin:20px 0 10px;
  text-transform:uppercase;font-weight:bold}}
.badge-count{{font-size:11px;background:#233554;color:#8892B0;border-radius:10px;
  padding:1px 8px;font-weight:normal;letter-spacing:0;text-transform:none}}

/* ── Colour palette ── */
.palette{{display:flex;gap:8px;flex-wrap:wrap;align-items:center;margin-bottom:8px}}
.swatch{{display:inline-block;border-radius:3px;cursor:help;vertical-align:middle}}
.swatch-wrap{{display:flex;align-items:center;gap:4px}}
.swatch-hex{{font-size:11px;color:#8892B0}}

/* ── Nav tags ── */
.nav-tag{{background:#1C2537;border:1px solid #233554;border-radius:4px;
  padding:2px 8px;font-size:11px;color:#00B4D8}}

/* ── Element table ── */
.elem-table{{width:100%;border-collapse:collapse;font-size:12px;margin-top:4px}}
.elem-table thead tr{{background:#111827}}
.elem-table th{{padding:8px 10px;text-align:left;color:#8892B0;font-size:10px;
  letter-spacing:1px;border-bottom:1px solid #233554;white-space:nowrap}}
.elem-table td{{padding:8px 10px;border-bottom:1px solid #111827;vertical-align:middle}}
.elem-table tr:hover td{{background:#111827}}
.id-col{{color:#4a5568;font-size:11px;white-space:nowrap;width:60px}}
.action-col{{font-size:11px;color:#8892B0;max-width:220px;word-break:break-word}}
.badge{{font-size:10px;font-weight:bold;padding:2px 7px;border-radius:4px;
  white-space:nowrap;letter-spacing:.5px}}
.icon-chip{{background:#1C2537;color:#00B4D8;padding:2px 6px;border-radius:4px;
  font-size:11px;margin-left:4px}}
.file-link{{color:#4a5568;font-size:11px;text-decoration:none}}
.file-link:hover{{color:#8892B0}}
.param-sig{{display:block;background:#111827;border:1px solid #233554;border-radius:6px;
  padding:10px 14px;color:#00FF88;font-size:12px;margin-bottom:16px}}
.empty{{color:#4a5568;font-style:italic;padding:16px 0}}

/* ── Search highlight ── */
.search-hidden{{display:none!important}}
mark{{background:rgba(0,180,216,.25);color:#CCD6F6;border-radius:2px}}

/* ── Scrollbar ── */
::-webkit-scrollbar{{width:4px}}
::-webkit-scrollbar-track{{background:transparent}}
::-webkit-scrollbar-thumb{{background:#233554;border-radius:2px}}
</style>
</head>
<body>
<div id="app">

<!-- Top bar -->
<div id="topbar">
  <div class="logo">&gt;&nbsp;EH_ACADEMY</div>
  <div class="subtitle">UI Map</div>
  <input id="search" type="text" placeholder="🔍  Search elements, labels, icons, colours…" oninput="doSearch(this.value)">
  <div class="stats-bar">
    <span class="stat">Screens <b>{len(screens_data)}</b></span>
    <span class="stat">Elements <b>{total_elements}</b></span>
    <span class="stat">Colours <b>{total_colors}</b></span>
    <span class="stat">Components <b>{len(components)}</b></span>
  </div>
  <div class="gen-time">⟳ Generated {esc(DATE)}</div>
</div>

<div id="main">
  <!-- Sidebar -->
  <div id="sidebar">
    <ul style="list-style:none">
      {''.join(sidebar_items)}
    </ul>
    <div class="routes-btn" onclick="show('routes')">📍 Route Constants</div>
    <div style="height:24px"></div>
  </div>

  <!-- Content -->
  <div id="content">
    <div id="welcome">
      <div style="font-size:48px">⚡</div>
      <h2>EH Academy — UI Map</h2>
      <p>
        Every button, icon, toggle, input, and dialog in the project — parsed directly
        from Kotlin source code. Select a screen from the sidebar to explore its elements.
      </p>
      <p style="font-size:11px;color:#4a5568;margin-top:4px">
        Generated from source on {esc(DATE)}.
        Run <code style="color:#00FF88">./scripts/generate_ui_map.sh</code> after any code change to refresh.
      </p>
    </div>
    {''.join(sections_html)}
  </div>
</div>

</div>
<script>
// ── state ───────────────────────────────────────────────────────────────────
let activeId = null;

function show(id) {{
  if (activeId) {{
    const prev = document.getElementById(activeId);
    if (prev) prev.style.display = 'none';
    const pnav = document.getElementById('nav-' + activeId);
    if (pnav) pnav.classList.remove('active');
  }}
  document.getElementById('welcome').style.display = 'none';
  const sec = document.getElementById(id);
  if (sec) {{ sec.style.display = 'block'; activeId = id; }}
  const nav = document.getElementById('nav-' + id);
  if (nav) {{ nav.classList.add('active'); nav.scrollIntoView({{block:'nearest'}}); }}
}}

// ── search ──────────────────────────────────────────────────────────────────
function doSearch(q) {{
  const query = q.toLowerCase().trim();
  if (!query) {{
    // restore all, remove highlights
    document.querySelectorAll('.nav-item').forEach(el => el.classList.remove('search-hidden'));
    document.querySelectorAll('.elem-table tbody tr').forEach(r => r.classList.remove('search-hidden'));
    document.querySelectorAll('mark').forEach(m => {{
      const parent = m.parentNode;
      parent.replaceChild(document.createTextNode(m.textContent), m);
      parent.normalize();
    }});
    return;
  }}
  // Filter nav items
  document.querySelectorAll('.nav-item').forEach(el => {{
    const txt = el.textContent.toLowerCase();
    el.classList.toggle('search-hidden', !txt.includes(query));
  }});
  // Filter table rows across all screens
  document.querySelectorAll('.elem-table tbody tr').forEach(row => {{
    const txt = row.textContent.toLowerCase();
    row.classList.toggle('search-hidden', !txt.includes(query));
  }});
  // Auto-open first screen that has matching rows
  const firstMatch = document.querySelector('.elem-table tbody tr:not(.search-hidden)');
  if (firstMatch) {{
    const section = firstMatch.closest('section');
    if (section && section.id !== activeId) show(section.id);
  }}
}}

// ── keyboard shortcut: / to focus search ───────────────────────────────────
document.addEventListener('keydown', e => {{
  if (e.key === '/' && document.activeElement.id !== 'search') {{
    e.preventDefault();
    document.getElementById('search').focus();
  }}
  if (e.key === 'Escape') document.getElementById('search').value = '', doSearch('');
}});

// ── open first screen on load ───────────────────────────────────────────────
window.onload = () => {{
  const first = document.querySelector('.nav-item');
  if (first) {{
    const id = first.id.replace('nav-','');
    show(id);
  }}
}};
</script>
</body>
</html>"""

OUT.write_text(html_out, encoding='utf-8')
print(f"  ui_map.html written — {len(screens_data)} screens, {total_elements} elements, {total_colors} colours")
PYEOF

echo ""
echo "✓ UI Map ready — open in browser:"
echo "  file://$OUT"
echo ""
echo "Tip: Run this script any time you add or change a button, icon, or colour."
