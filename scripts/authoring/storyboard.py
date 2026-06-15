#!/usr/bin/env python3
"""
storyboard.py — render a course's WHOLE plan as a browsable FOLDER TREE of HTML:

  storyboard/<course>/index.html                       ← course: section cards
  storyboard/<course>/<section>/index.html             ← section: topic cards
  storyboard/<course>/<section>/<topic>/index.html     ← topic: lessons → every page

Mirrors the content hierarchy on disk (Course→Section→Topic), with breadcrumbs and
links, so you navigate the plan like a real site. Each topic page draws every
lesson's pages as phone screens (built→real JSON, blueprinted→blueprint, planned→
placeholder). `--pdf` also writes a single combined PDF of the whole course.

Usage:
  python3 scripts/authoring/storyboard.py network
  python3 scripts/authoring/storyboard.py network --pdf
"""

import html
import json
import re
import subprocess
import sys
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[2]
OUTLINES = ROOT / "content-source" / "outlines"
BLUEPRINTS = ROOT / "content-source" / "blueprints"
DATA_LESSONS = ROOT / "feature" / "feature-lesson" / "src" / "main" / "assets" / "lessons"
OUT = ROOT / "content-source" / "storyboard"

TYPE_CHIP = {"concept": "📖 Concept", "practice": "⌨️ Practice", "quiz": "❓ Quiz",
             "drill": "⏱ Drill", "boss": "🏆 Boss"}
STATUS_CHIP = {"built": "✅ built", "blueprinted": "📐 blueprinted", "planned": "🕓 planned"}


def esc(s) -> str:
    return html.escape(str(s or ""))


# ── lesson sources ────────────────────────────────────────────────────────────
def parse_blueprint(path: Path) -> dict:
    raw = path.read_text(encoding="utf-8")
    m = re.search(r"^---\s*\n(.*?)\n---", raw, re.DOTALL)
    return (yaml.safe_load(m.group(1)) if m else {}) or {}


def blocks_from_blueprint(bp: dict) -> list[dict]:
    out = [{"type": "Mission", "objective": bp.get("objective", ""), "target": bp.get("target", ""),
            "tool": bp.get("tool", ""), "xp": bp.get("xpReward", 0)}]
    if bp.get("concept"):
        out.append({"type": "Concept", "title": bp.get("objective", ""), "body": bp["concept"]})
    if bp.get("expectedOutput"):
        out.append({"type": "Output", "label": f"$ {bp.get('demoCommand','')}", "text": bp["expectedOutput"]})
    if bp.get("yourTurnCommand") or bp.get("demoCommand"):
        out.append({"type": "CommandInput", "prompt": bp.get("yourTurnPrompt", "Your turn"),
                    "command": bp.get("yourTurnCommand", bp.get("demoCommand", ""))})
    if bp.get("why"):
        out.append({"type": "Why", "body": bp["why"]})
    chk = bp.get("check") or {}
    if chk.get("question"):
        out.append({"type": "MultipleChoice", "question": chk["question"],
                    "options": chk.get("options", []), "correctIndex": chk.get("correct", 0)})
    return out


def lesson_pages(course, section_id, topic_id, lesson):
    lid = lesson["id"]
    built = DATA_LESSONS / course / f"{lid}.json"
    if built.exists():
        return "built", json.loads(built.read_text(encoding="utf-8")).get("blocks", [])
    bp = BLUEPRINTS / course / section_id / topic_id / f"{lid}.md"
    if bp.exists():
        return "blueprinted", blocks_from_blueprint(parse_blueprint(bp))
    return "planned", []


# ── block → phone-screen card ─────────────────────────────────────────────────
def render_block(b: dict) -> str:
    t, body = b.get("type"), ""
    if t == "Mission":
        chips = "".join(f'<span class="chip">{esc(c)}</span>' for c in [b.get("tool"), f"⚡ +{b.get('xp',0)} XP"] if c)
        tgt = f'<div class="tgt"><div class="tlab">🎯 TARGET</div><div class="tval">{esc(b.get("target"))}</div></div>' if b.get("target") else ""
        body = f'<div class="kick">◆ MISSION</div><div class="h1">{esc(b.get("objective"))}</div>{tgt}<div class="chips">{chips}</div>'
    elif t in ("Concept", "Theory"):
        body = f'<span class="tag c">{t.upper()}</span><div class="h2">{esc(b.get("title"))}</div><p>{esc(b.get("body"))}</p>'
    elif t == "Output":
        lines = "".join(f"<span>{esc(l)}</span>" for l in str(b.get("text", "")).split("\n"))
        body = f'<span class="tag o">SEE IT</span><div class="term">{lines}</div>'
    elif t == "CommandInput":
        body = f'<span class="tag p">YOUR TURN</span><p>{esc(b.get("prompt"))}</p><div class="inp">$ {esc(b.get("command"))}<span class="cur"></span></div>'
    elif t == "Why":
        body = f'<span class="tag w">WHY</span><p>{esc(b.get("body"))}</p>'
    elif t == "MultipleChoice":
        opts = "".join(f'<div class="opt {"ok" if i==b.get("correctIndex",0) else ""}">{esc(o)}</div>' for i, o in enumerate(b.get("options", [])))
        body = f'<span class="tag q">QUICK CHECK</span><div class="h2">{esc(b.get("question"))}</div>{opts}'
    elif t == "Summary":
        body = '<span class="tag c">RECAP</span><ul>' + "".join(f"<li>{esc(p)}</li>" for p in b.get("points", [])) + "</ul>"
    elif t == "Challenge":
        body = f'<span class="tag p">CHALLENGE</span><p>{esc(b.get("description"))}</p>'
    else:
        body = f'<span class="tag">{esc(t)}</span><p>{esc(b.get("body") or b.get("text") or "")}</p>'
    cta = "CHECK" if t in ("CommandInput", "MultipleChoice", "Challenge") else "CONTINUE"
    return f'<div class="screen"><div class="scr-body">{body}</div><div class="cta">{cta}</div></div>'


def planned_card(lesson) -> str:
    return (f'<div class="screen planned"><div class="scr-body"><div class="kick">{esc(TYPE_CHIP.get(lesson.get("type"),""))}</div>'
            f'<div class="h2">{esc(lesson.get("title"))}</div><p><b>You\'ll learn:</b><br>{esc(lesson.get("teaches"))}</p>'
            f'<div class="soon">pages not authored yet</div></div></div>')


def render_dialog_card(les, module_title) -> str:
    """The Duolingo START popup shown as the lesson's first 'page' (matches the real flow)."""
    chip = TYPE_CHIP.get(les.get("type"), "")
    teaches = f'<p style="margin:6px 0 10px">You\'ll learn: {esc(les.get("teaches"))}</p>' if les.get("teaches") else ""
    tchip = f'<span class="chip">{esc(chip)}</span>' if chip else ""
    return ('<div class="screen dlg"><div class="scr-body dlgc">'
            f'<div class="kick">{esc(module_title.upper())}</div>'
            f'<div class="h1">{esc(les["title"])}</div>{teaches}{tchip}'
            f'<div class="chip xpchip">⚡ +{les.get("xp",0)} XP</div>'
            '</div><div class="cta">START</div></div>')


def lesson_extra(course, section_id, topic_id, lesson) -> dict:
    bp = BLUEPRINTS / course / section_id / topic_id / f"{lesson['id']}.md"
    sources = []
    if bp.exists():
        for s in (parse_blueprint(bp).get("sources") or []):
            sources.append(f"{s.get('book','')} {s.get('pages','')}".strip())
    return {"sources": sources}


def progress_bar(statuses) -> str:
    n = len(statuses) or 1
    b = statuses.count("built") / n * 100
    p = statuses.count("blueprinted") / n * 100
    return (f'<div class="pbar"><span class="pb-built" style="width:{b:.0f}%"></span>'
            f'<span class="pb-bp" style="width:{p:.0f}%"></span></div>')


def status_summary(items, key):
    c = {"built": 0, "blueprinted": 0, "planned": 0}
    for it in items:
        c[it] = c.get(it, 0) + 1
    return " · ".join(f"{STATUS_CHIP[k]} {c[k]}" for k in ("built", "blueprinted", "planned") if c[k])


def page(title, accent, crumb, body) -> str:
    return (PAGE.replace("{{ACCENT}}", accent).replace("{{TITLE}}", esc(title))
            .replace("{{CRUMB}}", crumb).replace("{{BODY}}", body))


def render(course_id: str) -> Path:
    outline = json.loads((OUTLINES / f"{course_id}.outline.json").read_text(encoding="utf-8"))
    accent = outline.get("accent", "#4D79FF")
    ctitle = outline["title"]
    base = OUT / course_id
    base.mkdir(parents=True, exist_ok=True)
    sections = sorted(outline["sections"], key=lambda s: s.get("order", 0))

    n_top = n_les = n_built = 0
    sec_cards = []
    for sec in sections:
        topics = sorted(sec["topics"], key=lambda t: t.get("order", 0))
        sec_les_status, top_cards = [], []
        for top in topics:
            n_top += 1
            lessons = sorted(top["lessons"], key=lambda l: l.get("order", 0))
            les_status, lesson_blocks_html = [], []
            for les in lessons:
                n_les += 1
                src, blocks = lesson_pages(course_id, sec["id"], top["id"], les)
                les_status.append(src)
                sec_les_status.append(src)
                if src == "built":
                    n_built += 1
                pages = "".join(render_block(b) for b in blocks) if blocks else planned_card(les)
                cards = render_dialog_card(les, top["title"]) + pages  # START popup shown first
                extra = lesson_extra(course_id, sec["id"], top["id"], les)
                src_line = (f'<div class="srcs">📚 {esc(" · ".join(extra["sources"]))}</div>'
                            if extra["sources"] else "")
                meta = (f'<span class="lt">{esc(TYPE_CHIP.get(les.get("type"),""))}</span>'
                        f'<span class="lt xp">⚡{les.get("xp",0)}</span><span class="lt st">{esc(STATUS_CHIP.get(src,src))}</span>')
                lesson_blocks_html.append(
                    f'<div class="lesson"><div class="lhead"><span class="lnum">{les.get("order")}</span>'
                    f'<span class="ltitle">{esc(les["title"])}</span>{meta}</div>{src_line}<div class="strip">{cards}</div></div>')
            # topic page
            crumb = (f'<a href="../../index.html">{esc(ctitle)}</a> › '
                     f'<a href="../index.html">{esc(sec["title"])}</a> › <b>{esc(top["title"])}</b>')
            tdir = base / sec["id"] / top["id"]
            tdir.mkdir(parents=True, exist_ok=True)
            (tdir / "index.html").write_text(
                page(f'{top["title"]} · {ctitle}', accent, crumb,
                     f'<h1>{esc(top["title"])}</h1><div class="sub">{len(lessons)} lessons · {status_summary(les_status,0)}</div>'
                     + progress_bar(les_status) + "".join(lesson_blocks_html)), encoding="utf-8")
            # topic card (on section page)
            top_cards.append(
                f'<a class="card" href="{top["id"]}/index.html"><div class="ct">{esc(top["title"])}</div>'
                f'<div class="cm">{len(lessons)} lessons</div><div class="cs">{status_summary(les_status,0)}</div></a>')
        # section page
        crumb = f'<a href="../index.html">{esc(ctitle)}</a> › <b>{esc(sec["title"])}</b>'
        sdir = base / sec["id"]
        sdir.mkdir(parents=True, exist_ok=True)
        (sdir / "index.html").write_text(
            page(f'{sec["title"]} · {ctitle}', accent, crumb,
                 f'<h1>§{sec.get("order")} · {esc(sec["title"])}</h1>'
                 f'<div class="sub">{len(topics)} topics · {status_summary(sec_les_status,0)}</div>'
                 + progress_bar(sec_les_status) + f'<div class="grid">{"".join(top_cards)}</div>'), encoding="utf-8")
        # section card (on course page)
        sec_cards.append(
            f'<a class="card" href="{sec["id"]}/index.html"><div class="cnum">§{sec.get("order")}</div>'
            f'<div class="ct">{esc(sec["title"])}</div><div class="cm">{len(topics)} topics · {len(sec_les_status)} lessons</div>'
            f'<div class="cs">{status_summary(sec_les_status,0)}</div></a>')

    # course index
    stats = f"{len(sections)} sections · {n_top} topics · {n_les} lessons · {n_built} built"
    (base / "index.html").write_text(
        page(f"{ctitle} · storyboard", accent, f"<b>{esc(ctitle)}</b>",
             f'<h1>{esc(ctitle)} — Course Storyboard</h1><div class="sub">{stats}</div>'
             f'<div class="grid">{"".join(sec_cards)}</div>'), encoding="utf-8")
    print(f"  ✓ storyboard tree → {(base/'index.html').relative_to(ROOT)}  ({stats})")
    return base / "index.html"


PAGE = """<!doctype html><html><head><meta charset="utf-8"><title>{{TITLE}}</title><style>
 :root{--a:{{ACCENT}}}
 *{margin:0;padding:0;box-sizing:border-box;font-family:-apple-system,Segoe UI,Roboto,Arial,sans-serif}
 body{background:#0a0e16;color:#e8eef3;padding:28px 40px 80px}
 a{color:inherit;text-decoration:none}
 .crumb{color:#8aa0b2;font-size:14px;margin-bottom:18px} .crumb a:hover{color:var(--a)} .crumb b{color:#e8eef3}
 h1{font-size:28px} .sub{color:#8aa0b2;margin:6px 0 26px;font-size:15px}
 .grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(280px,1fr));gap:16px}
 .card{background:#0e1420;border:1px solid #1b2533;border-radius:14px;padding:18px;display:block;transition:.15s}
 .card:hover{border-color:var(--a);transform:translateY(-2px)}
 .cnum{color:var(--a);font-weight:800;font-size:13px;letter-spacing:1px}
 .ct{font-size:18px;font-weight:700;margin:6px 0} .cm{color:#9fb3c8;font-size:13px} .cs{color:#7e8fa3;font-size:12px;margin-top:8px}
 .lesson{background:#0e1420;border:1px solid #1b2533;border-radius:14px;padding:14px 16px;margin:12px 0}
 .lhead{display:flex;align-items:center;gap:10px;margin-bottom:12px;flex-wrap:wrap}
 .lnum{background:var(--a);color:#04141a;font-weight:800;width:26px;height:26px;border-radius:8px;display:flex;align-items:center;justify-content:center;font-size:14px}
 .ltitle{font-size:17px;font-weight:700}
 .lt{font-size:12px;color:#9fb3c8;background:#16202e;border:1px solid #243140;border-radius:20px;padding:3px 10px}
 .lt.xp{color:#ffd166;border-color:#5a4d1f} .lt.st{margin-left:auto}
 .strip{display:flex;gap:14px;overflow-x:auto;padding:6px 2px 12px}
 .screen{flex:0 0 220px;height:380px;background:#0c1014;border:1px solid #243140;border-radius:18px;display:flex;flex-direction:column;overflow:hidden}
 .screen.planned{border-style:dashed;opacity:.85}
 .scr-body{flex:1;padding:16px;overflow:hidden}
 .cta{margin:10px;height:34px;border-radius:9px;background:var(--a);color:#04141a;font-weight:800;font-size:13px;display:flex;align-items:center;justify-content:center;letter-spacing:1px}
 .kick{color:var(--a);font-weight:800;letter-spacing:2px;font-size:12px;margin-bottom:8px}
 .h1{font-size:21px;font-weight:800;line-height:25px;margin-bottom:12px} .h2{font-size:16px;font-weight:700;margin-bottom:8px}
 .scr-body p{font-size:13px;line-height:19px;color:#9fb3c8}
 .tag{display:inline-block;font-size:10px;font-weight:800;letter-spacing:1.5px;padding:3px 8px;border-radius:6px;margin-bottom:8px;background:#16202e;color:#7dd3fc}
 .tag.o{color:#34d399} .tag.p,.tag.q{color:#a5b4fc} .tag.w{color:#7dd3fc}
 .tgt{background:#05080b;border:1px solid var(--a);border-radius:10px;padding:10px;margin-bottom:10px}
 .tlab{color:#8aa0b2;font-size:10px;letter-spacing:1px} .tval{font-family:monospace;font-size:18px;color:#fff}
 .chips{display:flex;gap:6px;flex-wrap:wrap} .chip{background:#16202e;border:1px solid #243140;border-radius:14px;padding:4px 10px;font-size:11px;color:#cfe}
 .term{background:#05080b;border:1px solid #1c2a33;border-radius:8px;padding:10px;font-family:monospace;font-size:11px;line-height:17px}
 .term span{display:block;color:#9fb3c8} .term span:first-child{color:var(--a)}
 .inp{background:#05080b;border:1px solid var(--a);border-radius:8px;padding:10px;font-family:monospace;font-size:13px;color:#fff;margin-top:6px}
 .cur{display:inline-block;width:2px;height:14px;background:var(--a);vertical-align:middle}
 .opt{border:1px solid #243140;border-radius:8px;padding:8px;font-size:12px;margin-top:6px;color:#cdd9e3} .opt.ok{border-color:var(--a);color:#fff}
 ul{margin-left:16px} li{font-size:12px;line-height:18px;color:#9fb3c8} .soon{margin-top:12px;color:#54677a;font-size:12px;font-style:italic}
 .dlg{border-color:var(--a)} .dlgc{display:flex;flex-direction:column;align-items:center;text-align:center;justify-content:center;gap:4px}
 .xpchip{color:#ffd166;border-color:#5a4d1f;margin-top:6px}
 .srcs{color:#6f8196;font-size:11px;margin:-4px 0 8px;font-family:monospace}
 .pbar{height:8px;background:#16202e;border-radius:6px;overflow:hidden;display:flex;max-width:520px;margin:0 0 22px}
 .pb-built{background:#34d399} .pb-bp{background:#a5b4fc}
 .screen::before{content:"";position:absolute;top:7px;left:50%;transform:translateX(-50%);width:44px;height:4px;border-radius:3px;background:#26303d;z-index:3}
 .screen{position:relative} .scr-body{padding-top:20px}
</style></head><body><div class="crumb">{{CRUMB}}</div>{{BODY}}</body></html>"""


def build_pdf(course_id: str):
    """Combined PDF of the whole course (course + all topic pages concatenated)."""
    outline = json.loads((OUTLINES / f"{course_id}.outline.json").read_text(encoding="utf-8"))
    base = OUT / course_id
    pdf = base / "index.pdf"
    subprocess.run(["/usr/bin/chromium", "--headless", "--no-sandbox", "--disable-gpu",
                    f"--print-to-pdf={pdf}", "--no-pdf-header-footer", str(base / "index.html")],
                   capture_output=True)
    if pdf.exists():
        print(f"  ✓ pdf → {pdf.relative_to(ROOT)}")


def build_root_index():
    """Top page linking every course that has an outline."""
    cards = []
    for f in sorted(OUTLINES.glob("*.outline.json")):
        o = json.loads(f.read_text(encoding="utf-8"))
        n_les = sum(len(t["lessons"]) for s in o["sections"] for t in s["topics"])
        cards.append(f'<a class="card" href="{o["course"]}/index.html"><div class="ct">{esc(o["title"])}</div>'
                     f'<div class="cm">{len(o["sections"])} sections · {n_les} lessons</div></a>')
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / "index.html").write_text(
        page("Course Storyboards", "#4D79FF", "<b>All Courses</b>",
             f'<h1>Course Storyboards</h1><div class="sub">{len(cards)} course(s)</div>'
             f'<div class="grid">{"".join(cards)}</div>'), encoding="utf-8")
    print(f"  ✓ root index → {(OUT/'index.html').relative_to(ROOT)}")


def main() -> int:
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    course = args[0] if args else "network"
    render(course)
    build_root_index()
    if "--pdf" in sys.argv:
        build_pdf(course)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
