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
Enabled adapters: Magnetic, Venom, Indestructible, the five wear traits, and Renew/Stellar repair. Other core traits are investigation-only.
- Simple: ancient, bounce, brilliant, confetti, fireproof, flammable, indestructible, jabberwocky, lustrous, magmatic, multi_break, red_card, snow_walker, spoon, turtle, void_ward, widen. Gear conditions vary; multi_break explicitly unimplemented upstream.
- Synergy: crude, rustic, synergistic; depends on SG synergy calculation.
- Durability: bending, brittle, flexible, malleable, sturdy; stock effect values implemented with deterministic cancellation (below).
- Self repair: renew and stellar repair implemented; stellar armor effects excluded.
- Attributes: bastion, cursed, lucky, heavy, light, moonwalker, reach, swift_swim; equipment role, cancellation and double-counting need review.
- Enchantments: fiery, silky; gear type and level restrictions.
- Wielder effects: adamant, aquatic, flame_ward, kitty_vision, mighty, stellar; armor piece count/full-set or gear-specific effects.
- Target effects: venom; default Poison I duration verified and partial melee adapter implemented (see below).
- Stat modifiers: accelerate, bulky, chipping, crushing, eroded, hard, jagged, organic, sharp, soft; avoid double-counting translated stats.
- Block placement/filling: crackler, floatstoner, ignite, racker, refractive, terminus, vulcan, road_maker; interaction costs and cooldowns need verification.
- Other: gold_digger, imperial, cure_poison, cure_wither, chilled, holy, greedy; loot/effect/damage/mining hooks need review.

SilentCompat, Tinkers Advanced and Ice & Fire complete inventories outstanding. Native Tinkers traits are not SG adapters.

## Hardening
Collect raw tool-definition traits through TOOL_TRAITS with a plain ModifierNBT builder, not recursive TraitBuilder; suppress duplicate adapted targets without changing native levels. This covers direct ordinary part and definition traits, not arbitrary nested traits or purchased upgrades. Hoist registered-material ID scan out of the per-composite loop. Runtime and exact-version API compatibility require validation. No manual acceptance or WO07 authorization yet.


## Venom bridge
- Default trait data: https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/generated/resources/data/silentgear/silentgear_traits/venom.json
- Source activation: https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/TargetEffectTrait.java
- Tinkers hit hook: https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/modifiers/hook/combat/MeleeHitModifierHook.java

The default data defines Poison I for 4 seconds per level. The compatibility
modifier uses Tinkers' successful melee-hit hook, only for server-side player
main-hand hits on living targets, with bridge levels I–IV (4/8/12/16 seconds).
It is intentionally classified PARTIAL_EQUIVALENCE: it does not reproduce
Silent Gear's pre-damage event timing, live changes to trait effect data, or
its native level V. Multiple composite contributions collapse to the highest
eligible level; vanilla handles poison immunity/refresh. Distinct native
Tinkers poison-like modifiers retain their own behavior.

Manual acceptance: use a discovered venom-bearing material at the four
contribution levels; confirm the modifier is listed once, then hit a
poison-susceptible living entity and verify the duration. Check a below-threshold
alloy, a poison-immune target, blocked/failed attacks, and a dedicated server.
These tests remain outstanding.

## Wear and inventory repair bridges

Evidence (same pinned development-line source as above, not exact release tags):
- [Default trait JSON directory](https://github.com/SilentChaos512/Silent-Gear/tree/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/generated/resources/data/silentgear/silentgear_traits)
- [DurabilityTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/DurabilityTrait.java)
- [SelfRepairTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/SelfRepairTrait.java)
- [StellarTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/StellarTrait.java) and [Const](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/util/Const.java)
- [TraitHelper](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/util/TraitHelper.java) and [ITrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/api/traits/ITrait.java) for cancellation
- [Tinkers ToolDamageModifierHook](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/modifiers/hook/behavior/ToolDamageModifierHook.java)
- [Tinkers InventoryTickModifierHook](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/modifiers/hook/interaction/InventoryTickModifierHook.java) and [ToolDamageUtil](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/tools/helper/ToolDamageUtil.java)

| Trait | Chance per level | Proc |
| --- | ---: | --- |
| Bending | 7.5% per damage event | -1 damage |
| Brittle | 10% per damage event | +1 damage |
| Flexible | 7.5% per damage event | -1 damage |
| Malleable | 10% per damage event | -1 damage |
| Sturdy | 17.5% per damage event | -1 damage |
| Renew | 1.8% per second | Restore level durability |
| Stellar | 2% per second | Restore 1 durability |
| Indestructible | Always, capped at I | Cancel positive normal tool damage |

Levels I–IV use existing composition gates; damage changes by one per event,
not one per point of damage. Bending and Flexible both have negative effect
scale in the pinned JSON: the bridge preserves that value, not a guessed
opposite effect. All eight are PARTIAL_EQUIVALENCE: stock data is not a live
SG datapack override, the native level V is outside the bridge range, and
Tinkers stops running durability hooks after damage reaches zero. Brittle does
not fire Silent Gear's achievement trigger; Indestructible cannot intercept
Tinkers or addon direct-damage paths that intentionally bypass modifier hooks.

Eligible adapters collapse by maximum level first; native modifier entries
are never modified. Cancellation subtracts the smaller level from both sides,
removing zeros, in stable order: Bending/Flexible, Brittle/Malleable, then
remaining Brittle/Sturdy. The latter is a deliberately symmetric bridge
policy for the one-way upstream Sturdy declaration; using fixed order avoids
depending on material iteration order. No compatibility cancellation rewrites
a native Tinkers modifier. `TRAIT_FORWARD_*` lines are candidate diagnostics;
`TRAIT_ADAPTER_APPLICATIONS` reports the final modifier levels.

Repair checks server-side, once per 20 ticks in a non-creative player's
inventory (including unselected slots); the native Tinkers repair API clamps
to current damage and can recover a broken tool. The repair adapters leave
Indestructible and NBT-unbreakable tools untouched, as the source's normal
self-repair damage path skips indestructible gear. Manual Tinkers repairs are
unaffected. Stellar armor-specific potion effects are not implemented.

### Manual acceptance (still pending)
1. Build heads with single and mixed ingredients at below-threshold, 25%, 50%,
   75% and 100%; verify candidate and final modifier logs/tooltip levels.
2. Verify equal Bending/Flexible and Brittle/Malleable cancel, unequal levels
   retain the difference, and Brittle IV + Malleable III + Sturdy II leaves
   Sturdy I. Native Reinforced and other modifier entries must remain unchanged.
3. Exercise wear on repeated single-cost and multi-cost actions in a dedicated
   server. Confirm one-point adjustments and no client desync.
4. Damage Renew and Stellar tools; put one in a non-selected inventory slot,
   verify second-based repair over a sufficiently large sample, then test
   broken recovery, full durability, creative mode, and Indestructible.
5. Verify ordinary damage does not consume Indestructible tool durability and
   normal manual repair is still possible. Deliberate direct-damage abilities
   are outside this adapter's guarantee.
