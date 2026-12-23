package com.codeetoasty.colwater.fluid;

import org.junit.jupiter.api.Test;

import static com.codeetoasty.colwater.fluid.MixingRule.Contact.*;
import static org.junit.jupiter.api.Assertions.*;

class MixingRuleTest {
    @Test
    void mixtureRemainsOnlyWhileBothColorsArePresent() {
        assertEquals(ACTIVE, MixingRule.contact(true, true, false));
        assertEquals(INACTIVE, MixingRule.contact(true, false, false));
        assertEquals(INACTIVE, MixingRule.contact(false, true, false));
        assertEquals(INACTIVE, MixingRule.contact(false, false, false));
    }

    @Test
    void unloadedNeighborsDoNotCausePrematureRemoval() {
        assertEquals(UNKNOWN, MixingRule.contact(true, false, true));
        assertEquals(UNKNOWN, MixingRule.contact(false, false, true));
        assertEquals(ACTIVE, MixingRule.contact(true, true, true));
    }

    @Test
    void onlyFlowingCellsCanBecomeMixtures() {
        assertFalse(MixingRule.canReplace(true, ACTIVE));
        assertTrue(MixingRule.canReplace(false, ACTIVE));
        assertFalse(MixingRule.canReplace(false, INACTIVE));
        assertFalse(MixingRule.canReplace(false, UNKNOWN));
    }
}
