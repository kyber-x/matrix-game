package org.yarkin;

public class GameController
{
    private static final long RAIN_DURATION_MS = 10000;

    private final MusicManager musicManager;
    private final ConsoleManager consoleManager;


    public GameController()
    {
        this.musicManager = new MusicManager();
        this.consoleManager = new ConsoleManager();
    }

    public void loadStartingScreen()
    {
        musicManager.startMainTheme();

    }

    public void startGame()
    {
        consoleManager.playDigitalRain(RAIN_DURATION_MS);
    }
}
