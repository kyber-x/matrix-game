package org.yarkin;

public class Main
{
    public static void main(String[] args)
    {
        GameController gameController = new GameController();
        gameController.loadStartingScreen();

        gameController.startGame();
    }
}