package com.game.doancuoiky;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class DesktopLauncher {
    public static void main (String[] arg) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setForegroundFPS(60);
        config.setTitle("Đồ Án Cuối Kỳ");
        config.setWindowedMode(800, 600);
        
        // This makes sure the app can find the Asset folder natively when run from the Desktop project
        new Lwjgl3Application(new MainGame(), config);
    }
}
