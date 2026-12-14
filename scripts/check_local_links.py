#!/usr/bin/env python3
"""Check that relative links and images in Markdown point at files in this repo."""

from __future__ import annotations

import re
import sys
from pathlib import Path

FENCE = re.compile(r"```.*?```", re.DOTALL)
LINK = re.compile(r"!?\[[^\]]*\]\(([^)]+)\)")


def strip_fences(text: str) -> str:
    return FENCE.sub("", text)


def link_target(raw: str) -> str | None:
    target = raw.strip()
    if target.startswith("<") and ">" in target:
        target = target[1 : target.index(">")].strip()
    if not target or target.startswith("#"):
        return None
    if target[0] not in "\"'" and " " in target:
        target = target.split()[0]
    target = target.split("#", 1)[0].strip()
    if not target or target.startswith(("http://", "https://", "mailto:", "ftp://")):
        return None
    return target


def broken_links(root: Path) -> list[str]:
    root = root.resolve()
    problems: list[str] = []
    for md in sorted(root.rglob("*.md")):
        relative = md.relative_to(root)
        if any(part.startswith(".") for part in relative.parts):
            continue
        text = strip_fences(md.read_text(encoding="utf-8"))
        for match in LINK.finditer(text):
            target = link_target(match.group(1))
            if target is None:
                continue
            dest = (md.parent / target).resolve()
            try:
                dest.relative_to(root)
            except ValueError:
                problems.append(f"{relative} -> {target} (outside repo)")
                continue
            if not dest.exists():
                problems.append(f"{relative} -> {target}")
    return problems


def main(argv: list[str] | None = None) -> int:
    args = list(sys.argv[1:] if argv is None else argv)
    root = Path(args[0]).resolve() if args else Path(__file__).resolve().parent.parent
    problems = broken_links(root)
    if problems:
        print("\n".join(problems))
        return 1
    print(f"ok: relative links under {root}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
