# ODM integration milestone 1 (Forge 1.20.1)

User-approved single Silent Tinkers JAR. The original ODM repository remains
unchanged. Movement, keys and harness artwork/model were ported from the
owner's ODM source commit `fcc0c57d810525fb0e9c38cc0cc24d4b150433da`; the
runtime item/network/resource namespace is now `silenttinkers`. Do not install
the standalone ODM JAR alongside this development build (duplicate controls;
the old mod's saved item IDs are not migrated).

## Crafting and test flow

1. Craft each blank component from paper and its representative item:
   leather (frame), glass bottle (canister), tripwire hook (anchor), string
   (cable), piston (launcher).
2. Craft any blank with a compatible material unit to bind it to the component.
   The output tooltip shows material and role stats. Stock wood planks, iron
   and diamond work; Silent Gear material definitions and evaluated grades /
   alloy durability are used where available, alongside native Tinkers
   discovery and Silent Tinkers cast alloy samples. ATM metal and Dragonsteel
   ingot overrides are initial balance values, not stock Silent Gear stats.
3. Assemble in a 3×3 crafting grid: one frame, two each of canister, anchor,
   cable and launcher. Order within each pair follows grid order (left, right).
   The item retains the material source stacks and their bounded stat snapshot.
4. Fuel a material-bound canister or assembled harness with water bucket and
   coal/charcoal (up to 1000 mB input; bucket returned). Forge fluid-item
   capability also accepts `forge:steam` tagged fluids, input only. The
   initial assembly sums the two tanks' existing charge. Boost costs 8 mB/tick
   at iron efficiency, less at higher efficiency, no cost in creative.
5. Replace an installed canister by crafting the harness with a bound canister:
   replacement placed before the harness in grid order selects left; after it selects
   right. The old canister is returned with its proportional share of existing
   steam. To move steam between standalone canisters, craft a donor first and
   receiver second: the returned donor keeps any leftover steam.
6. Equip in chest slot. Z/X attach, ALT boosts, B toggles auto-detach, C toggles
   auto-aim, V cycles hold/toggle; directional keys, jump, control steer.
   The server validates anchors, range and target cone; client gets anchor
   confirmations and removals. Passive swinging remains available without
   steam, boost and retraction require fuel.

## Initial balancing (not playtested)

| All-one-material test | Armor | Durability | Range | Top speed | Each tank |
| --- | ---: | ---: | ---: | ---: | ---: |
| Wood | 1 | 60 | 12 | 15 blocks/s | 500 mB |
| Iron | 5 | 288 | 64 | 76 blocks/s | 4000 mB |
| Diamond | 8 | 1200 | 80 | 85 blocks/s | 8000 mB |
| Allthemodium | 13 | 6000 | 96 | 92 blocks/s | 16000 mB |
| Vibranium | 16 | 12000 | 108 | 98 blocks/s | 24000 mB |
| Unobtainium | 20 | 24000 | 120 | 104 blocks/s | 40000 mB |

The values above exclude trait/grade effects. Iron preserves original maximum
acceleration, retraction, speed, range, armor, toughness and durability.
Upstream Light/Heavy (1% per level movement) uses half the value; Accelerate's
attack/ranged-speed magnitude inspired half-sized boost bonus rather than
copying its tool harvest effect. Projectile speed affects retraction.
Bonuses average across components rather than multiply. Cable and anchor
strength limit pull; frame/cable/launcher bottleneck speed. No weight system.
The profile is bounded to avoid unlimited chunk traversal. Native SG armor
stats and core Tinkers snapshots do not share identical units; fallback armor
estimates remain provisional.

## Remaining work (not claims of completion)

- Material-specific models/textures and per-component wear/repair; current model
  is the user's existing harness geometry plus temporary item icons.
- Standalone native steam generator/fluid, Mekanism gas transport, PneumaticCraft air and GregTech
  machine-specific integration (the Forge steam tag is a generic bridge only).
- Curios advanced harness, matched Dragonsteel element trails, autorefill
  modifiers, live material datapack overrides for custom ODM stats.
- Dedicated server and multiplayer checks, interactions with ATM9 protection
  mods and movement anti-cheat, component tooltips/recipe viewer integration.
- The branch's core dependencies still require TConstruct 3.11.2.166 and
  Mantle 1.11.104. Stock ATM9's recorded list uses older builds; update the
  two base mods for development testing rather than lowering the core minimum
  version without compatibility validation.
