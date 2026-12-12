package org.yarkin;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DigitalRainTest
{
    @Test
    void frameHasOneLinePerRowAndStartsAtHome()
    {
        DigitalRain rain = new DigitalRain(20, 10, new Random(42));
        for (int i = 0; i < 50; i++)
        {
            rain.step();
        }
        String frame = rain.renderFrame();

        assertTrue(frame.startsWith(DigitalRain.CURSOR_HOME));
        assertEquals(10, frame.split("\n", -1).length);
    }

    @Test
    void eachRowHasExactlyWidthVisibleCells()
    {
        DigitalRain rain = new DigitalRain(30, 8, new Random(7));
        for (int i = 0; i < 100; i++)
        {
            rain.step();
            for (String line : rain.renderFrame().split("\n"))
            {
                String visible = line.replace(DigitalRain.CURSOR_HOME, "").replaceAll("\u001B\\[[0-9;]*m", "");
                assertEquals(30, visible.length());
            }
        }
    }

    @Test
    void rainBecomesVisibleAfterSomeSteps()
    {
        DigitalRain rain = new DigitalRain(40, 12, new Random(1));
        for (int i = 0; i < 200; i++)
        {
            rain.step();
        }
        assertTrue(rain.renderFrame().contains(DigitalRain.HEAD_COLOR));
    }

    @Test
    void rejectsInvalidSize()
    {
        assertThrows(IllegalArgumentException.class, () -> new DigitalRain(0, 10, new Random()));
    }
}
