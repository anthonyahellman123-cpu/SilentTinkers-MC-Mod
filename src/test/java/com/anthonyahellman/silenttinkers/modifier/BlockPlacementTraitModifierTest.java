package com.anthonyahellman.silenttinkers.modifier;

import org.junit.jupiter.api.Test;

import static com.anthonyahellman.silenttinkers.modifier.BlockPlacementTraitModifier.*;
import static org.junit.jupiter.api.Assertions.*;

class BlockPlacementTraitModifierTest {
    @Test
    void verifiedStockBlockTargetsBaseCostsAndCooldowns() {
        String[] blocks = {"minecraft:basalt", "minecraft:end_stone", "minecraft:fire",
                "minecraft:netherrack", "silentgear:phantom_light", "minecraft:stone",
                "minecraft:obsidian", "minecraft:dirt_path"};
        int[] costs = {3, 3, 1, 3, 5, 3, 20, 0};
        var profiles = Profile.values();
        assertEquals(blocks.length, profiles.length);
        for (int i = 0; i < profiles.length; i++) {
            assertEquals(blocks[i], profiles[i].blockId().toString());
            assertEquals(costs[i], profiles[i].cost);
            assertEquals(profiles[i] == Profile.VULCAN ? 100 : 0, profiles[i].cooldown);
        }
    }

    @Test
    void placementAndRoadMakerPreserveDifferentStockDurabilityReserves() {
        for (var profile : Profile.values()) {
            if (profile == Profile.ROAD_MAKER) continue;
            int cost = profile.cost;
            assertFalse(hasReserve(cost, cost, false));
            assertFalse(hasReserve(cost + 1, cost, false));
            assertTrue(hasReserve(cost + 2, cost, false));
        }
        for (int count = 1; count <= 9; count++) {
            int cost = pathCost(count);
            assertFalse(hasReserve(cost, cost, true));
            assertTrue(hasReserve(cost + 1, cost, true));
        }
        assertFalse(hasReserve(0, 1, false));
        assertFalse(hasReserve(Integer.MAX_VALUE, Integer.MAX_VALUE, false));
        assertFalse(hasReserve(10, -1, false));
    }

    @Test
    void roadMakerRoundsHalfDurabilityPerChangedBlockAndBoundsToNine() {
        assertEquals(0, pathCost(-1));
        assertEquals(0, pathCost(0));
        for (int count = 1; count <= 9; count++) {
            assertEquals(Math.round(0.5f * count), pathCost(count));
        }
        assertEquals(5, pathCost(Integer.MAX_VALUE));
    }
}
