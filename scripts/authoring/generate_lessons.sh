#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  generate_lessons.sh
#  Auto-generates HTML scaffold files for any lesson that has no HTML yet.
#
#  Rules:
#    - If  assets/lessons/{lesson_id}.html EXISTS  → leave it alone (never overwrite)
#    - If  assets/lessons/{lesson_id}.html MISSING → create a rich scaffold
#    - Run this every time you add new lessons to a *_course.json
#
#  Usage:
#    ./scripts/generate_lessons.sh              # all courses
#    ./scripts/generate_lessons.sh pentest      # one course only
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
TARGET_COURSE="${1:-}"
DATE="$(date '+%Y-%m-%d')"
CREATED=0
SKIPPED=0
TOTAL=0

require_tool() { command -v "$1" &>/dev/null || { echo "ERROR: $1 required"; exit 1; }; }
require_tool python3

# ── HTML template variables ────────────────────────────────────────────────
# accent_color and course-specific values injected per-lesson
html_scaffold() {
  local lesson_id="$1"
  local lesson_title="$2"
  local lesson_type="$3"
  local duration_min="$4"
  local difficulty="$5"
  local tags_csv="$6"
  local topic_title="$7"
  local course_title="$8"
  local accent="$9"

  local type_icon
  case "$lesson_type" in
    theory) type_icon="📖" ;;
    lab)    type_icon="🔬" ;;
    quiz)   type_icon="🎯" ;;
    demo)   type_icon="🖥" ;;
    *)      type_icon="📄" ;;
  esac

  cat <<HTML
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
<title>${lesson_title}</title>
<style>
  :root { --accent: ${accent}; }
  * { box-sizing: border-box; margin: 0; padding: 0; }
  body { background: #0A0E1A; color: #CCD6F6; font-family: 'Courier New', monospace;
         padding: 16px; line-height: 1.75; font-size: 14px; }
  .meta { display: flex; gap: 10px; flex-wrap: wrap; margin-bottom: 18px; }
  .chip { background: #1C2537; border: 1px solid #233554; border-radius: 20px;
          padding: 3px 10px; font-size: 11px; color: #8892B0; }
  .chip.accent { border-color: var(--accent); color: var(--accent); }
  h1 { color: var(--accent); font-size: 1.4em; border-bottom: 1px solid color-mix(in srgb, var(--accent) 25%, transparent);
       padding-bottom: 10px; margin-bottom: 14px; }
  h2 { color: color-mix(in srgb, var(--accent) 80%, white); font-size: 1.05em;
       margin-top: 22px; margin-bottom: 8px; }
  h3 { color: #8892B0; font-size: 0.95em; margin-top: 16px; margin-bottom: 6px; }
  p  { margin-bottom: 12px; }
  pre, code { background: #111827; border-radius: 6px; color: #00FF88;
              font-family: 'Courier New', monospace; font-size: 0.88em; }
  code { padding: 2px 6px; }
  pre  { display: block; padding: 14px; overflow-x: auto; margin: 12px 0;
         border-left: 3px solid var(--accent); line-height: 1.5; }
  pre .cmd { color: #00FF88; }
  pre .out { color: #8892B0; }
  pre .cmt { color: #4a5568; font-style: italic; }
  .box { border-radius: 6px; padding: 14px; margin: 14px 0; }
  .tip  { background: #003319; border-left: 4px solid #00FF88; }
  .warn { background: #2D0000; border-left: 4px solid #FF4444; }
  .info { background: #00162C; border-left: 4px solid #00B4D8; }
  .lab  { background: #1a1040; border-left: 4px solid #BD93F9; }
  table { width: 100%; border-collapse: collapse; margin: 14px 0; font-size: 13px; }
  th { background: #1C2537; color: var(--accent); padding: 8px 10px; text-align: left; }
  td { padding: 8px 10px; border-bottom: 1px solid #233554; vertical-align: top; }
  ul, ol { padding-left: 20px; margin-bottom: 12px; }
  li { margin: 5px 0; }
  .obj-list { list-style: none; padding: 0; }
  .obj-list li::before { content: "▸ "; color: var(--accent); }
  .done-list li::before { content: "✓ "; color: #00FF88; }
  .progress-note { color: #8892B0; font-size: 12px; border-top: 1px solid #233554;
                   margin-top: 28px; padding-top: 10px; text-align: center; }
</style>
</head>
<body>

<h1>${type_icon} ${lesson_title}</h1>

<div class="meta">
  <span class="chip accent">${lesson_type^^}</span>
  <span class="chip">⏱ ${duration_min} min</span>
  <span class="chip">${difficulty}</span>
  <span class="chip">📂 ${topic_title}</span>
$(echo "$tags_csv" | tr ',' '\n' | while read -r tag; do
    tag="$(echo "$tag" | xargs)"
    [ -n "$tag" ] && echo "  <span class=\"chip\">#${tag}</span>"
done)
</div>

<!-- ═══════════════════════════════════════════════════════════════════════
     LESSON CONTENT STARTS HERE
     Edit everything below this line.
     Do NOT edit the <head> section above or the .meta block.
     Run ./scripts/generate_lessons.sh to create new lesson scaffolds.
     Run ./scripts/build.sh to rebuild the browser preview.
     ═══════════════════════════════════════════════════════════════════════ -->

<h2>🎯 Learning Objectives</h2>
<ul class="obj-list">
  <li><!-- TODO: Add objective 1 --></li>
  <li><!-- TODO: Add objective 2 --></li>
  <li><!-- TODO: Add objective 3 --></li>
</ul>

<h2>📖 Introduction</h2>
<p>
  <!-- TODO: Write 2-3 paragraphs introducing this lesson -->
</p>

<h2>🔍 Core Concepts</h2>
<p><!-- TODO: Explain the main concepts --></p>

<!-- Example code block — uncomment and fill:
<pre><span class="cmt"># Example command</span>
<span class="cmd">$ your-command --flag value</span>
<span class="out">Expected output here</span></pre>
-->

<!-- Example info box:
<div class="box info">
  <strong>Note:</strong> Important information goes here.
</div>
-->

<!-- Example warning box:
<div class="box warn">
  <strong>Warning:</strong> Legal / safety note goes here.
</div>
-->

<!-- Example tip box:
<div class="box tip">
  <strong>Pro Tip:</strong> Practical tip goes here.
</div>
-->

$(if [ "$lesson_type" = "lab" ]; then
cat <<LAB
<h2>🔬 Lab Exercise</h2>
<div class="box lab">
  <strong>Lab Environment:</strong> <!-- TODO: Describe setup -->
</div>

<h3>Step 1: Setup</h3>
<p><!-- TODO --></p>

<h3>Step 2: Execute</h3>
<pre><span class="cmt"># TODO: Add commands</span>
</pre>

<h3>Step 3: Analyze Results</h3>
<p><!-- TODO --></p>
LAB
fi)

$(if [ "$lesson_type" = "quiz" ]; then
cat <<QUIZ
<h2>🎯 Knowledge Check</h2>
<p>Test yourself before the formal quiz:</p>
<ol>
  <li><!-- TODO: Question 1 --></li>
  <li><!-- TODO: Question 2 --></li>
  <li><!-- TODO: Question 3 --></li>
</ol>
QUIZ
fi)

<h2>✅ Key Takeaways</h2>
<ul class="done-list">
  <li><!-- TODO: Takeaway 1 --></li>
  <li><!-- TODO: Takeaway 2 --></li>
</ul>

<h2>📚 Further Reading</h2>
<ul>
  <li><!-- TODO: Reference / link --></li>
</ul>

<p class="progress-note">
  📍 ${course_title}  ·  ${topic_title}  ·  ${lesson_id}<br>
  Generated ${DATE} — edit this file to add content
</p>

</body>
</html>
HTML
}

# ── Accent color lookup ────────────────────────────────────────────────────
course_accent() {
  case "$1" in
    pentest)   echo "#00FF88" ;;
    recon)     echo "#00B4D8" ;;
    network)   echo "#4D79FF" ;;
    webapp)    echo "#FF9F43" ;;
    wireless)  echo "#BD93F9" ;;
    redteam)   echo "#FF4D4D" ;;
    forensics) echo "#1DE9B6" ;;
    malware)   echo "#FF79C6" ;;
    crypto)    echo "#FFD700" ;;
    social)    echo "#CCD6F6" ;;
    *)         echo "#00FF88" ;;
  esac
}

# ── Main loop ──────────────────────────────────────────────────────────────
for json_file in "$ROOT"/feature/*/src/main/assets/*_course.json; do
  [ -f "$json_file" ] || continue
  course_id=$(python3 -c "import json; print(json.load(open('$json_file'))['id'])")
  [ -n "$TARGET_COURSE" ] && [ "$course_id" != "$TARGET_COURSE" ] && continue

  course_title=$(python3 -c "import json; print(json.load(open('$json_file'))['title'])")
  feature_dir="$(dirname "$(dirname "$(dirname "$(dirname "$json_file")")")")"
  lessons_dir="$feature_dir/src/main/assets/lessons"
  accent=$(course_accent "$course_id")

  mkdir -p "$lessons_dir"

  TMPFILE=$(mktemp)
  python3 -c "
import json, sys
data = json.load(open('$json_file'))
for topic in data['topics']:
    for lesson in topic['lessons']:
        tags = ','.join(lesson.get('tags', []))
        print('{}|{}|{}|{}|{}|{}|{}'.format(
            lesson['id'], lesson['title'], lesson['type'],
            lesson['durationMin'], lesson.get('difficulty','beginner'),
            tags, topic['title']))
" > "$TMPFILE"

  while IFS='|' read -r lid ltitle ltype ldur ldiff ltags ttitle; do
    TOTAL=$((TOTAL + 1))
    out_file="$lessons_dir/${lid}.html"
    if [ -f "$out_file" ]; then
      SKIPPED=$((SKIPPED + 1))
    else
      html_scaffold "$lid" "$ltitle" "$ltype" "$ldur" "$ldiff" "$ltags" "$ttitle" "$course_title" "$accent" > "$out_file"
      CREATED=$((CREATED + 1))
      echo "  [NEW] $course_id/lessons/${lid}.html"
    fi
  done < "$TMPFILE"
  rm -f "$TMPFILE"
done

echo ""
echo "generate_lessons.sh complete"
echo "  Created : $CREATED HTML files"
echo "  Skipped : $SKIPPED (already existed — content preserved)"
echo "  Total   : $TOTAL lessons across all courses"
echo ""
echo "Next step: run ./scripts/build.sh to update the browser preview"
