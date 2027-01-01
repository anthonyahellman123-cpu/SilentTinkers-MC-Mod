# Optional placement-trait runtime fixture

This is a **test-world-only datapack**, not bundled with the mod or required for normal play.
It overrides eight existing Silent Gear material definitions to place exactly one
placement trait on each MAIN part, keeping the other part trait entries and
numeric definitions from the pinned upstream development snapshot. The fixture
lets the existing composite-head discovery path reach adapters that otherwise
frequently appear only on Silent Gear tips or upgrades.

Do not install the fixture in an existing survival world. It changes the eight
materials' MAIN traits while loaded. It is not a new progression system.

1. Install the baseline mods in the repository README.
2. Download this branch as a ZIP and copy the `testing/placement-traits` directory
   (the directory containing `pack.mcmeta`) into a new test world's `datapacks` folder.
3. Open or restart that world. Confirm the pack with `/datapack list enabled`.
   Restart the world if needed to refresh the material discovery snapshot.
4. For each ingredient below, melt a single-material unit through the
   Silent Tinkers composite route, cast a composite pick head, and assemble a
   Tinkers tool. Check its trait tooltip and `/silenttinkers inspect`.
5. Right-click the appropriate block face or grass patch in survival;
   compare durability changes and cooldowns. Use fresh tools and test the
   no-effect boundary at low durability. Use a separate protection-mod
   test world for canceled transactions.

| Input | Fixture trait | Expected output |
| --- | --- | --- |
| Iron ingot | crackler | Basalt |
| Gold ingot | floatstoner | End stone |
| Copper ingot | ignite | Fire |
| Diamond | racker | Netherrack |
| Amethyst shard | refractive | Phantom light |
| Emerald | terminus | Stone |
| Crimson iron ingot | vulcan | Obsidian |
| Azure silver ingot | road_maker | Grass paths |

The original material definitions come from the Silent Gear 1.20.x
[generated material data](https://github.com/SilentChaos512/Silent-Gear/tree/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/generated/resources/data/silentgear/silentgear_materials)
(MIT-licensed project, see the included MIT license), with only the MAIN trait
lists changed. The exact dependency release and the fixture are not yet
validated in a launched Minecraft client. If an input cannot be cast by
the current composite route, record it as a runtime test issue, not proof
the trait implementation failed.

Remove this pack from the disposable test world after testing. Do not reuse
fixture-created tools in normal survival worlds.
