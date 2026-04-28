package com.game.doancuoiky;

public class GameState {
    public static GameState instance = new GameState();
    
    // Player stats
    public int hp = 100;
    public int maxHp = 100;
    public int stamina = 100;
    public int maxStamina = 100;
    
    // Artifacts collected
    public boolean hasNao = false;
    public boolean hasUsb = false;
    public int coffeeCount = 0;
    
    // Progress
    public boolean libraryCleared = false;
    public boolean labCleared = false;
    
    // Screen transition
    public String previousScreen = "";
    
    private GameState() {}
}
