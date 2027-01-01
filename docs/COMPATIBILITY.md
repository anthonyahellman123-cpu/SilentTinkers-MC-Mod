# Forge 1.20.1 compatibility policy

Stock All the Mods 9 is the minimum supported dependency baseline. The
reported Forge mod-loading crash listed Forge 47.4.0, Mantle 1.11.79 and
Tinkers' Construct 3.10.2.92; the former development JAR rejected the latter two.
The default Gradle dependencies match those versions. Silent Gear remains
3.6.7, Silent Lib 8+; the reported crash did not flag either dependency.

| Build profile | Forge | Mantle | Tinkers' Construct |
| --- | --- | --- | --- |
| atm9-minimum (distribution) | 47.4.0 | 1.11.79 | 3.10.2.92 |
| newer-known (compatibility) | 47.4.10 | 1.11.104 | 3.11.2.166 |

The permanent Build Silent Tinkers workflow compiles and runs the full JUnit
suite separately for each profile. Both jobs verify the packaged mod metadata
and upload the JAR and test results. Distribute the minimum-profile JAR;
the newer-profile JAR is a compatibility test artifact. The compiled versions
can be overridden with Gradle project properties without raising the packaged
minimum. No upper dependency bounds are imposed on Forge, Mantle, Tinkers,
Silent Gear or Silent Lib; this remains a Minecraft **1.20.1** mod. Versions
above the tested range are accepted, not guaranteed to be compatible.

## Upstream checks

- [Tinkers v3.10.2.92 MaterialStatsModule](https://github.com/SlimeKnights/TinkersConstruct/blob/v3.10.2.92/src/main/java/slimeknights/tconstruct/library/tools/definition/module/material/MaterialStatsModule.java) exposes the same public scale array as the newer version.
- [Tool parts and costs](https://github.com/SlimeKnights/TinkersConstruct/blob/v3.10.2.92/src/main/java/slimeknights/tconstruct/tools/data/ToolsRecipeProvider.java) confirm the eight existing cast recipes and costs.
- [MaterialModel](https://github.com/SlimeKnights/TinkersConstruct/blob/v3.10.2.92/src/main/java/slimeknights/tconstruct/library/client/model/tools/MaterialModel.java) retains the existing client mixin target signature.

## API differences caught by the matrix

The first ATM9 compile exposed four calls to methods introduced in newer Tinkers.
The compatibility bridge now caches detection of the newer projectile flag,
retaining melee-only Venom, Fiery and conditional damage. The older melee
contexts do not carry projectile contexts. Both Tinkers versions use
`IMaterialItem.MATERIAL_TAG` for standard material items, so starcharging
stages the replacement in copied NBT and validates the material read-back
before committing it, preserving unrelated stack data. New tests exercise
the legacy, newer and failing projectile paths and NBT preservation.

Upstream: [old ToolAttackContext](https://github.com/SlimeKnights/TinkersConstruct/blob/v3.10.2.92/src/main/java/slimeknights/tconstruct/library/tools/context/ToolAttackContext.java),
[new ToolAttackContext](https://github.com/SlimeKnights/TinkersConstruct/blob/v3.11.2.166/src/main/java/slimeknights/tconstruct/library/tools/context/ToolAttackContext.java),
[old IMaterialItem](https://github.com/SlimeKnights/TinkersConstruct/blob/v3.10.2.92/src/main/java/slimeknights/tconstruct/library/tools/part/IMaterialItem.java),
[new IMaterialItem](https://github.com/SlimeKnights/TinkersConstruct/blob/v3.11.2.166/src/main/java/slimeknights/tconstruct/library/tools/part/IMaterialItem.java).

## Manual acceptance

Install only the minimum-profile Silent Tinkers JAR into a stock ATM9
Forge 1.20.1 instance. Do not update base-pack mods or install the separate
ODM mod. Remove earlier Silent Tinkers JARs. Verify startup, world creation,
material discovery, mixed alloys, Tinkers assembly, trait behavior, ODM
assembly, durability, steam transfer, and both server/client behavior.
Repeat with the newer-known dependency pair as feasible. Build and unit tests
do not substitute for a complete pack startup or a runtime gameplay test.
If a future dependency changes a used API, add a narrow adapter and
regression test; impose an upper bound only for a confirmed incompatibility.

### Stock ATM9 runtime observation (alpha.2)

A user-provided `latest.log` recorded `SCAN_READY` (128 Silent Gear definitions,
77 Tinkers materials, 38 preserved native matches, 47 SG→Tinkers candidates,
22 runtime-ready, 25 deferred physical forms, 31 Tinkers sources ready,
0 bootstrap pending, 47 quarantined including an ambiguous material). No
Silent Tinkers ERROR lines were recorded in that log. This is evidence of
successful initialization, not proof of in-world casting, trait execution,
ODM flight, steam transfer, or reverse-bridge material parity. Deferred and
quarantined entries require role/physical-form validation rather than dummy
stats or forced automatic registration.
