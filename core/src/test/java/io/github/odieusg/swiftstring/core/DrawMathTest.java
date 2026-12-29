package io.github.odieusg.swiftstring.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DrawMathTest {
    @Test
    void aBowHeldForTheConfiguredTimeCountsAsAFullDraw() {
        assertEquals(20, DrawMath.scaledBowTicks(10, 10));
        assertEquals(1.0F, DrawMath.bowPower(DrawMath.scaledBowTicks(10, 10)));
        assertEquals(10, DrawMath.scaledBowTicks(5, 10));
        assertEquals(20, DrawMath.scaledBowTicks(40, 40));
        assertEquals(10, DrawMath.scaledBowTicks(20, 40));
    }

    @Test
    void vanillaSettingsChangeNothing() {
        assertEquals(13, DrawMath.scaledBowTicks(13, 20));
        assertEquals(25, DrawMath.scaledCrossbowCharge(25, 25));
        assertEquals(10, DrawMath.scaledCrossbowCharge(10, 25));
    }

    @Test
    void crossbowChargeKeepsQuickChargesShare() {
        // No Quick Charge: 25 vanilla ticks become the configured 12.
        assertEquals(12, DrawMath.scaledCrossbowCharge(25, 12));
        // Quick Charge III (10 vanilla ticks) keeps its 40% share: 4.8 rounds to 5.
        assertEquals(5, DrawMath.scaledCrossbowCharge(10, 12));
        // The default 2 ticks: plain 25 becomes 2, Quick Charge III's 10 becomes 1 (0.8 rounds up), and the
        // hidden enchantment's level for it stays in range.
        assertEquals(2, DrawMath.scaledCrossbowCharge(25, 2));
        assertEquals(1, DrawMath.scaledCrossbowCharge(10, 2));
        assertEquals(28, DrawMath.crossbowLevel(25, 2));
        assertEquals(42, DrawMath.crossbowLevel(10, 1));
        // Never below one tick.
        assertEquals(1, DrawMath.scaledCrossbowCharge(10, 1));
    }

    @Test
    void drawTimesTravelAsText() {
        DrawTimes times = new DrawTimes(10, 12);
        assertEquals("1;10;12;0", times.encode());
        assertEquals(new DrawTimes(10, 12, true), DrawTimes.decode("1;10;12;1"));
        // Older form without the mobs flag still reads.
        assertEquals(times, DrawTimes.decode("1;10;12"));
        assertEquals(times, DrawTimes.decode(times.encode()));
        assertEquals(DrawTimes.VANILLA, DrawTimes.decode("garbage"));
        assertEquals(DrawTimes.VANILLA, DrawTimes.decode("2;10;12"));
        assertEquals(DrawTimes.VANILLA, DrawTimes.decode("1;0;12"));
        assertEquals(DrawTimes.VANILLA, DrawTimes.decode(null));
    }

    @Test
    void crossbowEnchantmentLevelsAreOneTickApart() {
        // Level 51 changes nothing; each level above or below is one tick.
        assertEquals(51, DrawMath.crossbowLevel(25, 25));
        assertEquals(38, DrawMath.crossbowLevel(25, 12));
        assertEquals(46, DrawMath.crossbowLevel(10, 5));
        assertEquals(226, DrawMath.crossbowLevel(25, 200));
        // Out of the 1 to 255 range an item allows: not possible.
        assertEquals(0, DrawMath.crossbowLevel(80, 20));
    }
}
