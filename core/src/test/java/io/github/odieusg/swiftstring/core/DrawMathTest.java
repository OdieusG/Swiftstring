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
        // Never below one tick.
        assertEquals(1, DrawMath.scaledCrossbowCharge(10, 1));
    }

    @Test
    void drawTimesTravelAsText() {
        DrawTimes times = new DrawTimes(10, 12);
        assertEquals("1;10;12", times.encode());
        assertEquals(times, DrawTimes.decode(times.encode()));
        assertEquals(DrawTimes.VANILLA, DrawTimes.decode("garbage"));
        assertEquals(DrawTimes.VANILLA, DrawTimes.decode("2;10;12"));
        assertEquals(DrawTimes.VANILLA, DrawTimes.decode("1;0;12"));
        assertEquals(DrawTimes.VANILLA, DrawTimes.decode(null));
    }
}
