"""Recompute aggregate metrics from anonymized results. No model calls."""
import csv
import json
from pathlib import Path
from statistics import mean

folder = Path(__file__).resolve().parent
cases = [json.loads(s) for s in (folder / "retrieval.jsonl").read_text().splitlines()]
assert len({q["id"] for q in cases}) == len(cases) == 164

print("mode  Hit@1  Hit@5  all@5")
for mode in "ABCD":
    first = hit = complete = 0
    for case in cases:
        docs = case[mode][:5]
        groups = [set(ids) for ids in case["required"]]
        assert groups and all(groups)
        found = [bool(g.intersection(docs)) for g in groups]
        first += any(g.intersection(docs[:1]) for g in groups)
        hit += any(found)
        complete += all(found)
    print(mode, first, hit, complete)

with (folder / "scores.csv").open(newline="") as f:
    scores = list(csv.DictReader(f))
pairs = {(r["id"], r["mode"]): r for r in scores}
ids = sorted({r["id"] for r in scores})
assert len(ids) == 60 and len(scores) == len(pairs) == 120
print("metric  A  C")
for key in scores[0]:
    if key not in ("id", "mode"):
        print(key, *(round(mean(float(pairs[i, m][key]) for i in ids), 5) for m in "AC"))
