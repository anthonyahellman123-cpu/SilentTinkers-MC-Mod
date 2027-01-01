package com.anthonyahellman.silenttinkers.odm.item;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class OdmServiceTest {
    @Test void componentWearClampsAndCannotOverflow() {
        assertEquals(0, OdmMaterialStats.addWear(-10, -1, 60));
        assertEquals(59, OdmMaterialStats.addWear(58, 1, 60));
        assertEquals(60, OdmMaterialStats.addWear(59, Integer.MAX_VALUE, 60));
        assertEquals(60, OdmMaterialStats.addWear(99, 0, 60));
    }
    @Test void fluidAndGasShareBoundedFuelAccounting() {
        assertEquals(100, OdmMaterialStats.acceptedFuel(4000, 3900, Long.MAX_VALUE));
        assertEquals(0, OdmMaterialStats.acceptedFuel(4000, 4000, 99));
        assertEquals(0, OdmMaterialStats.acceptedFuel(4000, 0, -1));
        assertEquals(4000, OdmMaterialStats.acceptedFuel(4000, 0, 5000));
    }
}
