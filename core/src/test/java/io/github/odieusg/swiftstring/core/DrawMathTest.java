package io.github.odieusg.swiftstring.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DrawMathTest {
    @Test
    void crossbowLevelsGiveExactTicks() {
        for (int ticks = 0; ticks <= 200; ticks++) {
            assertEquals(ticks, DrawMath.crossbowTicksForLevel(DrawMath.crossbowLevel(ticks)), "ticks " + ticks);
        }
    }

    @Test
    void doubleSpeedAddsOneTickPerTick() {
        float[] carry = {0F};
        int total = 0;
        for (int tick = 0; tick < 10; tick++) {
            total += 1 + DrawMath.extraTicks(carry, 20, 10);
        }
        assertEquals(20, total);
    }

    @Test
    void fractionalSpeedStaysExactOverADraw() {
        float[] carry = {0F};
        int total = 0;
        for (int tick = 0; tick < 7; tick++) {
            total += 1 + DrawMath.extraTicks(carry, 20, 7);
        }
        assertEquals(20, total);
    }

    @Test
    void slowerDrawHoldsTicksBack() {
        float[] carry = {0F};
        int total = 0;
        for (int tick = 0; tick < 40; tick++) {
            total += 1 + DrawMath.extraTicks(carry, 20, 40);
        }
        assertEquals(20, total);
    }

    @Test
    void vanillaSpeedChangesNothing() {
        float[] carry = {0.5F};
        assertEquals(0, DrawMath.extraTicks(carry, 20, 20));
        assertEquals(0F, carry[0]);
    }
}
