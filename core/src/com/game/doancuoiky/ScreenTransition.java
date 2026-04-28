package com.game.doancuoiky;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class ScreenTransition {
    private ShapeRenderer shapeRenderer;
    private float alpha = 0f;
    private boolean isFadingOut = false;
    private boolean isFadingIn = false;
    private float fadeDuration;
    private float fadeTimer = 0f;
    private Screen nextScreen;
    private MainGame game;

    public ScreenTransition(MainGame game) {
        this.game = game;
        this.shapeRenderer = new ShapeRenderer();
    }

    public void fadeOut(Screen next, float duration) {
        this.nextScreen = next;
        this.fadeDuration = duration;
        this.fadeTimer = 0f;
        this.isFadingOut = true;
        this.isFadingIn = false;
        this.alpha = 0f;
    }

    public void fadeIn(float duration) {
        this.fadeDuration = duration;
        this.fadeTimer = 0f;
        this.isFadingIn = true;
        this.isFadingOut = false;
        this.alpha = 1f;
    }

    public void render(float delta) {
        if (!isFadingOut && !isFadingIn) return;

        fadeTimer += delta;
        float progress = Math.min(fadeTimer / fadeDuration, 1f);

        if (isFadingOut) {
            alpha = progress;
            if (progress >= 1f) {
                isFadingOut = false;
                if (nextScreen != null) {
                    game.setScreen(nextScreen);
                    fadeIn(fadeDuration); // Automatically fade in after switching screen
                }
            }
        } else if (isFadingIn) {
            alpha = 1f - progress;
            if (progress >= 1f) {
                isFadingIn = false;
            }
        }

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(new Color(0, 0, 0, alpha));
        shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }
    
    public void dispose() {
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
    }
}
