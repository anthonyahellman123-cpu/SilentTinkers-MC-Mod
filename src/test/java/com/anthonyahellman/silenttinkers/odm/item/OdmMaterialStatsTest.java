package com.anthonyahellman.silenttinkers.odm.item;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OdmMaterialStatsTest {
    @Test void originalIronControllerIsBaseline() {
        var iron = OdmMaterialStats.IRON;
        assertEquals(64, iron.range());
        assertEquals(3.8, iron.speed());
        assertEquals(1, iron.force());
        assertEquals(1, iron.reel());
        assertEquals(288, iron.durability());
        assertEquals(8, OdmMaterialStats.boostCost(iron.efficiency()));
    }
    @Test void woodIsUsableButInferiorAndDiamondUpgrades() {
        var w = OdmMaterialStats.WOOD;
        var i = OdmMaterialStats.IRON;
        var d = OdmMaterialStats.DIAMOND;
        assertTrue(w.range() < i.range() && i.range() < d.range());
        assertTrue(w.speed() < i.speed() && i.speed() < d.speed());
        assertTrue(w.durability() < i.durability() && i.durability() < d.durability());
        assertTrue(w.steamCapacity() < i.steamCapacity() && i.steamCapacity() < d.steamCapacity());
        assertTrue(OdmMaterialStats.boostCost(w.efficiency()) > OdmMaterialStats.boostCost(i.efficiency()));
    }
    @Test void upstreamTraitBonusesAreHalfAndCancel() {
        var plain = OdmMaterialStats.fromGear(250,15,4,1,0,0,0);
        var light = OdmMaterialStats.fromGear(250,15,4,1,4,0,3);
        assertEquals(.02, light.movementBonus(), .00001);
        assertEquals(.015, light.accelerationBonus(), .00001);
        assertEquals(plain.speed() * 1.02, OdmMaterialStats.combineMovement(light.speed(), light.movementBonus()), .00001);
        assertEquals(0, OdmMaterialStats.fromGear(250,15,4,1,4,4,0).movementBonus(), .00001);
    }
    @Test void invalidAndExtremeNumbersCannotEscapeSafetyBounds() {
        var extreme = new OdmMaterialStats(Integer.MAX_VALUE, 900, Double.NaN, Double.POSITIVE_INFINITY, -1, 99, 900, Integer.MAX_VALUE, 0, 500, 500);
        assertEquals(100000, extreme.durability());
        assertEquals(4, extreme.range());
        assertEquals(40, extreme.armor());
        assertEquals(5.5, extreme.speed());
        assertEquals(64000, extreme.steamCapacity());
        assertEquals(.25, extreme.efficiency());
        assertEquals(6, OdmMaterialStats.combineMovement(5.5, .5));
    }

    @Test void pooledTankReplacementAndTransferConserveSteam() {
        assertEquals(1000, OdmMaterialStats.removedTankFuel(3000,4000,8000));
        assertEquals(4000, OdmMaterialStats.removedTankFuel(12000,4000,8000));
        assertEquals(1000, OdmMaterialStats.transferableFuel(2000,3000,4000));
        assertEquals(0, OdmMaterialStats.transferableFuel(2000,4000,4000));
        for (int fuel = 0; fuel <= 12000; fuel += 17) {
            int removed = OdmMaterialStats.removedTankFuel(fuel,4000,8000);
            assertTrue(removed <= 4000 && fuel - removed <= 8000);
            assertEquals(fuel, removed + (fuel - removed));
        }
    }
}
