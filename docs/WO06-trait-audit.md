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
Enabled adapters: Magnetic, Venom, Indestructible, the five wear traits, Renew/Stellar repair, Holy, Chilled, Adamant, Aquatic, Greedy, Lustrous, Ancient, Fiery, Silky, Gold Digger, Imperial, Lucky, Cursed, Reach, Swift Swim, Cure Poison, Cure Wither, Mighty, Confetti, Jabberwocky, Crackler, Floatstoner, Ignite, Racker, Refractive, Terminus, Vulcan, Road Maker and Magmatic. Pixie is an additional addon adapter. Other core traits remain investigation-only.
- Simple: ancient, bounce, brilliant, confetti, fireproof, flammable, indestructible, jabberwocky, lustrous, magmatic, multi_break, red_card, snow_walker, spoon, turtle, void_ward, widen. Gear conditions vary; multi_break explicitly unimplemented upstream.
- Synergy: crude, rustic, synergistic; depends on SG synergy calculation.
- Durability: bending, brittle, flexible, malleable, sturdy; stock effect values implemented with deterministic cancellation (below).
- Self repair: renew and stellar repair implemented; stellar armor effects excluded.
- Attributes: cursed, lucky, reach and swift_swim implemented for held tools; bastion, heavy, light and moonwalker remain armor/curio-only and deferred.
- Enchantments: fiery, silky; gear type and level restrictions.
- Wielder effects: Mighty selected-tool behavior implemented; adamant, aquatic, flame_ward, kitty_vision and stellar armor/curio effects still require role and set rules.
- Target effects: venom; default Poison I duration verified and partial melee adapter implemented (see below).
- Stat modifiers: accelerate, bulky, chipping, crushing, eroded, hard, jagged, organic, sharp, soft; avoid double-counting translated stats.
- Block placement/filling: crackler, floatstoner, ignite, racker, refractive, terminus, vulcan and road_maker implemented through right-click placement; see constraints below.
- Other: gold_digger, imperial, chilled, holy and greedy implemented with constraints; cure_poison and cure_wither now use selected-tool effect hooks.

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

## Combat, mining and enchantment bridges

Evidence: pinned Silent Gear source [default trait JSON](https://github.com/SilentChaos512/Silent-Gear/tree/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/generated/resources/data/silentgear/silentgear_traits),
[DamageTypeTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/DamageTypeTrait.java),
[GearEvents](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/event/GearEvents.java),
[BlockMiningSpeedTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/BlockMiningSpeedTrait.java),
[EnchantmentTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/EnchantmentTrait.java).
Tinkers: [melee damage hook](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/modifiers/hook/combat/MeleeDamageModifierHook.java),
[break speed hook](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/modifiers/hook/mining/BreakSpeedModifierHook.java),
[native silky](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/generated/resources/data/tconstruct/tinkering/modifiers/silky.json),
[native luck](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/generated/resources/data/tconstruct/tinkering/modifiers/luck.json).
As above, these are development snapshots rather than independently verified exact release tags.

| Trait | Bridge effect | Tool role |
| --- | --- | --- |
| Holy | +2 damage per level for inverted healing/harming targets | melee weapon |
| Chilled | +2 damage per level for fire-immune targets | melee weapon |
| Adamant | +2 damage per level for targets with max HP > 21 | melee tool |
| Aquatic | +2 damage per level for targets that can breathe underwater | melee tool |
| Greedy | current speed × 1.2 × level on effective ore blocks | harvest |
| Lustrous | add floor(4 × level × max(sky, floor(block × 3/4)) / 15) | harvest |
| Ancient | 25% bonus experience per level, rounded down | melee or harvest |
| Fiery | 4/8 seconds of fire at I/II on successful melee hits | melee weapon |
| Silky | native Tinkers Silk Touch I | harvest |

These are partial equivalences, with intentional constraints. Holy, Chilled,
Fiery require Tinkers' melee weapon tag; an ordinary pickaxe is not promoted
into a sword. Adamant/Aquatic do not transfer armor buffs. All damage bonuses
run once in the melee pipeline, before critical calculation (not identical to
Silent Gear's Forge event timing); Chilled's duplicate upstream attack/hurt
event path is deliberately not reproduced. Greedy uses the verified unusual
level multiplier but honors the declared ore tag and effective-tool gate;
the upstream code does not check its configured block filter. Lustrous uses
player-position light, not target-block light. XP uses Forge events, existing
XP is retained, zero drops are not resurrected, and creative or broken tools
are excluded. Effects from other mods' XP events may compose differently.

Fiery is a behavior bridge rather than permanent vanilla enchantment NBT.
It caps at II, uses server player successful melee hits, skips existing
real Fire Aspect enchantments, and does not implement Flame on ranged weapons.
Tinkers' native fiery duration differs (5 seconds per level), so it is not
substituted. Silky uses Tinkers' native Silk Touch behavior; with native or
purchased Luck/fortune modifier present the adapter is suppressed to avoid
overriding native intent. Arbitrary third-party or externally injected Fortune
sources are not yet covered by this native-ID check. Native modifier entries
are never removed. Pure planner tests cover role restrictions, caps, conflicts
and duplicate collapse; runtime tests below remain pending.

Manual validation: compare damage on ordinary mobs, undead, fire-immune mobs,
targets above and below 21 HP, and water-breathing targets. Test critical hits,
offhand and failed hits. Compare Greedy on tagged ores vs stone and Lustrous
at sky light 15, block light 15, and darkness. Confirm XP for ore and player
kills, zero XP, broken tools, and creative. Test Silk Touch on loot tables,
native Luck installed before/after a composite head, and native Silky overlap.
Test Fiery at levels I, II and IV against immune and normal mobs; verify
existing enchantments and modifiers remain intact.


## Bonus loot and held attribute bridges

Evidence: pinned stock [trait JSON directory](https://github.com/SilentChaos512/Silent-Gear/tree/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/generated/resources/data/silentgear/silentgear_traits),
[BonusDropsTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/BonusDropsTrait.java),
[BonusDropsTraitLootModifier](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/loot/modifier/BonusDropsTraitLootModifier.java),
[AttributeTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/AttributeTrait.java),
[ICoreTool slot policy](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/api/item/ICoreTool.java);
Tinkers [ProcessLootModifierHook](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/modifiers/hook/behavior/ProcessLootModifierHook.java) and
[AttributesModifierHook](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/modifiers/hook/behavior/AttributesModifierHook.java).
These snapshots are not independently verified exact release tags.

| Trait | Stock default behavior within levels I–IV | Role |
| --- | --- | --- |
| Gold Digger | 15% per level for round(original count × 0.5) extra items matching `silentgear:gold_digger` (stock forge nuggets) | harvest |
| Imperial | 8% per level for original count extra items matching `silentgear:imperial_drops` (stock forge gems) | harvest |
| Lucky | +0.5 generic luck per level; cancels Cursed | held tool |
| Cursed | -0.5 generic luck per level; cancels Lucky | held tool |
| Reach | +0.5 block reach per level (not entity reach) | held tool |
| Swift Swim | +0.2 swim speed per level | held tool |

These are partial equivalences. Bonus drops require the Tinkers loot hook
and matching loot TOOL, a harvest role, and an unbroken tool; original drops
are preserved. Both traits roll independently once per input stack, using
the same original count even when datapacks make the tags overlap. Gold
Digger is the coordinating hook when both traits exist; otherwise Imperial
handles its own effects. Copies preserve stack NBT and respect stack count
limits. The actual SG item tags are live; default trait configurations are
not dynamically reloaded. Results may differ from SG's global loot modifier
order relative to other mods. Ammo, entity loot without a TOOL parameter,
and non-Tinkers loot paths are not forwarded by this hook.

Attributes use additive operation with stable, distinct per-trait/per-hand
UUIDs, including both primary and offhand slots as SG core tools allow.
Broken Tinkers tools grant none. Gear armor and curio rules are deliberately
not implemented by this composite-head bridge. Generic luck does not grant
Fortune or Looting; distinct native Tinkers modifiers remain intact.
Lucky/Cursed cancel by level within the compatibility adapter set, after
maximum contribution collapse, leaving native entries untouched. This is
per tool, not global cancellation across both hands; native SG maximum
levels above IV are outside current bridge policy.

Synergy traits (Crude, Rustic, Synergistic) modify the whole SG gear synergy
value within declared ranges, not an isolated material stat. The current
bridge evaluates SG material stats then substitutes a Tinkers head
contribution; there is no established equivalent whole-gear synergy input.
Do not approximate these as flat head buffs or apply them twice. Armor-only
Bastion, Heavy, Light and Moonwalker remain unsupported rather than
incorrectly granting armor traits from a held pick head.

Manual regression still pending: compare tagged vs untagged loot, single
and multi-item stacks, mixed traits on overlapping custom tags, Silk Touch
and native Fortune, broken tools, and automation with/without loot TOOL.
For attributes compare main/offhand, both hands together, swapping tools,
broken recovery, Lucky/Cursed equal and unequal compositions, and verify
Reach changes only block interaction distance. Confirm attribute removal
on unequip and no UUID collisions with native modifiers.


## Selected effects and special interactions

Evidence (pinned development snapshots, not independently confirmed exact release tags):
- [Default trait JSON directory](https://github.com/SilentChaos512/Silent-Gear/tree/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/generated/resources/data/silentgear/silentgear_traits)
- [CancelEffectsTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/CancelEffectsTrait.java),
  [WielderEffectTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/WielderEffectTrait.java)
- [GearHelper](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/util/GearHelper.java),
  [GearDiggerItem](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/item/gear/GearDiggerItem.java)
- [GearEvents](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/event/GearEvents.java)
- [Tinkers InventoryTickModifierHook](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/modifiers/hook/interaction/InventoryTickModifierHook.java)

| Trait | Bridge effect | Scope |
| --- | --- | --- |
| Cure Poison | Removes Poison each tick, capped at I | selected tool |
| Cure Wither | Removes Wither each tick, capped at I | selected tool |
| Mighty | I/II = Haste I; III = Haste I + Strength I; IV = Haste II + Strength I | selected melee/harvest tool |
| Confetti | Three firework rockets per player-attributed kill, if a qualifying weapon is in either hand | melee weapon |
| Jabberwocky | One of wolf, cat, rabbit, chicken, cod, salmon or pufferfish on eligible diamond ore break without Silk Touch; capped at I | harvest |

All five are partial equivalences. The SG tool tick forwards the native
`isSelected` flag; its attribute rules separately recognize both hands.
Thus the effect tick requires the selected main-hand Tinkers tool (not
offhand or stored inventory). Server players only; broken tools do not
apply effects. Cure traits remove just the named effect, not other effects
or incoming damage. Mighty refreshes ambient, particle-hidden effects every
10 ticks with stock 1.9-second duration (38 ticks) using vanilla effect
merging. Effects expire normally after unequipping; higher-level native
buffs are not forcibly removed. Level V, armor/curio effects and live trait
datapack overrides are not forwarded.

Confetti uses a single server-side Forge LivingDeathEvent handler with the
same either-hand weapon check, regardless of whether the weapon itself
was the direct source of the player-attributed kill. Two qualifying hands
do not create two celebrations. Stock level has no effect on rocket count.
Rockets are real vanilla fireworks and may cause incidental damage, as in
the source. The bridge uses vanilla int-array color NBT and rolls its color
count once (rather than the source's changing loop bound). Its random visual
distribution therefore differs from the pinned code.

Jabberwocky checks the live Forge diamond-ore tag, stock seven-entity pool
and Silk Touch exclusion. It recognizes the native Silky modifier and the
item's Forge enchantment query so virtual Silk Touch is included. It adds
one entity without replacing block loot, on the block break event at
LOWEST priority. The bridge additionally excludes creative, broken and
ineffective tools; it does not claim identical behavior for every addon AOE
or automation path or reproduce Silent Gear's exact safe-spawn helper.

Magmatic now has a conservative dedicated harvest-loot bridge (see below); native Autosmelt is not substituted. Fireproof uses a dedicated dropped-item fire damage guard rather than Netherite, whose
native modifier also changes stats and tier.
Armor-only effects, permanent destruction and fuel semantics are not
assumed safe for the composite-head bridge.

Manual acceptance: selected vs offhand vs stored tools, client/server
behavior, Poison/Wither removal without healing or other effect removal,
Mighty at each bridge level with existing higher-strength potions and
unequip expiration, broken tools, single/both-hand Confetti and projectile
kills, diamond vs other ore tags, Silk Touch before/after composite
assembly, native Silk Touch, creative mode and canceled block breaks.


## Block placement and path filling

Evidence (development snapshots, not independently confirmed exact release tags):
- [Default trait JSON directory](https://github.com/SilentChaos512/Silent-Gear/tree/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/generated/resources/data/silentgear/silentgear_traits)
- [BlockPlacerTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/BlockPlacerTrait.java),
  [BlockFillerTrait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/gear/trait/BlockFillerTrait.java),
  [PhantomLight](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/block/PhantomLight.java)
- [Tinkers BlockInteractionModifierHook](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/modifiers/hook/interaction/BlockInteractionModifierHook.java),
  [BlockTransformModule](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/main/java/slimeknights/tconstruct/library/modifiers/modules/behavior/BlockTransformModule.java)
- [Forge placement transaction](https://github.com/MinecraftForge/MinecraftForge/blob/1.20.x/src/main/java/net/minecraftforge/common/ForgeHooks.java), observed on the 1.20.x development line.

| Trait | Output | Base durability | Cooldown |
| --- | --- | ---: | ---: |
| Crackler | Basalt | 3 | none |
| Floatstoner | End stone | 3 | none |
| Ignite | Fire | 1 | none |
| Racker | Netherrack | 3 | none |
| Refractive | SG phantom light | 5 | none |
| Terminus | Stone | 3 | none |
| Vulcan | Obsidian | 20 | 100 ticks |
| Road Maker | Dirt paths from grass in a horizontal 3×3 plane | round(0.5 × changed blocks) | none |

Each is capped at I. Right-click only, after normal block use, on melee or
harvest tools with durability. Existing Tinkers interaction permissions and
higher-priority native modifiers take precedence; Road Maker takes precedence
over the generated-block adapters, and the first successful interaction wins.
Sneaking bypasses Road Maker. Server-side mutation only, no spectator or
adventure placement, no operation on broken tools or out-of-range/unloaded/
outside-border positions. Each affected position must pass world and player
placement permission checks.

Ordinary blocks are placed via the actual BlockItem placement method with
an ephemeral stack (including orientation and collision rules). Do not call
the ephemeral stack's ItemStack.useOn inside the outer Forge use transaction:
nested snapshot capture can interfere with protection-mod rollback. Fire
uses the native BaseFireBlock placement check; itemless phantom lights use
adjacent placement with survivability and collision checks. Refractive
requires the actual SG block to be registered; no fallback fake light is
introduced. The bridge does not modify the actual held item identity.

Server interactions outside Forge's active block snapshot transaction are
refused. Forge normally emits its block/multiblock place event and restores
captured blocks plus the pre-use held item if that event is canceled. An
already-issued sound, game event or cooldown may survive a cancellation;
test with the actual claim/protection mods before treating this as accepted.
This is not a replacement for server protection software.

Base costs go through Tinkers damage hooks, so modifiers and creative
resource rules remain active. Placement checks the stock strict remaining
durability gate (> base cost + 1); Road Maker checks > total cost. Road
Maker charges only successful changes rather than copying SG's source path
that can charge despite insufficient durability. It also refuses covered
grass where a path cannot survive. Native BlockItem sounds replace the
source's additional randomized sound for ordinary blocks. Live SG trait
datapack parameters and source client particles are not forwarded. These
are partial equivalences.

Manual regression: every output, directional basalt, obstructed/invalid
placement, exact durability boundaries, Vulcan cooldown/other tools,
creative and adventure, Road Maker 1–9 grass blocks, mixed blocks, covered
grass, sneaking, multiple adapter traits and native right-click upgrades,
Refractive without its target, protection cancellation (including multiple
blocks and original tool NBT), dedicated server sync and inventory swaps.

The optional [placement-traits runtime fixture](../testing/README.md) exposes
these eight stock trait IDs on isolated MAIN material definitions in a disposable
world. It is outside mod resources and does not change the production material
catalog. The current provider reads MAIN traits only; a native tip-only trait
is not automatically forwarded to a composite head. This fixture makes that
scope explicit and provides inputs for manual tests, but has not been run in game.


## Magmatic (partial equivalence)

Pinned SG [trait data](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/generated/resources/data/silentgear/silentgear_traits/magmatic.json) and [loot implementation](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/main/java/net/silentchaos512/gear/loot/modifier/MagmaticTraitLootModifier.java) define a level-I harvest trait that transforms smeltable drops using furnace recipes. The source documentation excludes Fortune although its isolated loot modifier does not itself check Fortune. Native [Tinkers Autosmelt](https://github.com/SlimeKnights/TinkersConstruct/blob/40341d960348b9979e2d5b0794b5325b4f18d12b/src/generated/resources/data/tconstruct/tinkering/modifiers/autosmelt.json) additionally rolls a 20% extra-drop chance, so it is not a faithful mapping.

The bridge checks harvest role, a matching loot tool, block context and non-broken state. It retains unsmeltable drops, multiplies actual furnace recipe output by input count, splits legal stacks, and refuses pathological output counts. To avoid duplicate or fortune-amplified output it is suppressed by native Luck, Silky, Autosmelt, Gold Digger and Imperial; it also checks effective Forge Fortune and Silk Touch levels in the runtime loot hook. No separate XP or fuel mechanic is invented. This is deliberately conservative: arbitrary third-party loot modification order cannot be guaranteed. Planner and count/eligibility regression cases added; in-game loot order and modded furnace recipes still require manual testing.

### Composite head-role coverage expansion
Reusable casting now covers pick head, small axe head, small blade, adze head (2 ingots each), hammer head, broad axe head, broad blade (8 each), and large plate (4). These all use the upstream HeadMaterialStats role. Handle, binding, limb and other roles are not treated as head stats. Composite stat deltas respect the tool definition's per-slot stat scaling. Purchased modifier IDs also suppress duplicate adapter applications, without changing native material trait levels.

### Fireproof
[Upstream stock trait](https://github.com/SilentChaos512/Silent-Gear/blob/89a602a2866ff2746b6e44cdd1d3b79186d85d89/src/generated/resources/data/silentgear/silentgear_traits/fireproof.json) states that the item cannot be destroyed by fire or lava. Bridge caps at one level and cancels only fire-tagged ItemEntity damage. Does not grant player fire resistance, alter enchantment slots, prevent normal despawn or protect from explosions/void. Manual dropped-item tests in fire/lava and unrelated damage remain required.

Both ATM9 baseline Tinkers v3.10.2.92 and v3.11.2.166 expose [per-role scales on MaterialStatsModule](https://github.com/SlimeKnights/TinkersConstruct/blob/v3.10.2.92/src/main/java/slimeknights/tconstruct/library/tools/definition/module/material/MaterialStatsModule.java); custom tool material hooks without that module retain their previous unscaled delta.

Fireproof uses the pinned 1.20.1 Mojmap/SRG method selectors for ItemEntity.hurt because this project does not generate a Minecraft Mixin refmap. Runtime injection still requires one matching method.
