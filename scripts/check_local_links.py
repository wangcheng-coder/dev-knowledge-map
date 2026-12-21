#!/usr/bin/env python3
"""Check that relative links and images in Markdown point at files in this repo.

A link fragment must match a heading anchor in the target Markdown file.
Anchors are lowercase, punctuation is removed, and spaces become hyphens.
A repeated heading gets a numeric suffix: the second ``topic`` is ``topic-1``.
"""

from __future__ import annotations

import os
import re
import sys
from pathlib import Path
from urllib.parse import unquote

FENCE_OPEN = re.compile(r"^ {0,3}(`{3,}|~{3,})(.*)$")
# Bracketed destinations can contain spaces and parentheses. In ordinary
# paths, allow a balanced parenthesized component, e.g. guide(v2).md.
LINK = re.compile(r"!?\[[^\]]*\]\((<[^>\r\n]+>(?:[ \t]+[^)\r\n]*)?|(?:[^()\r\n]|\([^()\r\n]*\))+)\)")
HEADING = re.compile(r"^ {0,3}#{1,6}\s+(.+?)\s*#*\s*$")
SLUG_PUNCT = re.compile(r"[^\w\- ]", re.UNICODE)


def strip_fences(text: str) -> str:
    """Hide fenced examples without turning their URLs or headings into real links."""
    visible = []
    marker = ""
    for line in text.splitlines(keepends=True):
        raw = line.rstrip("\r\n")
        if marker:
            stripped = raw.lstrip(" ")
            closer = stripped.rstrip(" \t")
            if len(raw) - len(stripped) <= 3 and len(closer) >= len(marker) and set(closer) == {marker[0]}:
                marker = ""
            visible.append("\n")
            continue
        opener = FENCE_OPEN.match(raw)
        if opener and (opener[1][0] != "`" or "`" not in opener[2]):
            marker = opener[1]
            visible.append("\n")
        else:
            visible.append(line)
    return "".join(visible)


def heading_slug(title: str) -> str:
    text = SLUG_PUNCT.sub("", title.strip().lower())
    return text.replace(" ", "-")


def heading_anchors(text: str) -> set[str]:
    counts: dict[str, int] = {}
    found: set[str] = set()
    for line in strip_fences(text).splitlines():
        match = HEADING.match(line)
        if not match:
            continue
        slug = heading_slug(match.group(1))
        if not slug:
            continue
        suffix = counts.get(slug, 0)
        candidate = slug if suffix == 0 else f"{slug}-{suffix}"
        # Explicit headings such as "Topic-1" can occupy a generated suffix.
        while candidate in found:
            suffix += 1
            candidate = f"{slug}-{suffix}"
        counts[slug] = suffix + 1
        found.add(candidate)
    return found


def parse_link(raw: str) -> tuple[str, str | None] | None:
    target = raw.strip()
    if target.startswith("<") and ">" in target:
        target = target[1 : target.index(">")].strip()
    elif target and target[0] not in "\"'" and " " in target:
        target = target.split()[0]
    if not target:
        return None
    # A network-path reference or URI scheme is not a repository file.
    if target.startswith("//") or re.match(r"^[A-Za-z][A-Za-z0-9+.-]+:", target):
        return None
    path, _, fragment = target.partition("#")
    # Queries select a display mode, not a different filesystem entry.
    path = path.partition("?")[0].strip()
    fragment = fragment.strip() or None
    if not path and fragment is None:
        return None
    decoded = unquote(path)
    # An encoded NUL is not a filesystem path; report it as a missing target.
    return (path if "\0" in decoded else decoded), unquote(fragment) if fragment else None


def broken_links(root: Path) -> list[str]:
    root = root.resolve()
    problems: list[str] = []
    # One index per target for this invocation; never reuse a stale index across runs.
    anchors_by_doc: dict[Path, set[str]] = {}
    documents = []
    for directory, subdirs, filenames in os.walk(root):
        # Prune before descent: .git and local caches can dwarf the docs.
        subdirs[:] = [name for name in subdirs if not name.startswith(".")]
        documents.extend(Path(directory) / name for name in filenames
                         if not name.startswith(".") and Path(name).match("*.md"))
    for md in sorted(documents):
        relative = md.relative_to(root)
        text = strip_fences(md.read_text(encoding="utf-8"))
        for match in LINK.finditer(text):
            parsed = parse_link(match.group(1))
            if parsed is None:
                continue
            path, fragment = parsed
            if not path:
                dest = md
                shown = f"#{fragment}"
            else:
                dest = (md.parent / path).resolve()
                shown = path if fragment is None else f"{path}#{fragment}"
                try:
                    dest.relative_to(root)
                except ValueError:
                    problems.append(f"{relative} -> {shown} (outside repo)")
                    continue
                if not dest.exists():
                    problems.append(f"{relative} -> {shown}")
                    continue
            if fragment and (not path or dest.suffix.lower() == ".md"):
                if dest not in anchors_by_doc:
                    anchors_by_doc[dest] = heading_anchors(dest.read_text(encoding="utf-8"))
                if fragment not in anchors_by_doc[dest]:
                    problems.append(f"{relative} -> {shown}")
    return problems


def main(argv: list[str] | None = None) -> int:
    args = list(sys.argv[1:] if argv is None else argv)
    root = Path(args[0]).resolve() if args else Path(__file__).resolve().parent.parent
    if not root.is_dir():
        print(f"not a directory: {root}", file=sys.stderr)
        return 2
    problems = broken_links(root)
    if problems:
        print("\n".join(problems))
        return 1
    print(f"ok: relative links under {root}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
