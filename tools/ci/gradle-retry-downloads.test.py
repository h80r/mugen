#!/usr/bin/env python3
"""Tests for gradle-retry-downloads.sh. Run: python3 tools/ci/gradle-retry-downloads.test.py"""

import os
import subprocess
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).with_name("gradle-retry-downloads.sh").resolve()
TOO_MANY = "> Could not GET 'https://repo.maven.apache.org/maven2/a.pom'. Received status code 429 from server"
MISSING = "   > Could not find sh.calvin.reorderable:reorderable-android:3.1.0."
CODE_ERROR = "e: file:///app/Main.kt:1:1 Unresolved reference 'foo'."


class GradleRetryDownloadsTest(unittest.TestCase):
    def run_script(self, *failures: str) -> tuple[int, int, str, list[str]]:
        """Fake gradlew: fails once per message in order, then succeeds."""
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            for i, message in enumerate(failures, 1):
                (root / f"fail{i}").write_text(message + "\n")
            gradlew = root / "gradlew"
            gradlew.write_text(
                "#!/bin/bash\n"
                "n=$(($(cat runs 2>/dev/null || echo 0) + 1)); echo $n >runs\n"
                'printf "%s\\n" "$@" >args\n'
                "[ -f fail$n ] && { cat fail$n; exit 7; }\necho BUILD SUCCESSFUL\n"
            )
            gradlew.chmod(0o755)
            result = subprocess.run(
                [SCRIPT, "build.log", "assembleRelease", "-Pname=two words"],
                cwd=root,
                env={**os.environ, "GRADLE_RETRY_DELAYS": "0 0 0"},
                capture_output=True,
            )
            return (
                result.returncode,
                int((root / "runs").read_text()),
                (root / "build.log").read_text(),
                (root / "args").read_text().splitlines(),
            )

    def test_success_runs_once_and_keeps_the_arguments(self):
        code, runs, _, args = self.run_script()
        self.assertEqual((0, 1), (code, runs))
        self.assertEqual(["assembleRelease", "-Pname=two words"], args)

    def test_download_failures_are_retried_and_all_logged(self):
        code, runs, log, _ = self.run_script(TOO_MANY, MISSING)
        self.assertEqual((0, 3), (code, runs))
        for text in (TOO_MANY, MISSING, "BUILD SUCCESSFUL"):
            self.assertIn(text, log)

    def test_code_error_fails_at_once(self):
        code, runs, _, _ = self.run_script(CODE_ERROR)
        self.assertEqual((7, 1), (code, runs))

    def test_code_error_after_a_retry_is_not_retried(self):
        code, runs, _, _ = self.run_script(TOO_MANY, CODE_ERROR)
        self.assertEqual((7, 2), (code, runs))

    def test_gives_up_with_the_gradle_exit_code(self):
        code, runs, _, _ = self.run_script(*[TOO_MANY] * 5)
        self.assertEqual((7, 4), (code, runs))


if __name__ == "__main__":
    unittest.main()
