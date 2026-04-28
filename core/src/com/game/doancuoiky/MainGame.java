package com.game.doancuoiky;

import com.badlogic.gdx.Game;

public class MainGame extends Game {
    public ScreenTransition screenTransition;

    @Override
    public void create() {
        screenTransition = new ScreenTransition(this);
        setScreen(new FinalOutsideScreen(this));
    }

    @Override
    public void render() {
        super.render();
        // Render transition on top of everything
        if (screenTransition != null) {
            screenTransition.render(com.badlogic.gdx.Gdx.graphics.getDeltaTime());
        }
    }
    
    @Override
    public void dispose() {
        super.dispose();
        if (screenTransition != null) {
            screenTransition.dispose();
        }
    }
}
