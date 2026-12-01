"""Compare the pinned Fabric 1.21.1 collider code with the production 1.21.11 port."""
import argparse
import hashlib
import os
from pathlib import Path
import subprocess
import sys
import tempfile

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from prepare_fabric_port import extract_code


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("upstream_archive", type=Path)
    parser.add_argument("reference_classpath", type=Path, help="Installed official 21.17.3 / MC 1.21.1 named classpath")
    parser.add_argument("target_classpath", type=Path, help="1.21.11 writeParityClasspath output")
    parser.add_argument("target_classes", type=Path, help="Loom's compiled main Java output")
    args = parser.parse_args()
    jdk = Path(os.environ["JAVA_HOME"]) / "bin"
    reference_cp = args.reference_classpath.read_text().strip()
    target_cp = args.target_classpath.read_text().strip()
    runner = Path(__file__).with_name("ColliderScenario.java").resolve()
    with tempfile.TemporaryDirectory() as directory:
        work = Path(directory)
        source, reference, fixture = (work / name for name in ("source", "reference", "fixture"))
        for folder in (source, reference, fixture):
            folder.mkdir()
        extract_code(args.upstream_archive, source)
        api = source / "src/main/java/yesman/epicfight/api"
        files = ["collider/Collider", "collider/OBBCollider", "utils/side/ClientOnly",
                 "utils/math/OpenMatrix4f", "utils/math/MathUtils", "utils/math/Vec3f", "utils/math/Vec4f"]
        subprocess.run([jdk / "javac", "-proc:none", "-cp", reference_cp, "-d", reference,
                        *(api / (name + ".java") for name in files)], check=True, cwd=work)
        subprocess.run([jdk / "javac", "-proc:none", "-cp", target_cp, "-d", fixture, runner], check=True, cwd=work)

        def run(cp, production_classes):
            classpath = os.pathsep.join([str(fixture), str(production_classes), cp])
            output = subprocess.check_output([jdk / "java", "-cp", classpath, "ColliderScenario",
                                              production_classes], text=True, cwd=work)
            return [row for row in output.splitlines() if row.startswith(("POSE ", "CASE "))]

        upstream = run(reference_cp, reference)
        target = run(target_cp, args.target_classes.resolve())
        if len(target) != len(upstream):
            raise AssertionError(f"Unequal output length: upstream={len(upstream)} target={len(target)}")
        for ref_row, target_row in zip(upstream, target):
            if ref_row != target_row:
                raise AssertionError(f"Upstream {ref_row!r}; target {target_row!r}")
        poses = sum(row.startswith("POSE ") for row in target)
        cases = len(target) - poses
        hits = sum(row.endswith(" true") for row in target)
        if poses != 69 or cases != 3942 or not 0 < hits < cases:
            raise AssertionError((poses, cases, hits))
        digest = hashlib.sha256(("\n".join(target) + "\n").encode()).hexdigest()
        print(f"PASS {poses} transformed poses; {cases} decisions ({hits} hits, {cases - hits} misses).")
        print(f"Matching ordered pose/decision trace SHA-256 {digest}")


if __name__ == "__main__":
    main()
