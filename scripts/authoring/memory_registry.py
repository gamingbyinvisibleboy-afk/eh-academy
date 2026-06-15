#!/usr/bin/env python3
"""memory_registry.py — verify the project memory registry (zero loss, zero missing).

The memory equivalent of check_id_contract.py + check_edges.py. Reads
memory/registry.json + registry.lock.json, scans memory/nodes/, and checks:

  missing file       registry lists a file not on disk            -> FAIL
  orphan file        a nodes/*.md not in the registry             -> FAIL
  lost ID            a locked MEM.* vanished from the registry    -> FAIL
  dup ID             same MEM.* registered twice                  -> FAIL
  dead link          links[] -> unknown MEM ID                    -> FAIL
  un-memoried feature  feature/feature-* (or course) no node covers -> WARN
  oversize node      node over the line cap                       -> WARN

--check  : report (default). --strict : exit 1 on any FAIL (CI gate).
"""
import argparse, json, os, re, sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
MEM = os.path.join(ROOT, "memory")
REG = os.path.join(MEM, "registry.json")
LOCK = os.path.join(MEM, "registry.lock.json")
NODES = os.path.join(MEM, "nodes")
HUB = os.path.join(MEM, "PROJECT_MEMORY.md")
LOGDIR = os.path.join(MEM, "log")
LINE_CAP = 200   # warn over this many lines per node
HUB_CAP = 700    # warn if the hub itself grows past this (it should stay bounded)
LOG_CAP = 1500   # warn if a month's log file should be rolled to log/archive/


def frontmatter_field(path, field):
    """Read a top-level field (e.g. id:, updated:) from a node's YAML frontmatter."""
    try:
        with open(path) as f:
            if f.readline().strip() != "---":
                return None
            for line in f:
                if line.strip() == "---":
                    return None
                m = re.match(rf"\s*{field}:\s*(\S+)", line)
                if m:
                    return m.group(1)
    except OSError:
        return None
    return None


def frontmatter_id(path):
    return frontmatter_field(path, "id")

RED, GRN, YEL, DIM, RST = "\033[31m", "\033[32m", "\033[33m", "\033[2m", "\033[0m"


def load(path):
    with open(path) as f:
        return json.load(f)


def docs_audit(nodes):
    """List guidance docs (.md/.pdf) and whether a node's covers reaches them."""
    SKIP = ("/generated-portal/", "/delivery/", "/build/", "/.gradle/", "/.git/",
            "/.venv/", "/assets/lessons/", "/preview/", "/master-book/",
            "/pdf/",  # source reference books (registered via library.json / BOOK.*)
            "/memory/nodes/", "/memory/log/", "/memory/archive/",
            "/content-source/text/", "/content-source/pdf/", "/content-source/toc/",
            "/content-source/blueprints/", "/content-source/library/")
    covers = []
    for n in nodes:
        for c in n.get("covers", []):
            covers.append((c.rstrip("/"), n["id"]))
    docs = []
    for dp, _, fns in os.walk(ROOT):
        rp = dp[len(ROOT) + 1:]
        full = "/" + rp + "/"
        if any(s in full for s in SKIP):
            continue
        for fn in fns:
            if fn.lower().endswith((".md", ".pdf", ".rst")):
                docs.append(os.path.join(rp, fn))
    def owner(rel):
        for cov, nid in covers:
            if rel == cov or rel.startswith(cov + "/") or rel.split("/")[0] == cov:
                return nid
        return None
    covered, orphan = {}, []
    for d in sorted(docs):
        o = owner(d)
        (covered.setdefault(o, []) if o else orphan).append(d) if o else orphan.append(d)
    print(f"docs audit — {len(docs)} guidance doc(s)")
    for nid in sorted(k for k in covered if k):
        print(f"  \033[32mOK\033[0m {nid}: {len(covered[nid])} doc(s)")
    if orphan:
        print(f"  \033[33mWARN\033[0m {len(orphan)} doc(s) NOT covered by any node — add a node or list in MEM.SYSTEM.DOCS:")
        for d in orphan[:40]:
            print(f"        {d}")
    else:
        print("  \033[32mOK\033[0m every guidance doc is covered by a node.")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true", help="report only (default)")
    ap.add_argument("--strict", action="store_true", help="exit 1 on any error")
    ap.add_argument("--suggest", action="store_true",
                    help="print ready-to-run new_memory.py commands for un-memoried features")
    ap.add_argument("--graph", action="store_true",
                    help="print the node link graph (and flag one-way links)")
    ap.add_argument("--docs", action="store_true",
                    help="audit guidance docs (.md/.pdf): which clusters a node covers vs not")
    args = ap.parse_args()

    fails, warns = [], []

    reg = load(REG)
    nodes = reg.get("nodes", [])

    if args.docs:
        docs_audit(nodes)
        return
    ids = [n["id"] for n in nodes]
    idset = set(ids)

    # dup IDs
    seen = set()
    for i in ids:
        if i in seen:
            fails.append(f"duplicate registered ID: {i}")
        seen.add(i)

    # missing files + frontmatter id must match the registry id
    registered_files = set()
    for n in nodes:
        fp = os.path.join(MEM, n["file"])
        registered_files.add(os.path.abspath(fp))
        if not os.path.isfile(fp):
            fails.append(f"missing file for {n['id']}: {n['file']}")
            continue
        fid = frontmatter_id(fp)
        if fid and fid != n["id"]:
            fails.append(f"frontmatter id mismatch in {n['file']}: file says {fid}, registry says {n['id']}")
        # #1 covers-path-exists: a node that points at deleted/renamed code has rotted
        for cov in n.get("covers", []):
            if not os.path.exists(os.path.join(ROOT, cov)):
                warns.append(f"{n['id']} covers a missing path: {cov} (renamed/deleted? update the node)")

    # orphan node files (anything in nodes/ except the template)
    if os.path.isdir(NODES):
        for fn in os.listdir(NODES):
            if not fn.endswith(".md") or fn.startswith("_"):
                continue
            ap_ = os.path.abspath(os.path.join(NODES, fn))
            if ap_ not in registered_files:
                fails.append(f"orphan node file (not in registry): nodes/{fn}")

    # lost locked IDs
    if os.path.isfile(LOCK):
        locked = load(LOCK).get("locked", [])
        for lid in locked:
            if lid not in idset:
                fails.append(f"LOST locked ID (was permanent): {lid}")

    # dead links
    for n in nodes:
        for link in n.get("links", []):
            if link not in idset:
                fails.append(f"{n['id']} has a dead link -> {link} (no such node)")

    # oversize nodes
    for n in nodes:
        fp = os.path.join(MEM, n["file"])
        if os.path.isfile(fp):
            with open(fp) as f:
                ln = sum(1 for _ in f)
            if ln > LINE_CAP:
                warns.append(f"{n['id']} is {ln} lines (>{LINE_CAP}) — consider splitting")

    # un-memoried modules (the Core Rule enforcement) — feature/* AND core/*
    covered = " ".join(c for n in nodes for c in n.get("covers", []))
    feat_dir = os.path.join(ROOT, "feature")
    unmemoried = []
    if os.path.isdir(feat_dir):
        for fn in sorted(os.listdir(feat_dir)):
            if fn.startswith("feature-") and os.path.isdir(os.path.join(feat_dir, fn)):
                if f"feature/{fn}" not in covered:
                    unmemoried.append(fn)
                    warns.append(f"un-memoried feature: feature/{fn} (no node covers it — run new_memory.py)")
    core_dir = os.path.join(ROOT, "core")
    if os.path.isdir(core_dir):
        for cn in sorted(os.listdir(core_dir)):
            if cn.startswith("core-") and os.path.isdir(os.path.join(core_dir, cn)):
                if f"core/{cn}" not in covered:
                    warns.append(f"un-memoried core module: core/{cn} (no node covers it — run new_memory.py)")

    # #2 un-memoried courses: every *_course.json must be covered by some node
    import glob
    for cj in glob.glob(os.path.join(feat_dir, "*", "src", "main", "assets", "*_course.json")):
        rel = os.path.relpath(cj, ROOT)
        feat = rel.split(os.sep)[1]  # feature/<feat>/...
        if f"feature/{feat}" not in covered:
            warns.append(f"un-memoried course content: {rel} (no node covers feature/{feat})")

    # node staleness: work marked done on a node AFTER its node's last `updated:` date
    state_path = os.path.join(MEM, "state.json")
    if os.path.isfile(state_path):
        try:
            work = json.load(open(state_path)).get("items", [])
        except Exception:
            work = []
        node_by_id = {n["id"]: n for n in nodes}
        for n in nodes:
            nup = frontmatter_field(os.path.join(MEM, n["file"]), "updated")
            if not nup:
                continue
            for w in work:
                if (w.get("node") == n["id"] and w.get("state") == "done"
                        and w.get("updated", "") > nup):
                    warns.append(f"{n['id']} may be STALE — work '{w['id']}' marked done {w['updated']} "
                                 f"but the node was last updated {nup}. Review/refresh the node.")
                    break

    # the hub + logs must stay bounded
    if os.path.isfile(HUB):
        hl = sum(1 for _ in open(HUB))
        if hl > HUB_CAP:
            warns.append(f"hub PROJECT_MEMORY.md is {hl} lines (>{HUB_CAP}) — move detail into a node, keep the hub a switchboard")
    if os.path.isdir(LOGDIR):
        for fn in sorted(os.listdir(LOGDIR)):
            if fn.endswith(".md"):
                ll = sum(1 for _ in open(os.path.join(LOGDIR, fn)))
                if ll > LOG_CAP:
                    warns.append(f"log/{fn} is {ll} lines (>{LOG_CAP}) — roll it into log/archive/")

    # --suggest: print the exact commands to fix the Core-Rule gaps
    if args.suggest:
        if unmemoried:
            print(f"{DIM}# suggested: give each un-memoried feature its own node{RST}")
            for fn in unmemoried:
                name = fn.replace("feature-", "").upper().replace("-", "_")
                print(f'python3 scripts/authoring/new_memory.py "{fn.replace("feature-","").title()}" '
                      f'--type feature --name {name} --covers feature/{fn}')
        else:
            print("# no un-memoried features — every feature has a node.")
        return

    # --graph: print the link net + flag one-way links (#5)
    if args.graph:
        backlinks = {i: set() for i in idset}
        for n in nodes:
            for l in n.get("links", []):
                if l in backlinks:
                    backlinks[l].add(n["id"])
        for n in sorted(nodes, key=lambda x: x["id"]):
            outs = n.get("links", [])
            print(f"{n['id']}")
            for l in outs:
                back = " ↔" if n["id"] in [x for x in nodes if x["id"] == l for x in x.get("links", [])] else " →"
                print(f"   {back} {l}")
            if backlinks[n["id"]]:
                print(f"   ⟵ referenced by: {', '.join(sorted(backlinks[n['id']]))}")
        # one-way summary
        oneway = sum(1 for n in nodes for l in n.get("links", [])
                     if l in idset and n["id"] not in next((m.get("links", []) for m in nodes if m["id"] == l), []))
        print(f"\n{DIM}{oneway} one-way link(s) (target doesn't link back — fine if intentional){RST}")
        return

    # report
    print(f"{DIM}memory registry: {len(nodes)} nodes, {len(load(LOCK).get('locked', []))} locked{RST}")
    for w in warns:
        print(f"  {YEL}WARN{RST} {w}")
    for e in fails:
        print(f"  {RED}FAIL{RST} {e}")

    if not fails:
        print(f"  {GRN}OK{RST} memory registry intact — 0 missing / 0 orphan / 0 dead links / 0 lost IDs"
              f"  ({len(warns)} warn)")
    else:
        print(f"  {RED}{len(fails)} error(s){RST}")
        if args.strict:
            sys.exit(1)


if __name__ == "__main__":
    main()
