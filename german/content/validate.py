#!/usr/bin/env python3
"""Validates one or more course content files. Usage: validate.py file [file...]"""
import re, sys

PERSIAN = re.compile(r'[؀-ۿ]')
LATIN = re.compile(r"[A-Za-zÀ-ÿŒœ]")
FORBID_FR = set('.,?!;:«»"“”…()[]{}/\\’‘`„‚')
LEVELS = {"A1", "A2", "B1"}

def main(paths):
    errors, warns = [], []
    units = {}
    all_w, all_p = {}, {}
    cur_unit = None
    cur_day = None
    day_stats = {}
    for path in paths:
        with open(path, encoding="utf-8") as f:
            lines = f.read().split("\n")
        for ln, raw in enumerate(lines, 1):
            line = raw.rstrip("\r")
            if not line.strip():
                continue
            where = f"{path}:{ln}"
            parts = line.split("|")
            tag = parts[0]
            if tag == "@unit":
                if len(parts) != 6:
                    errors.append(f"{where}: @unit needs 6 fields"); continue
                try:
                    n = int(parts[1])
                except ValueError:
                    errors.append(f"{where}: unit number not int"); continue
                if parts[5] not in LEVELS:
                    errors.append(f"{where}: level must be A1/A2/B1")
                if not PERSIAN.search(parts[2]) or not PERSIAN.search(parts[3]):
                    errors.append(f"{where}: title/subtitle must be Persian")
                if not parts[4].strip():
                    errors.append(f"{where}: missing emoji")
                cur_unit = n
                units[n] = {"days": 0, "fa_w": {}, "fa_p": {}}
                cur_day = None
            elif tag == "@day":
                if cur_unit is None:
                    errors.append(f"{where}: @day before @unit"); continue
                if len(parts) != 2 or not PERSIAN.search(parts[1]):
                    errors.append(f"{where}: @day needs a Persian title")
                units[cur_unit]["days"] += 1
                cur_day = (cur_unit, units[cur_unit]["days"])
                day_stats[cur_day] = {"W": 0, "P": 0, "N": 0}
            elif tag in ("N", "W", "P"):
                if cur_day is None:
                    errors.append(f"{where}: {tag} line outside a day"); continue
                if tag == "N":
                    if len(parts) != 2: errors.append(f"{where}: N needs exactly 1 field"); continue
                    t = parts[1].strip()
                    if not (15 <= len(t) <= 320): errors.append(f"{where}: note length {len(t)} out of range")
                    if not PERSIAN.search(t): errors.append(f"{where}: note must be Persian")
                    day_stats[cur_day]["N"] += 1
                    continue
                if len(parts) != 3:
                    errors.append(f"{where}: {tag} needs exactly 2 fields (fr|fa)"); continue
                fr, fa = parts[1].strip(), parts[2].strip()
                if not LATIN.search(fr): errors.append(f"{where}: French part has no latin letters")
                if not PERSIAN.search(fa): errors.append(f"{where}: Persian part has no Persian letters")
                if len(fa) > 90: errors.append(f"{where}: Persian text too long")
                if "  " in fr or fr != parts[1]: errors.append(f"{where}: stray/double spaces in French")
                if "’" in fr: errors.append(f"{where}: curly apostrophe, use '")
                if "ß" in fr: errors.append(f"{where}: use ss instead of ß (Swiss spelling)")
                if "|" in fa or fa.count("  "): errors.append(f"{where}: bad Persian field")
                key = fr
                if tag == "P":
                    bad = [c for c in fr if c in FORBID_FR]
                    if bad: errors.append(f"{where}: forbidden punctuation {bad} in phrase")
                    if len(fr.split(" ")) < 2: errors.append(f"{where}: phrase should have at least 2 words")
                    if len(fr.split(" ")) > 13: errors.append(f"{where}: phrase too long")
                    if fr[0].islower() and not fr[0] in "àâäçéèêëîïôöùûüÿ": warns.append(f"{where}: phrase starts lowercase")
                    if key in all_p: errors.append(f"{where}: duplicate phrase (also {all_p[key]})")
                    all_p[key] = where
                    if fa in units[cur_unit]["fa_p"]: errors.append(f"{where}: Persian phrase duplicated in unit ({units[cur_unit]['fa_p'][fa]})")
                    units[cur_unit]["fa_p"][fa] = where
                    day_stats[cur_day]["P"] += 1
                else:
                    bad = [c for c in fr if c in FORBID_FR]
                    if bad: errors.append(f"{where}: forbidden punctuation {bad} in word")
                    if key in all_w: errors.append(f"{where}: duplicate word (also {all_w[key]})")
                    all_w[key] = where
                    if fa in units[cur_unit]["fa_w"]: errors.append(f"{where}: Persian meaning duplicated in unit ({units[cur_unit]['fa_w'][fa]})")
                    units[cur_unit]["fa_w"][fa] = where
                    day_stats[cur_day]["W"] += 1
            else:
                errors.append(f"{where}: unknown line type '{tag[:20]}'")
    for (u, d), s in sorted(day_stats.items()):
        if not (6 <= s["W"] <= 8): errors.append(f"unit {u} day {d}: {s['W']} words (need 6-8)")
        if not (2 <= s["P"] <= 4): errors.append(f"unit {u} day {d}: {s['P']} phrases (need 2-4)")
        if s["N"] != 1: errors.append(f"unit {u} day {d}: needs exactly one N line (has {s['N']})")
    for u, info in sorted(units.items()):
        if info["days"] != 9: errors.append(f"unit {u}: has {info['days']} days (need 9)")
    nd = sum(i["days"] for i in units.values())
    print(f"units={sorted(units)} days={nd} words={len(all_w)} phrases={len(all_p)}")
    for w in warns[:20]: print("WARN", w)
    for e in errors[:80]: print("ERROR", e)
    if len(errors) > 80: print(f"... and {len(errors)-80} more errors")
    print("OK" if not errors else f"{len(errors)} error(s)")
    return 1 if errors else 0

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print(__doc__); sys.exit(2)
    sys.exit(main(sys.argv[1:]))
