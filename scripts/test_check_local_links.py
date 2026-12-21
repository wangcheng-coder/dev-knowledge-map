#!/usr/bin/env python3
"""Tests for scripts/check_local_links.py."""

import importlib.util
import os
import tempfile
import unittest
from unittest.mock import patch
from pathlib import Path


def load_checker():
    path = Path(__file__).with_name("check_local_links.py")
    spec = importlib.util.spec_from_file_location("check_local_links", path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


class CheckLocalLinksTest(unittest.TestCase):
    def test_missing_root_and_file_input_fail_instead_of_empty_success(self):
        import contextlib
        import io
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            f = root / "single.md"
            f.touch()
            for invalid in [root / "absent", f]:
                with self.subTest(invalid=invalid), contextlib.redirect_stderr(io.StringIO()) as err:
                    self.assertNotEqual(checker.main([str(invalid)]), 0)
                    self.assertIn(str(invalid), err.getvalue())

    def test_parenthesized_link_and_image_targets(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "plan(v2).md").write_text("# Done", encoding="utf-8")
            (root / "sketch (v2).png").touch()
            (root / "index.md").write_text(
                '[plan](plan(v2).md#done) ![s](<sketch (v2).png>) [bad](gone(v2).md)',
                encoding="utf-8",
            )
            self.assertEqual(checker.broken_links(root), ["index.md -> gone(v2).md"])

    def test_external_uri_references_do_not_become_local_files(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "index.md").write_text(
                "[web](HTTPS://example.org/doc) ![image](//cdn.example.org/logo.png) "
                "[call](tel:+1234) [local](missing.md)", encoding="utf-8"
            )
            self.assertEqual(checker.broken_links(root), ["index.md -> missing.md"])

    def test_hidden_directories_are_pruned_before_scanning(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            hidden = root / "docs" / ".cache"
            hidden.mkdir(parents=True)
            (hidden / "generated.md").write_text("[stale](gone.md)", encoding="utf-8")
            (root / "docs" / "real.md").write_text("[bad](gone.md)", encoding="utf-8")
            with patch("os.scandir", wraps=os.scandir) as scan:
                self.assertEqual(checker.broken_links(root),
                                 [f"{Path('docs/real.md')} -> gone.md"])
            visited = [Path(call.args[0]).resolve() for call in scan.call_args_list]
            self.assertIn(hidden.parent.resolve(), visited)
            self.assertNotIn(hidden.resolve(), visited)

    def test_indented_heading_fragments_exclude_code_blocks(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "guide.md").write_text(
                " # First\n  ## Second\n   ### Third\n    # Example\n", encoding="utf-8"
            )
            (root / "index.md").write_text(
                "[a](guide.md#first) [b](guide.md#second) [c](guide.md#third) [d](guide.md#example)",
                encoding="utf-8",
            )
            self.assertEqual(checker.broken_links(root), ["index.md -> guide.md#example"])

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

    def test_links_and_headings_inside_examples_are_not_navigation(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "guide.md").write_text(
                "# Real\n````markdown\n```\n# Example\n[fake](lost.md)\n"
                "```` not a closer\n   ````  \n"
                "[real](#real)\n[bad](#example)\n  ~~~python\n"
                "# Hidden\n[fake](another.md)\n  ~~~~\n"
                "text with ```inline``` before a real [missing](visible.md)\n"
                "~~~\n# Also hidden\n[fake](unterminated.md)\n", encoding="utf-8"
            )
            self.assertEqual(checker.broken_links(root),
                             ["guide.md -> #example", "guide.md -> visible.md"])

    def test_spaced_filenames_and_percent_encoded_fragments(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "my guide.md").write_text("# Caf\u00e9", encoding="utf-8")
            (root / "a.md").write_text(
                '[literal](<my guide.md#caf%C3%A9> "Guide")\n'
                '[encoded](my%20guide.md#caf%C3%A9)\n'
                '[bad](<missing file.md>)', encoding="utf-8")
            self.assertEqual(checker.broken_links(root), ["a.md -> missing file.md"])

    def test_repeated_fragment_links_share_a_fresh_index_per_run(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            target = root / "topics.md"
            target.write_text("# First\n# Second\n", encoding="utf-8")
            (root / "a.md").write_text("[one](topics.md#first) [two](topics.md#second)", encoding="utf-8")
            (root / "b.md").write_text("[again](./topics.md#second) [bad](topics.md#third)", encoding="utf-8")
            with patch.object(checker, "heading_anchors", wraps=checker.heading_anchors) as build:
                self.assertEqual(checker.broken_links(root), ["b.md -> topics.md#third"])
                self.assertEqual(build.call_count, 1)
                target.write_text("# First\n# Second\n# Third\n", encoding="utf-8")
                self.assertEqual(checker.broken_links(root), [])
                self.assertEqual(build.call_count, 2)

    def test_literal_headings_colliding_with_generated_suffixes(self):
        checker = load_checker()
        self.assertEqual(checker.heading_anchors("# Topic\n# Topic-1\n# Topic"),
                         {"topic", "topic-1", "topic-2"})
        self.assertEqual(checker.heading_anchors("# Topic\n# Topic\n# Topic-1"),
                         {"topic", "topic-1", "topic-1-1"})

    def test_queries_do_not_hide_missing_paths_or_anchors(self):
        checker = load_checker()
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "note.md").write_text("# Start", encoding="utf-8")
            (root / "guide.md").write_text(
                "# Home\n[self](?plain=1#home) [ok](note.md?plain=1#start) "
                "[missing](gone.md?v=2) [broken](note.md?plain=1#missing)", encoding="utf-8")
            self.assertEqual(checker.broken_links(root),
                             ["guide.md -> gone.md", "guide.md -> note.md#missing"])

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
