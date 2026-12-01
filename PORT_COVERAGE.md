# Epic Fight source parity on Fabric 1.21.11

The official project ported its NeoForge tree to Fabric for Minecraft 1.21.1 in commit 866a2a1. V3 applies the existing Fala 1.21.11 migration to that upstream Java implementation. Beta 0.1.0 remains pinned at b7875ca3b1ed. [Official Fabric change](https://github.com/Antikythera-Studios/epicfight/commit/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443)

| Main Java paths | Source files | Identical to preceding tree | Changed at same path | Added | Absent at old path |
| --- | ---: | ---: | ---: | ---: | ---: |
| Official NeoForge parent a78aa24 | 938 | — | — | — | — |
| Official Fabric 866a2a1 | 1,000 | 600 | 314 | 86 | 24 |
| Fala 1.21.11 V3 development | 1,023 | 484 | 505 | 34 | 11 |

Counts compare Java source after CRLF normalization. The inventory indexes each of the three trees by path and records its SHA-256. Separate counts per package and all eleven missing paths are in the evidence. A moved or adapted entry still needs behavioral verification. Source presence alone cannot establish feature coverage. [Per-file comparison](test-evidence/v3/source-diff.tsv) · [Per-package counts](test-evidence/v3/source-summary.json)

| Feature | Verified on V3 | Open |
| --- | --- | --- |
| Skeleton transforms and matrix math | 4,096 deterministic poses run through the separately compiled official Fabric and target implementations, including inversion round trips. Output float bits matched. | Authored skeletons, animation blending and model alignment in the same scene |
| Keyframe sampling and pose blending | Compared the original and target Keyframe, JointTransform, TransformSheet and Pose classes on 64 generated pairs of five-keyframe tracks, at 33 sample times per pair. All 2,112 samples matched bit-for-bit for both joints’ translation, quaternion rotation and scale before and after blending. | Authored clips, GPU skinning, hit timing and network playback require separate evidence. |
| Weapon box geometry | The original and port agreed on 69 transformed poses and 3,942 hit/miss decisions, including all 162 face-boundary cases. [Recorded trace digest](test-evidence/v3/collider-parity.log) | In-world hit timing and network reconciliation |
| Multi-sample attack timing | Sample times matched upstream bit-for-bit in 144 root/hand sweeps. Retaining the union of all sampled bounds recovered 460 expected detections missed by both upstream and the pre-fix port. [Targeted test](test-evidence/v3/sweep-timing.log) | Authored swings in-world, phase contact-window selection and network timing |
| Combat, movement, skills, AI, camera, networking, equipment and particles | Main sources compiled against target mappings and validated access widener. Wooden sword data now targets the registered particle and sound. | Same-input in-game comparison with an official installation, including multiplayer timing and authenticated sessions |
| Model and shader rendering | The default JAR includes the port skinning shader. The Minecraft client reported a linked compute program and the render-pass test passed six readbacks on Mesa llvmpipe. | The running client stops at the missing authored biped rig before entering the saved reference world. The data test separately stops at the missing skillbook definition. Character geometry, IK, camera, effects and sound parity require authorized media. [Runtime evidence](test-evidence/v3/visual/target.log) |
| Optional integrations | The official NeoForge-to-Fabric step itself removed or moved 24 paths, including optional mod integrations. | Reconcile each integration with its present Fabric providers before declaring upstream parity. |

The upstream archive contains 991 asset paths. Original media require prior written permission under the pinned asset license. The private code-only branch keeps them out of the build. The historical QA4 resource companion and boss/loopback observations belong to the old Beta. Clip 100268.mp4 did not appear among the accessible files. [Upstream asset license](https://github.com/Antikythera-Studios/epicfight/blob/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443/LICENSE-ASSETS)
