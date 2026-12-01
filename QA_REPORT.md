# V3 Epic Fight verification

| Check | Result | Evidence |
| --- | --- | --- |
| Pinned official source and non-asset extraction | PASS | Both archive hashes validated by tools/audit_source_port.py. See PORT_COVERAGE.md. |
| Clean Gradle build, access widener and original unit tests | PASS locally on JDK 21 | Fourteen JUnit tests, zero failures and errors. The remapped development JAR was generated. |
| Differential pose math | PASS | 4,096 poses, SHA-256 5af6ebf22f79d6cf3291420c3b9ab53d31f2efebe2103e1fa4d189955594841c. |
| Complete data/model suite | FAIL | testPortData reached ItemModelPortTest and stopped resolving epicfight:items/skillbook.json. Strict worktree contains no generated Beta models. |
| Original licensed assets, complete V3 combat/render/boss parity, clip reproduction, device and authenticated multiplayer tests | NOT TESTED | Original asset permission, exact clip and target environments are outstanding. Earlier Beta tests apply only to their pinned artifact. |

The repository contains source changes and reference evidence. The V3 CI has no release or game-JAR upload step.

## 26 November 2026 · native Fabric roleplay profile

| Check | Result | Observation |
| --- | --- | --- |
| Mod inventory | PASS | Restaged offline from the SHA-256-pinned Full RC3 archive, an existing SHA-512 download cache, and two local test builds. Verified IDs, versions and SHA-256 for 102 client and 53 server files. The target is Minecraft 1.21.11, Fabric Loader 0.19.3 and Java 21. |
| Dedicated server login and reconnect | PASS | e4mc 6.2.1 failed in the command permission predicate. After mapping the same owner-level check to 1.21.11, a full Fabric client joined and rejoined over loopback. |
| Save and restart | PASS | After restarting the dedicated server, the test found the chair, bridge, ATM, clinic fixture and NPC in the saved world. The sender retained a balance of 70. |
| Fala Phone | PASS for item, home, coordinates and transfer | The client opened the held phone and displayed world coordinates. A transfer of 12 through its confirmation screen appeared in chat. The server reported 58 for the sender and 42 for the Carpet test recipient. |
| Saros sign regression | PASS for sign editing | The original client logged NoSuchFieldException for blockEntity. With the client-only adapter, registration succeeded, the player placed and edited a sign and the dedicated server returned its four lines, including “Fala sign QA”. Shop purchases and stock settlement remain untested. |
| Plasmo Voice | PASS for loopback UDP connection; physical capture NOT TESTED | Client and server recorded the connection. The test desktop has no capture device. The running game reported both input backends unavailable. |
| Release gates | NOT TESTED | Authenticated remote play, two human callers, Epic Fight upstream visual parity, shop purchases, cross-platform launcher flows, physical GPU/mic and same-hardware Horizon comparison. |

The Full RC3 fixture is separate from the historical 24-mod Lite/Beta. The V3 Epic Fight development JAR is excluded from this roleplay run. The ZIP and schematics under roleplay/prefabs contain five original CC0 structures. The snapshot covers only the test world. [Filtered runtime logs](test-evidence/roleplay/loopback.log) · [Phone home](test-evidence/roleplay/phone-home.png) · [GPS](test-evidence/roleplay/phone-gps.png) · [Transfer confirmation](test-evidence/roleplay/phone-bank-confirm.png) · [Sign editor](test-evidence/roleplay/sign-edit.png)

## Epic Fight animation sampling · 26 November 2026

**PASS** — 2,112 samples matched for source-keyframe interpolation and two-joint pose blending at endpoints, intermediate keyframes and between keyframes. The reference classes were compiled directly from official Fabric commit 866a2a1. A second JVM loaded the target port. Both used the same 1.21.11 dependency classpath. The runner checked the code origin of all four animation classes on each run. SHA-256 of the sampled transforms was identical in both processes. The fixture uses generated input and does not exercise original media, rendering or multiplayer. [Recorded output](test-evidence/v3/animation-parity.log) · [Fixture](tools/parity/AnimationScenario.java)

Run the existing Gradle writeParityClasspath task, then run the affected check with JDK 21:

```sh
python tools/parity/compare_matrices.py --animation-only "$PINNED_UPSTREAM_ARCHIVE" "$PARITY_CLASSPATH_FILE"
```

## Epic Fight in-game visual comparison · 1 December 2026

**Reference capture PASS. Target world entry FAIL. Paired visual and audio comparison NOT TESTED.** Both clients received byte-identical copies of the included flat-world level.dat and the same player identity, seed (261211), initial time (6000), 854 × 480 viewport and software OpenGL environment. The reference ran the official 21.17.3 release on Minecraft 1.21.1 and NeoForge 21.1.219. The target ran Fala 21.17.3-fala.3-dev on Minecraft 1.21.11 and Fabric 0.19.3. The unmodified reference needed Simply Tooltips to resolve TooltipProvider at startup. Its exact dependency files are in the log. [Reference release](https://modrinth.com/mod/epic-fight/version/VK0u97Q8) · [Input world](test-evidence/v3/visual/scene-level.dat) · [Reference log](test-evidence/v3/visual/reference.log)

| Area | Result | Evidence |
| --- | --- | --- |
| Official combat, motion, camera, effects and sound | Reference recorded | In third person the player held an iron sword, attacked a stationary husk three times, then sidestepped. In the video run its health changed from 20 to 9.58251. The clip includes the actual stereo game mix from OpenAL. [Video with sound](test-evidence/v3/visual/reference-combat.mp4) · [Stance](test-evidence/v3/visual/reference-stance.png) · [Attack sequence frame](test-evidence/v3/visual/reference-attack.png) |
| Target compute shader loading | FIXED | The original failure reported a missing fala_epicfight:shaders/compute/skin.comp and disabled compute. The default preparation recipe omitted the existing CC0 shader unless Beta reference assets were enabled. The recipe now includes the shader with its license and hash manifest. In the running Minecraft client, the OpenGL program reported GL_LINK_STATUS=true. The renderer test separately passed six framebuffer readbacks on Mesa llvmpipe. [Target log](test-evidence/v3/visual/target.log) · [Read-only probe](test-evidence/v3/visual/ShaderLinkProbe.java) |
| Target world entry | FAIL | Resource reload failed on epicfight:animmodels/entity/biped.json. The client displayed a black viewport before joining the fixture. [Captured viewport](test-evidence/v3/visual/target-resource-reload.png) |
| Models, skeletons, animations, combat, movement, camera, IK, effects and sounds across clients | NOT TESTED in-world | The target never reached the scene. The 2,112 existing numeric animation samples remain valid. The reference damage measurements are observations and vary between input runs. No cross-client timing, pose, pixel, audio or IK equivalence has been established. |

To reproduce, put the archived level.dat in a new saves/Parity directory in each test instance and pass --quickPlaySingleplayer Parity. The fixture has no player or chunk files. Use the recorded scene inputs after joining, with identical viewport and hardware. The runtime prerequisite is written permission for the port to use the upstream authored media, followed by loading that authorized pack. Upstream's README permits playing the original mod in a modpack. The separate asset license governs reusing its media in this port. [Input sequence](test-evidence/v3/visual/SceneInput.java) · [Checksums](test-evidence/v3/visual/SHA256SUMS.txt) · [Upstream license](https://github.com/Antikythera-Studios/epicfight/blob/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443/LICENSE-ASSETS)

## Upstream weapon collider comparison · 1 December 2026

**PASS.** The pinned official Fabric source on Minecraft 1.21.1 and the compiled port on 1.21.11 agreed on all 69 transformed poses and 3,942 collision decisions (1,278 hits and 2,664 misses). For each pose the runner compared the center, rotated vertices, normals and broad-phase bounding box. Of the 3,942 decisions, 162 exercised exact face contact and positions 1/1024 of a block inside and outside a face. Another 3,780 placed the opponent on a grid against individual boxes with the official sword and spear dimensions, varied rotations, nonuniform scales and mirrored transforms. The saved digest covers the ordered results. [Output](test-evidence/v3/collider-parity.log) · [Scenario](tools/parity/ColliderScenario.java)

The harness compiles the collider and math classes directly from the digest-checked upstream source archive. Each JVM verifies where its production classes were loaded from. The reference classpath used the installed official Epic Fight 21.17.3 JAR, NeoForge 21.1.219 client/universal JARs, the named 1.21.1 client JAR and their runtime libraries. The port used the existing Gradle writeParityClasspath output. Reproduce the targeted check with Java 21:

```sh
python tools/parity/compare_colliders.py "$UPSTREAM_ARCHIVE" "$REFERENCE_CLASSPATH_FILE" \
    "$TARGET_CLASSPATH_FILE" "$PORT_DIR/build/classes/java/main"
```

Multi-sample attack timing, live hits and paired visual/audio parity remain untested for this port. The 2,112 earlier animation samples and the compute shader checks retain their recorded results. The asset review found no grant for loading the original biped rig into the port. [License review and permission draft](docs/UPSTREAM-ASSET-PERMISSION.md)

## Multi-sample attack timing · 1 December 2026

**PASS for the isolated sweep.** Across 144 cases the port requested the same pose times as the pinned upstream Fabric implementation. The fixture exercised the root and hand joint paths, extra collider settings, different attack speeds, stationary attacks and motion in both directions. It ran production MultiCollider, MultiOBBCollider and narrow-phase code. Test-only world and animation inputs supplied an identity pose, recorded the times requested and placed a target at each sample.

Before the fix, both upstream and the port found 374 of 834 intended target placements. The Minecraft AABB union returns a new box. MultiCollider discarded that return value, so the world query saw only the first sample's bounds. Retaining the union recovered all 460 missed placements across 96 moving sweeps. Stationary results were preserved. The test also checked that the attacker, spectators, distant candidates and targets in gaps between samples were excluded. This is a deliberate correction to upstream behavior. [Fix](patches/0068-keep-all-sampled-collider-bounds.patch) · [Reference trace](test-evidence/v3/sweep-reference.trace) · [Verified output](test-evidence/v3/sweep-timing.log)

The offline incremental compile succeeded. The prior 6,054 animation/collider cases and the recorded compute-shader results were reused. In-world pose, sound and multiplayer comparisons remain paused pending written permission. To run only the new regression using the pinned reference trace and the existing writeParityClasspath output:

```sh
python tools/parity/compare_sweeps.py "$TARGET_CLASSPATH_FILE" "$PORT_DIR/build/classes/java/main" \
    --reference-trace test-evidence/v3/sweep-reference.trace
```
