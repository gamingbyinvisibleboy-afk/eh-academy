#!/usr/bin/env python3
"""
check_id_contract.py — enforce the locked ID contract on every build.

One job: every ID in master-book/id_contract.lock.json must still exist in
generated-portal/registry_export.json. A missing ID means something was
renamed or deleted — that breaks the permanent contract → exit 1.

New (not-yet-locked) IDs are fine; lock them with lock_ids.py.

Usage:
  python3 tools/portal-generator/book/check_id_contract.py
"""

import sys
import json
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
from common import ROOT

EXPORT = ROOT / 'generated-portal' / 'registry_export.json'
LOCK = ROOT / 'master-book' / 'id_contract.lock.json'


def main():
    if not LOCK.exists():
        print('  (no ID contract yet — nothing to enforce)')
        return
    lock = json.loads(LOCK.read_text(encoding='utf-8'))
    current = {e['id'] for e in
               json.loads(EXPORT.read_text(encoding='utf-8'))['entries']}

    missing = sorted(set(lock['ids']) - current)
    unlocked = len(current - set(lock['ids']))

    if missing:
        print(f'  ✗ ID CONTRACT VIOLATION — {len(missing)} locked IDs missing '
              f'from the registry (locked IDs are permanent):')
        for i in missing[:20]:
            print(f'      {i}')
        if len(missing) > 20:
            print(f'      … and {len(missing) - 20} more')
        print('  Restore the objects (or their IDs). Renaming a locked ID is '
              'never allowed.')
        sys.exit(1)

    msg = f'  ✓ ID contract honoured — all {len(lock["ids"])} locked IDs present'
    if unlocked:
        msg += f' ({unlocked} new unlocked IDs — run lock_ids.py to extend the contract)'
    print(msg)


if __name__ == '__main__':
    main()
