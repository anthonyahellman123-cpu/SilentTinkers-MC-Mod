# WO06 trait audit — interim, not acceptance

## Evidence and decisions
- Silent Gear 1.20.x source: https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/data/trait/TraitsProvider.java
- Magnetic source: https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/event/GearEvents.java
- Tinkers 1.20.1 source: https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/generated/resources/data/tconstruct/tinkering/modifiers/magnetic.json
- Botania 1.20.x: https://github.com/VazkiiMods/Botania/blob/bbd3a848c03b8ae68c7399ec81549d7f2d0da304/Xplat/src/main/java/vazkii/botania/common/handler/PixieHandler.java

These are pinned development-line snapshots, not confirmed exact dependency release tags.

Magnetic: PARTIAL_EQUIVALENCE. Existing native Tinkers mapping retained for compatibility, explicitly logged as partial. SG is passive in hands/curios, skips crouching and protected/pickup-delayed items, radius 3*level+1; Tinkers tool usage grants a 40-tick effect with different radius and acceleration. No claim of faithful equivalence.

Pixie: behavioral bridge to registered Botania attribute confirmed; Botania handles server-side spawn on damage by living entity. Original SilentCompat rates and equipment conditions remain unverified. Separate slot UUIDs and level IV cap are bridge policy, not proof of original scaling.

Wither Skull: unsupported; SilentCompat source not located. Do not assume swing trigger or costs without evidence.

## Silent Gear core inventory (provider constants, exact resource IDs still to verify)
All below are investigation-only except Magnetic. No new mappings enabled.
- Simple: ancient, bounce, brilliant, confetti, fireproof, flammable, indestructible, jabberwocky, lustrous, magmatic, multi_break, red_card, snow_walker, spoon, turtle, void_ward, widen. Gear conditions vary; multi_break explicitly unimplemented upstream.
- Synergy: crude, rustic, synergistic; depends on SG synergy calculation.
- Durability: bending, brittle, flexible, malleable, sturdy; chance and cancellation semantics need validation.
- Self repair: renew; stellar also includes armor effects.
- Attributes: bastion, cursed, lucky, heavy, light, moonwalker, reach, swift_swim; equipment role, cancellation and double-counting need review.
- Enchantments: fiery, silky; gear type and level restrictions.
- Wielder effects: adamant, aquatic, flame_ward, kitty_vision, mighty, stellar; armor piece count/full-set or gear-specific effects.
- Target effects: venom; poison duration and hit hook need verification.
- Stat modifiers: accelerate, bulky, chipping, crushing, eroded, hard, jagged, organic, sharp, soft; avoid double-counting translated stats.
- Block placement/filling: crackler, floatstoner, ignite, racker, refractive, terminus, vulcan, road_maker; interaction costs and cooldowns need verification.
- Other: gold_digger, imperial, cure_poison, cure_wither, chilled, holy, greedy; loot/effect/damage/mining hooks need review.

SilentCompat, Tinkers Advanced and Ice & Fire complete inventories outstanding. Native Tinkers traits are not SG adapters.

## Hardening
Collect raw tool-definition traits through TOOL_TRAITS with a plain ModifierNBT builder, not recursive TraitBuilder; suppress duplicate adapted targets without changing native levels. This covers direct ordinary part and definition traits, not arbitrary nested traits or purchased upgrades. Hoist registered-material ID scan out of the per-composite loop. Runtime and exact-version API compatibility require validation. No manual acceptance or WO07 authorization yet.
