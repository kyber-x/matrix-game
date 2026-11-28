package org.yarkin;

public class GameController
{
    private final MusicManager musicManager;


    public GameController()
    {
        this.musicManager = new MusicManager();
    }

    public void loadStartingScreen()
    {
        musicManager.startMainTheme();

    }

    public void startGame()
    {
        try
        {
            Thread.sleep(10000);
        }
        catch (InterruptedException e)
        {
            throw new RuntimeException(e);
        }
    }
}
