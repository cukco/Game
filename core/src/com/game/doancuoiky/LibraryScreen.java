package com.game.doancuoiky;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

public class LibraryScreen implements Screen {
    private MainGame game;
    private OrthographicCamera camera;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Texture background;
    
    private Vector2 playerPos;
    private Rectangle playerRect;
    
    // Boss
    private boolean bossSpawned = false;
    private Rectangle bossRect;
    private int bossHp = 500;
    private List<Rectangle> projectiles = new ArrayList<>();
    private List<Rectangle> bullets = new ArrayList<>();
    private float bossFireTimer = 0f;
    private boolean bossDefeated = false;
    private Rectangle artifactRect;

    private BookPuzzle puzzle;
    
    public LibraryScreen(MainGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        try {
            background = new Texture(Gdx.files.local("Library1.jpg"));
        } catch(Exception e) {
            // fallback
        }
        playerPos = new Vector2(400, 100);
        playerRect = new Rectangle(playerPos.x, playerPos.y, 32, 48);
        puzzle = new BookPuzzle();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        handleInput(delta);
        updateBoss(delta);
        
        batch.setProjectionMatrix(camera.combined);
        if (background != null) {
            batch.begin();
            batch.draw(background, 0, 0, 800, 600);
            batch.end();
        }
        
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Draw Player
        shapeRenderer.setColor(Color.BLUE);
        shapeRenderer.rect(playerPos.x, playerPos.y, playerRect.width, playerRect.height);
        
        if (!puzzle.isCleared()) {
            puzzle.render(shapeRenderer, delta);
        } else if (bossSpawned && !bossDefeated) {
            // Draw Boss
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.rect(bossRect.x, bossRect.y, bossRect.width, bossRect.height);
            
            // Draw Projectiles
            shapeRenderer.setColor(Color.BROWN);
            for(Rectangle p : projectiles) shapeRenderer.rect(p.x, p.y, p.width, p.height);
            
            // Draw Bullets
            shapeRenderer.setColor(Color.YELLOW);
            for(Rectangle b : bullets) shapeRenderer.rect(b.x, b.y, b.width, b.height);
        }
        
        if (bossDefeated && artifactRect != null) {
            shapeRenderer.setColor(Color.CYAN);
            shapeRenderer.circle(artifactRect.x, artifactRect.y, 20);
        }
        
        shapeRenderer.end();
    }
    
    private void handleInput(float delta) {
        if (!puzzle.isCleared()) {
            puzzle.handleInput();
            if (puzzle.isCleared()) {
                bossSpawned = true;
                bossRect = new Rectangle(400, 500, 64, 64);
            }
            return;
        }
        
        float speed = 150f;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) playerPos.x -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) playerPos.x += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) playerPos.y += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) playerPos.y -= speed * delta;
        playerRect.setPosition(playerPos.x, playerPos.y);
        
        if (bossSpawned && !bossDefeated && Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            bullets.add(new Rectangle(playerPos.x + 16, playerPos.y + 48, 5, 10));
        }
        
        if (bossDefeated && artifactRect != null) {
            if (playerRect.overlaps(artifactRect)) {
                GameState.instance.hasNao = true;
                GameState.instance.libraryCleared = true;
                game.screenTransition.fadeOut(new LabScreen(game), 1.0f);
            }
        }
    }
    
    private void updateBoss(float delta) {
        if (!bossSpawned || bossDefeated) return;
        
        // Move boss toward player slowly
        Vector2 bossDir = new Vector2(playerPos.x - bossRect.x, playerPos.y - bossRect.y).nor();
        bossRect.x += bossDir.x * 50 * delta;
        bossRect.y += bossDir.y * 50 * delta;
        
        bossFireTimer += delta;
        if (bossFireTimer > 2.0f) {
            bossFireTimer = 0;
            projectiles.add(new Rectangle(bossRect.x + 32, bossRect.y, 15, 20));
        }
        
        for (int i = projectiles.size() -1; i >= 0; i--) {
            Rectangle p = projectiles.get(i);
            p.y -= 100 * delta;
            if (p.overlaps(playerRect)) {
                GameState.instance.hp -= 15;
                projectiles.remove(i);
            }
        }
        
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Rectangle b = bullets.get(i);
            b.y += 300 * delta;
            if (b.overlaps(bossRect)) {
                bossHp -= 20;
                bullets.remove(i);
                if (bossHp <= 0) {
                    bossDefeated = true;
                    artifactRect = new Rectangle(bossRect.x, bossRect.y, 40, 40);
                }
            }
        }
    }

    @Override public void resize(int w, int h) { camera.setToOrtho(false, w, h); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override 
    public void dispose() {
        if(background!=null) background.dispose();
        batch.dispose();
        shapeRenderer.dispose();
    }
}
