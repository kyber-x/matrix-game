package org.yarkin;

import java.util.Random;

/**
 * "Digital rain" effect: falling columns of glyphs with a bright head and a fading green trail.
 * Pure frame logic: call {@link #step()} to advance and {@link #renderFrame()} to get the ANSI text.
 */
public class DigitalRain
{
    static final String RESET = "\u001B[0m";
    static final String HEAD_COLOR = "\u001B[1;97m";   // bold bright white
    static final String BRIGHT_GREEN = "\u001B[1;92m";
    static final String GREEN = "\u001B[32m";
    static final String DARK_GREEN = "\u001B[2;32m";
    static final String CURSOR_HOME = "\u001B[H";

    private static final char[] GLYPHS =
            ("ｱｲｳｴｵｶｷｸｹｺｻｼｽｾｿﾀﾁﾂﾃﾄﾅﾆﾇﾈﾉﾊﾋﾌﾍﾎﾏﾐﾑﾒﾓﾔﾕﾖﾗﾘﾙﾚﾛﾜﾝ"
                    + "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ:.=*+-<>¦|").toCharArray();

    private final int width;
    private final int height;
    private final Random random;

    private final char[][] glyphs;
    private final int[] headRow;
    private final int[] trailLength;
    private final int[] speed;
    private long tick;

    public DigitalRain(int width, int height, Random random)
    {
        if (width <= 0 || height <= 0)
        {
            throw new IllegalArgumentException("width and height must be positive");
        }
        this.width = width;
        this.height = height;
        this.random = random;
        this.glyphs = new char[height][width];
        this.headRow = new int[width];
        this.trailLength = new int[width];
        this.speed = new int[width];

        for (int row = 0; row < height; row++)
        {
            for (int col = 0; col < width; col++)
            {
                glyphs[row][col] = randomGlyph();
            }
        }
        for (int col = 0; col < width; col++)
        {
            resetColumn(col);
            // spread the start so columns don't all fall together
            headRow[col] = -random.nextInt(height * 2);
        }
    }

    /** Advances the animation by one tick. */
    public void step()
    {
        tick++;
        for (int col = 0; col < width; col++)
        {
            if (tick % speed[col] != 0)
            {
                continue;
            }
            headRow[col]++;
            if (headRow[col] >= 0 && headRow[col] < height)
            {
                glyphs[headRow[col]][col] = randomGlyph();
            }
            if (headRow[col] - trailLength[col] >= height)
            {
                resetColumn(col);
            }
        }
        // occasional flicker inside trails
        for (int i = 0; i < width / 4 + 1; i++)
        {
            glyphs[random.nextInt(height)][random.nextInt(width)] = randomGlyph();
        }
    }

    /** Returns the whole frame as a string with ANSI colors, starting from the top-left corner. */
    public String renderFrame()
    {
        StringBuilder sb = new StringBuilder(width * height * 8);
        sb.append(CURSOR_HOME);
        for (int row = 0; row < height; row++)
        {
            String currentColor = null;
            for (int col = 0; col < width; col++)
            {
                String color = colorAt(row, col);
                if (color == null)
                {
                    sb.append(' ');
                    continue;
                }
                if (!color.equals(currentColor))
                {
                    sb.append(color);
                    currentColor = color;
                }
                sb.append(glyphs[row][col]);
            }
            sb.append(RESET);
            if (row < height - 1)
            {
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    /** Color of a cell, or null if the cell is empty. */
    String colorAt(int row, int col)
    {
        int distance = headRow[col] - row;
        if (distance < 0 || distance > trailLength[col])
        {
            return null;
        }
        if (distance == 0)
        {
            return HEAD_COLOR;
        }
        int third = Math.max(1, trailLength[col] / 3);
        if (distance <= third)
        {
            return BRIGHT_GREEN;
        }
        if (distance <= third * 2)
        {
            return GREEN;
        }
        return DARK_GREEN;
    }

    private void resetColumn(int col)
    {
        headRow[col] = -random.nextInt(height);
        trailLength[col] = 4 + random.nextInt(Math.max(1, height - 4));
        speed[col] = 1 + random.nextInt(3);
    }

    private char randomGlyph()
    {
        return GLYPHS[random.nextInt(GLYPHS.length)];
    }

    public int getWidth()
    {
        return width;
    }

    public int getHeight()
    {
        return height;
    }
}
