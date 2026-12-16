#!/usr/bin/env python3
"""Download recent arXiv papers and save them in the app's JSON format.

Runs once on a computer (not in the app). The output file is uploaded to jsonbin.io,
and the app downloads it with Retrofit (issue #5).

    python3 tools/arxiv_to_json.py                     # writes tools/papers.json
    python3 tools/arxiv_to_json.py --per-category 12 --out my.json

Only uses the Python standard library. arXiv asks for at most one request every
3 seconds, so the script waits DELAY_SECONDS (20 s) between categories. A category that
still fails after all retries is skipped; the papers already collected are still saved.
"""
import argparse
import json
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
from datetime import datetime, timezone

API_URL = "https://export.arxiv.org/api/query"
ATOM = "{http://www.w3.org/2005/Atom}"
ARXIV = "{http://arxiv.org/schemas/atom}"

# At least 5 different research areas, so classification (#6) has something to group
DEFAULT_CATEGORIES = [
    "cs.AI", "cs.LG", "cs.CV", "cs.CL", "math.ST", "physics.optics", "q-bio.NC", "econ.EM",
]
JSONBIN_FREE_LIMIT_BYTES = 100 * 1024   # check jsonbin's current plan limits before uploading
# arXiv API terms: at most one request every 3 seconds, one connection at a time
# (https://info.arxiv.org/help/api/tou.html). We stay above that.
DELAY_SECONDS = 20         # pause between categories (arXiv also limits short bursts)
MAX_RETRIES = 5            # tries per category when arXiv is busy or rate-limits us
FIRST_RETRY_WAIT = 10      # 10, 20, 40, 80 s unless arXiv sends Retry-After
MIN_PAPERS = 60            # issue #5 needs at least 60 papers ...
MIN_CATEGORIES = 5         # ... in at least 5 primary categories


def clean(text):
    """Joins the line breaks and double spaces that arXiv puts inside titles and abstracts."""
    return re.sub(r"\s+", " ", text or "").strip()


def shorten(text, limit):
    if limit <= 0 or len(text) <= limit:
        return text
    cut = text[:limit].rsplit(" ", 1)[0]
    return cut + "…"


def retry_wait(attempt):
    """Exponential backoff: the wait doubles after every failed try."""
    return FIRST_RETRY_WAIT * 2 ** (attempt - 1)


def fetch_category(category, count):
    query = urllib.parse.urlencode({
        "search_query": f"cat:{category}",
        "sortBy": "submittedDate",
        "sortOrder": "descending",
        "start": 0,
        "max_results": count,
    })
    request = urllib.request.Request(f"{API_URL}?{query}",
                                     headers={"User-Agent": "ctis487-paper-tracker-script"})
    for attempt in range(1, MAX_RETRIES + 1):
        try:
            with urllib.request.urlopen(request, timeout=30) as response:
                return ET.fromstring(response.read())
        except urllib.error.HTTPError as error:
            # 429 = arXiv says "too many requests"; 503 = busy. Wait and try again.
            if error.code not in (429, 503) or attempt == MAX_RETRIES:
                raise
            retry_after = error.headers.get("Retry-After", "")
            wait = int(retry_after) if retry_after.isdigit() else retry_wait(attempt)
            print(f"{category}: HTTP {error.code}, waiting {wait} s (try {attempt}/{MAX_RETRIES})",
                  file=sys.stderr)
            time.sleep(wait)
        except (TimeoutError, urllib.error.URLError) as error:
            # arXiv was too slow to answer, or the connection dropped
            if attempt == MAX_RETRIES:
                raise
            wait = retry_wait(attempt)
            print(f"{category}: {error}, waiting {wait} s (try {attempt}/{MAX_RETRIES})",
                  file=sys.stderr)
            time.sleep(wait)


def entry_to_paper(entry, abstract_limit):
    # <id>http://arxiv.org/abs/2412.01234v2</id> -> "2412.01234" (version removed)
    raw_id = entry.findtext(f"{ATOM}id", "").rsplit("/abs/", 1)[-1]
    arxiv_id = re.sub(r"v\d+$", "", raw_id)
    categories = [c.get("term") for c in entry.findall(f"{ATOM}category") if c.get("term")]
    primary = entry.find(f"{ARXIV}primary_category")
    return {
        "id": arxiv_id,
        "title": clean(entry.findtext(f"{ATOM}title")),
        "authors": [clean(a.findtext(f"{ATOM}name")) for a in entry.findall(f"{ATOM}author")],
        "abstract": shorten(clean(entry.findtext(f"{ATOM}summary")), abstract_limit),
        "published": entry.findtext(f"{ATOM}published", "")[:10],   # "2026-12-10"
        "primaryCategory": primary.get("term") if primary is not None else categories[0],
        "categories": categories,
        "pdfUrl": f"https://arxiv.org/pdf/{arxiv_id}",
        "absUrl": f"https://arxiv.org/abs/{arxiv_id}",
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--categories", nargs="+", default=DEFAULT_CATEGORIES)
    parser.add_argument("--per-category", type=int, default=10)
    parser.add_argument("--abstract-limit", type=int, default=600,
                        help="cut abstracts to this many characters (0 = keep full)")
    parser.add_argument("--out", default="tools/papers.json")
    args = parser.parse_args()

    papers = {}
    for i, category in enumerate(args.categories):
        if i > 0:
            time.sleep(DELAY_SECONDS)   # arXiv API terms: >= 3 s between requests
        try:
            feed = fetch_category(category, args.per_category)
        except (urllib.error.URLError, TimeoutError) as error:   # HTTPError is a URLError too
            print(f"{category}: skipped ({error})", file=sys.stderr)
            continue
        added = 0
        for entry in feed.findall(f"{ATOM}entry"):
            paper = entry_to_paper(entry, args.abstract_limit)
            if paper["id"] and paper["id"] not in papers:   # a paper can be in two categories
                papers[paper["id"]] = paper
                added += 1
        print(f"{category}: {added} papers", file=sys.stderr)

    if not papers:   # don't overwrite a good file with an empty one
        print("No papers collected, nothing written. Try again later.", file=sys.stderr)
        sys.exit(1)

    result = {
        "updatedAt": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "papers": sorted(papers.values(), key=lambda p: p["published"], reverse=True),
    }
    text = json.dumps(result, ensure_ascii=False, indent=1)
    with open(args.out, "w", encoding="utf-8") as f:
        f.write(text)

    size = len(text.encode("utf-8"))
    print(f"Wrote {len(papers)} papers to {args.out} ({size / 1024:.0f} KB)", file=sys.stderr)
    if size > JSONBIN_FREE_LIMIT_BYTES:
        print("Warning: bigger than 100 KB, lower --per-category or --abstract-limit", file=sys.stderr)
    check_counts(papers.values())


def check_counts(papers):
    """Warns when the file is too small for issue #5 (60+ papers, 5+ primary categories)."""
    papers = list(papers)
    primaries = {p["primaryCategory"] for p in papers}
    if len(papers) < MIN_PAPERS or len(primaries) < MIN_CATEGORIES:
        print(f"Warning: only {len(papers)} papers in {len(primaries)} primary categories "
              f"(need {MIN_PAPERS}+ in {MIN_CATEGORIES}+). Rerun later to fill in skipped ones.",
              file=sys.stderr)


if __name__ == "__main__":
    main()
