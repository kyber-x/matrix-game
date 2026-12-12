package org.yarkin;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.Random;

public class ConsoleManager
{
    private static final String CLEAR_SCREEN = "\u001B[2J";
    private static final String HIDE_CURSOR = "\u001B[?25l";
    private static final String SHOW_CURSOR = "\u001B[?25h";
    private static final int DEFAULT_WIDTH = 80;
    private static final int DEFAULT_HEIGHT = 24;
    private static final long FRAME_DELAY_MS = 50;

    private final PrintStream out;

    public ConsoleManager()
    {
        this.out = createUtf8Out();
    }

    /** Plays the digital rain animation for the given time, then restores the terminal. */
    public void playDigitalRain(long durationMs)
    {
        int[] size = detectTerminalSize();
        DigitalRain rain = new DigitalRain(size[0], size[1], new Random());

        Thread restoreOnExit = new Thread(this::restoreTerminal);
        Runtime.getRuntime().addShutdownHook(restoreOnExit);

        out.print(HIDE_CURSOR + CLEAR_SCREEN);
        long end = System.currentTimeMillis() + durationMs;
        try
        {
            while (System.currentTimeMillis() < end)
            {
                rain.step();
                out.print(rain.renderFrame());
                out.flush();
                Thread.sleep(FRAME_DELAY_MS);
            }
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
        finally
        {
            restoreTerminal();
            Runtime.getRuntime().removeShutdownHook(restoreOnExit);
        }
    }

    private void restoreTerminal()
    {
        out.print(DigitalRain.RESET + CLEAR_SCREEN + DigitalRain.CURSOR_HOME + SHOW_CURSOR);
        out.flush();
    }

    /** Returns {columns, rows}: from COLUMNS/LINES, then `stty size`, otherwise 80x24. */
    static int[] detectTerminalSize()
    {
        Integer columns = parsePositive(System.getenv("COLUMNS"));
        Integer lines = parsePositive(System.getenv("LINES"));
        if (columns != null && lines != null)
        {
            return new int[]{columns, lines};
        }
        if (!System.getProperty("os.name", "").toLowerCase().contains("win"))
        {
            try
            {
                Process process = new ProcessBuilder("sh", "-c", "stty size < /dev/tty").start();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream())))
                {
                    String line = reader.readLine();
                    if (process.waitFor() == 0 && line != null)
                    {
                        String[] parts = line.trim().split("\\s+");
                        Integer rows = parsePositive(parts[0]);
                        Integer cols = parts.length > 1 ? parsePositive(parts[1]) : null;
                        if (rows != null && cols != null)
                        {
                            return new int[]{cols, rows};
                        }
                    }
                }
            }
            catch (IOException e)
            {
                // `sh`/`stty` is not available (e.g. IDE console): the default size is a valid fallback
                System.err.println("Could not detect terminal size, using "
                        + DEFAULT_WIDTH + "x" + DEFAULT_HEIGHT + ": " + e.getMessage());
            }
            catch (InterruptedException e)
            {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while detecting terminal size", e);
            }
        }
        return new int[]{DEFAULT_WIDTH, DEFAULT_HEIGHT};
    }

    private static Integer parsePositive(String value)
    {
        try
        {
            int parsed = Integer.parseInt(value == null ? "" : value.trim());
            return parsed > 0 ? parsed : null;
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }

    private static PrintStream createUtf8Out()
    {
        try
        {
            return new PrintStream(System.out, false, "UTF-8");
        }
        catch (UnsupportedEncodingException e)
        {
            return System.out;
        }
    }
}
