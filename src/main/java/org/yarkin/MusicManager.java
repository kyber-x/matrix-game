package org.yarkin;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.net.URL;

public class MusicManager
{
    private static final URL MAIN_THEME_PATH = MusicManager.class.getResource("/music/background-theme.wav");

    private Clip mainThemeClip;

    public MusicManager()
    {
    }

    public void startMainTheme()
    {
        try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(MAIN_THEME_PATH))
        {
            if (mainThemeClip != null && mainThemeClip.isRunning())
            {
                return;
            }

            mainThemeClip= AudioSystem.getClip();
            mainThemeClip.open(audioInputStream);
            mainThemeClip.start();
        }
        catch (UnsupportedAudioFileException | IOException | LineUnavailableException e)
        {
            throw new RuntimeException(e);
        }
    }

    public void stopMainTheme()
    {
        mainThemeClip.stop();
    }
}
