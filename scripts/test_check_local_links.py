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
    def test_reports_only_missing_relative_targets(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "b.md").write_text("here\n", encoding="utf-8")
            (root / "a.md").write_text(
                "\n".join(
                    [
                        "[ok](b.md)",
                        "[section](b.md#here)",
                        "[web](https://example.com/missing)",
                        "[anchor](#local)",
                        "[gone](missing.md)",
                        "![pic](missing.png)",
                        "```",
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
            ["a.md -> missing.md", "a.md -> missing.png"],
        )


if __name__ == "__main__":
    unittest.main()
