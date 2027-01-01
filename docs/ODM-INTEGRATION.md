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
- Stock ATM9 is the minimum target: Forge 47.4.0, TConstruct 3.10.2.92,
  Mantle 1.11.79. Do not update pack dependencies just for Silent Tinkers.
  Newer 1.20.1 dependency versions remain open; see [compatibility policy](COMPATIBILITY.md).
  Full ATM9 startup and gameplay are manual acceptance criteria.

### Component service and steam interoperability
- Non-frame components retain separate condition in their existing saved material payload; older equipment starts unworn. Attachment wears the anchor/launcher; each 40 active ticks wears the cable/anchor, each 40 boost ticks wears canisters and active launchers. Creative use does not wear parts.
- A broken side cannot attach and detaches on the next tick. Both canisters must be usable for boost. Broken components are retained, not destroyed. The frame continues to use vanilla armor durability and material-specific anvil repair.
- Craft a harness with a bound non-frame component to swap it; component before harness selects left, after selects right. The removed component is returned with its condition. Existing canister fuel allocation remains proportional. Craft a worn loose component with the exact original material to restore 25% of its maximum condition.
- Input-only Forge fluid handler accepts the forge:steam tag (including native tank-only Silent Tinkers steam and GTCEu steam). Optional Mekanism 1.20.1 steam gas input uses the same pooled charge; non-steam is rejected. No external extraction, no weight. Water + coal fallback and tank-to-tank recipe remain.
- Live pack testing is required for external machine filling and worn-side movement.
- Encoded composite head parts and composite alloy samples can now bind directly to ODM components. Their evaluated durability is preserved and known Light/Heavy/Accelerate trait contributions use the same alloy thresholds as the tool bridge, capped by the existing reduced ODM movement bonus. The v1 snapshot does not include native armor/projectile stats, so these remain conservative estimates.

### Alpha.3 source identity

- Bind native Tinkers **head-stat** tool parts using their registered material ID
  and real positive head durability, not the item's registry name. Handles,
  bindings and other stat types are not accepted as structural head feedstock.
- For Silent Tinkers composite cast parts, the encoded Tinkers material variant
  is authoritative. Missing, malformed or zero-durability snapshots are refused;
  a separately attached item payload cannot override the variant. Composite
  samples still use their evaluated sample payload.
- Preserve the existing raw-ingot balance for recognized ATM metals/Dragonsteel
  when matching a native Tinkers material ID. Other Tinkers materials use the
  existing conservative head-based ODM conversion. Native head traits are not
  automatically assumed to have equivalent Silent Gear movement effects.
