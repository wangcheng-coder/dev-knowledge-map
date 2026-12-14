#!/usr/bin/env python3
"""Tests for scripts/check_local_links.py."""

import importlib.util
import tempfile
import unittest
from pathlib import Path


def load_checker():
    path = Path(__file__).with_name("check_local_links.py")
    spec = importlib.util.spec_from_file_location("check_local_links", path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


class CheckLocalLinksTest(unittest.TestCase):
    def test_reports_missing_files_and_heading_anchors(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "b.md").write_text("# here\n", encoding="utf-8")
            (root / "a.md").write_text(
                "\n".join(
                    [
                        "# local",
                        "[ok](b.md)",
                        "[section](b.md#here)",
                        "[web](https://example.com/missing)",
                        "[anchor](#local)",
                        "[bad-anchor](#no-such-heading)",
                        "[gone](missing.md)",
                        "![pic](missing.png)",
                        "```",
                        "# hidden",
                        "[ignored](not-a-file.md)",
                        "```",
                        "",
                    ]
                ),
                encoding="utf-8",
            )
            problems = checker.broken_links(root)
        self.assertEqual(
            problems,
            ["a.md -> #no-such-heading", "a.md -> missing.md", "a.md -> missing.png"],
        )

    def test_duplicate_headings_and_fenced_headings(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "a.md").write_text(
                "\n".join(
                    [
                        "# Topic",
                        "# Topic",
                        "## Hello, World",
                        "```",
                        "# hidden",
                        "```",
                        "[second](#topic-1)",
                        "[third](#topic-2)",
                        "[punct](#hello-world)",
                        "[fence](#hidden)",
                        "",
                    ]
                ),
                encoding="utf-8",
            )
            problems = checker.broken_links(root)
        self.assertEqual(
            problems,
            ["a.md -> #topic-2", "a.md -> #hidden"],
        )


if __name__ == "__main__":
    unittest.main()
