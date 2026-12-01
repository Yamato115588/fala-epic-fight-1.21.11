# Epic Fight media permission for Fala SiayaCraft

## Project decision · 1 December 2026

The published terms allow the official Epic Fight mod to be used in a modpack. The project's separate asset license requires prior written permission from the copyright holder(s) to copy, modify, distribute **or use** the contents of `src/main/resources/assets`. The text is identical at the pinned Fabric commit and at the reviewed head of the default branch. Its SHA-256 is `2533dadd6640b258b0235b77e0b146c193368df018244470d87f0b74963c14ed`. The code license and the license badge on the mod listing do not establish permission to reuse original media in the Fala port. [Pinned README](https://github.com/Antikythera-Studios/epicfight/blob/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443/README.md#license) · [Pinned license](https://github.com/Antikythera-Studios/epicfight/blob/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443/LICENSE-ASSETS) · [Reviewed default branch revision](https://github.com/Antikythera-Studios/epicfight/blob/48910370c04c2844249b6da845d2ee8d36c8848f/LICENSE-ASSETS)

Running the official installation supplies the reference side of the comparison. Using its media in the separate Fabric 1.21.11 port is a different use. We found no documented personal-testing exception or written port grant among the available project materials. A user supplying a legitimately downloaded JAR or pack does not by itself grant the port that permission. A package supplied by the rights holder, or by a user with a written grant that covers the team and this exact use, can support local testing **within the scope of that grant**.

For an approved run, record the holder, version, assets, permitted operators, machines, adaptations, capture rights, retention and attribution covered by the reply. Follow the holder's delivery instructions. Keep permitted media in a separate, unsynced local test profile outside the repository, build caches and launcher distribution. A desktop-only grant would require the test to run on that desktop. Record file hashes and test observations. Retain or share screenshots, sound and video only to the extent separately authorized. If a contributor owns particular sounds or models, obtain coverage for those files before using them. The target currently needs the authored biped rig to enter the saved scene. [Verified failure](../test-evidence/v3/visual/target.log)

## Draft to the Epic Fight team

**Subject — Permission for private Epic Fight model, animation and sound tests on Fabric 1.21.11**

Hello Epic Fight team,

We’re the Fala SiayaCraft team. We’re porting your Epic Fight implementation to Fabric on Minecraft Java 1.21.11. We have a recorded baseline from the official 21.17.3 release on Minecraft 1.21.1. Our port loads its compute shader, but the first character rig it requests, `epicfight:animmodels/entity/biped.json`, is absent. We want to compare the actual character motion, hit timing, IK and sound against the original in the same scene.

Would you grant the Fala SiayaCraft developers and designated testers written permission for a private, noncommercial compatibility test using the original 21.17.3 character models and skeletons, animations, associated textures and effects, and sound files and definitions? We would load locally supplied copies into an isolated test profile. If the new Minecraft version requires a resource-path or metadata change, may we make that limited local change? Our requested scope excludes redistribution of the assets through the mod, launcher, repository, modpack or downloads.

Separately, may we record screenshots, video and the game audio on both versions and share those comparisons privately with your team? We can keep captures local if you prefer. Please indicate whether testing on a private cloud test machine is permitted, or whether you require a local desktop. We would appreciate your preferred delivery method, credit, permitted testers, retention period and any exclusions. If another contributor controls some of these assets, please let us know which ones and whom to contact.

Thank you,

Fala SiayaCraft team

The draft is ready for the project owner to send. The upstream repository lists its official Discord as a contact route. [Upstream contact listing](https://github.com/Antikythera-Studios/epicfight/blob/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443/.github/ISSUE_TEMPLATE/config.yml)
