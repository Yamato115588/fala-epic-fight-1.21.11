"""Verify multi-sample timing against upstream and the target's complete swept query."""
import argparse
import hashlib
import os
from pathlib import Path
import subprocess
import sys
import tempfile

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from prepare_fabric_port import extract_code

HERE = Path(__file__).resolve().parent
REFERENCE_DIGEST = "6c7cc2c777d991f9c1e444558240ccada02ce2d589621dfa9c9eddf58ba61dc5"


def trace_digest(rows):
    return hashlib.sha256(("\n".join(rows) + "\n").encode()).hexdigest()


def load_trace(text):
    return [line for line in text.splitlines() if line.startswith("SWEEP ")]


def verify(reference, target):
    if trace_digest(reference) != REFERENCE_DIGEST or len(reference) != 144:
        raise AssertionError("Unexpected reference sweep trace")
    if len(reference) != len(target):
        raise AssertionError(f"Reference {len(reference)} sweeps, target {len(target)}")
    restored = moving = target_hits = 0
    for expected, actual in zip(reference, target):
        _, key, ref_counts, times = expected.split(" ", 3)
        _, actual_key, target_counts, actual_times = actual.split(" ", 3)
        if (actual_key, actual_times) != (key, times):
            raise AssertionError(f"Changed sample timing at {key}: {actual}")
        upstream_hits, size = map(int, ref_counts.split("/"))
        hits, tested_size = map(int, target_counts.split("/"))
        if (hits, tested_size) != (size, size):
            raise AssertionError(f"Missed an intended target at {key}: {target_counts}")
        moving += int(hits != upstream_hits)
        restored += hits - upstream_hits
        target_hits += hits
    print(f"PASS {len(target)} sweeps with bit-identical sample times.")
    print(f"PASS {target_hits} intended hits; {restored} recovered across {moving} moving sweeps.")
    print(f"Upstream trace SHA-256 {trace_digest(reference)}")
    print(f"Fixed trace SHA-256 {trace_digest(target)}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("target_classpath", type=Path, help="writeParityClasspath output")
    parser.add_argument("target_classes", type=Path)
    source = parser.add_mutually_exclusive_group(required=True)
    source.add_argument("--reference-trace", type=Path, help="Reuse the digest-pinned trace of this fixture")
    source.add_argument("--upstream-archive", type=Path, help="Recompile the pinned reference instead")
    parser.add_argument("--reference-classpath", type=Path, help="Named 1.21.1 / official 21.17.3 classpath")
    args = parser.parse_args()
    if args.upstream_archive and not args.reference_classpath:
        parser.error("--upstream-archive requires --reference-classpath")

    jdk = Path(os.environ["JAVA_HOME"]) / "bin"
    target_cp = args.target_classpath.read_text().strip()
    with tempfile.TemporaryDirectory() as tmp:
        work = Path(tmp)
        fixtures = work / "fixture"
        fixtures.mkdir()
        subprocess.run([jdk / "javac", "-proc:none", "-cp", target_cp, "-d", fixtures,
                        *sorted((HERE / "sweep").glob("*.java"))], check=True, cwd=work)

        def run(classes, dependencies):
            cp = os.pathsep.join([str(fixtures), str(classes), dependencies])
            return load_trace(subprocess.check_output(
                [jdk / "java", "-cp", cp, "SweepScenario", classes], text=True, cwd=work))

        if args.reference_trace:
            reference = load_trace(args.reference_trace.read_text())
        else:
            ref_source, ref_classes = work / "upstream", work / "reference"
            ref_source.mkdir()
            ref_classes.mkdir()
            extract_code(args.upstream_archive, ref_source)
            api = ref_source / "src/main/java/yesman/epicfight/api"
            files = [*(api / "collider" / (n + ".java") for n in
                       ("Collider", "OBBCollider", "MultiCollider", "MultiOBBCollider")),
                     *(api / "utils/math" / (n + ".java") for n in
                       ("OpenMatrix4f", "MathUtils", "Vec3f", "Vec4f")), api / "utils/side/ClientOnly.java"]
            ref_cp = args.reference_classpath.read_text().strip()
            subprocess.run([jdk / "javac", "-proc:none", "-cp", ref_cp, "-d", ref_classes, *files],
                           check=True, cwd=work)
            reference = run(ref_classes, ref_cp)
        verify(reference, run(args.target_classes.resolve(), target_cp))


if __name__ == "__main__":
    main()
