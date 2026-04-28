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
import java.util.Iterator;
import java.util.List;

public class LabScreen implements Screen {
    private MainGame game;
    private OrthographicCamera camera;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Texture background;
    
    public Vector2 playerPos;
    public Rectangle playerRect;
    
    private WaveManager waveManager;
    private List<Rectangle> bullets = new ArrayList<>();
    private List<ItemDrop> items = new ArrayList<>();
    
    private boolean labCleared = false;
    private Rectangle usbRect;
    
    private float slowMotionTimer = 0f;
    private float stunTimer = 0f;
    private float revealTimer = 0f;
    
    public LabScreen(MainGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        try {
            background = new Texture(Gdx.files.local("Lab.jpg"));
        } catch(Exception e) {
            // fallback
        }
        playerPos = new Vector2(400, 300);
        playerRect = new Rectangle(playerPos.x, playerPos.y, 32, 48);
        
        waveManager = new WaveManager(this);
    }

    @Override
    public void render(float delta) {
        if (slowMotionTimer > 0) {
            delta *= 0.5f; // Slow motion effect
            slowMotionTimer -= delta;
        }
        if (stunTimer > 0) {
            stunTimer -= delta;
        }
        if (revealTimer > 0) revealTimer -= delta;
        
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        handleInput(delta);
        updateCombat(delta);
        
        batch.setProjectionMatrix(camera.combined);
        if (background != null) {
            batch.begin();
            batch.setColor(waveManager.isDarkWave() ? 0.3f : 1f, waveManager.isDarkWave() ? 0.3f : 1f, waveManager.isDarkWave() ? 0.3f : 1f, 1f);
            batch.draw(background, 0, 0, 800, 600);
            batch.setColor(Color.WHITE);
            batch.end();
        }
        
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Draw Items
        for (ItemDrop item : items) {
            if (item.type == 0) shapeRenderer.setColor(Color.YELLOW); // Coffee
            else if (item.type == 1) shapeRenderer.setColor(Color.GREEN); // Energy
            else shapeRenderer.setColor(Color.BROWN); // Kho ga
            shapeRenderer.rect(item.rect.x, item.rect.y, item.rect.width, item.rect.height);
        }
        
        // Draw Player
        shapeRenderer.setColor(Color.BLUE);
        shapeRenderer.rect(playerPos.x, playerPos.y, playerRect.width, playerRect.height);
        
        // Draw Bullets
        shapeRenderer.setColor(Color.YELLOW);
        for(Rectangle b : bullets) shapeRenderer.rect(b.x, b.y, b.width, b.height);
        
        // Render Wave
        if (!labCleared) {
            waveManager.render(shapeRenderer, delta, revealTimer > 0);
        } else if (usbRect != null) {
            shapeRenderer.setColor(Color.WHITE);
            shapeRenderer.rect(usbRect.x, usbRect.y, usbRect.width, usbRect.height);
        }
        
        shapeRenderer.end();
    }
    
    private void handleInput(float delta) {
        float speed = 150f;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) playerPos.x -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) playerPos.x += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) playerPos.y += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) playerPos.y -= speed * delta;
        playerRect.setPosition(playerPos.x, playerPos.y);
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            bullets.add(new Rectangle(playerPos.x + 16, playerPos.y + 48, 5, 10)); // simple upwards bullet
        }
        
        // Skills
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q) && GameState.instance.hasNao) slowMotionTimer = 3f;
        if (Gdx.input.isKeyJustPressed(Input.Keys.E) && GameState.instance.hasUsb) stunTimer = 2f;
        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) revealTimer = 5f;
        
        // Pickups
        for (Iterator<ItemDrop> it = items.iterator(); it.hasNext();) {
            ItemDrop item = it.next();
            if (playerRect.overlaps(item.rect)) {
                if(item.type == 0) GameState.instance.stamina = Math.min(100, GameState.instance.stamina + 30);
                if(item.type == 1) GameState.instance.stamina = Math.min(100, GameState.instance.stamina + 40);
                if(item.type == 2) GameState.instance.hp = Math.min(100, GameState.instance.hp + 25);
                it.remove();
            }
        }
        
        // Level complete condition
        if (labCleared && usbRect != null && playerRect.overlaps(usbRect)) {
            GameState.instance.hasUsb = true;
            GameState.instance.labCleared = true;
            game.screenTransition.fadeOut(new BossRoomScreen(game), 1.0f);
        }
    }
    
    private void updateCombat(float delta) {
        if (labCleared) return;
        
        // Update bullets
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Rectangle b = bullets.get(i);
            b.y += 400 * delta;
            boolean hit = waveManager.checkBulletCollision(b);
            if (hit || b.y > 600) {
                bullets.remove(i);
            }
        }
        
        waveManager.update(delta, playerRect, isStunned());
        if (waveManager.isAllCleared()) {
            labCleared = true;
            usbRect = new Rectangle(380, 280, 40, 40);
        }
    }
    
    public void dropItem(float x, float y) {
        if (Math.random() < 0.3) {
            int type = (int)(Math.random() * 3);
            items.add(new ItemDrop(x, y, type));
        }
    }
    
    public boolean isStunned() {
        return stunTimer > 0;
    }

    class ItemDrop {
        Rectangle rect;
        int type; // 0=coffee, 1=energy, 2=khoga
        public ItemDrop(float x, float y, int type) {
            rect = new Rectangle(x, y, 15, 15);
            this.type = type;
        }
    }

    @Override public void resize(int w, int h) { camera.setToOrtho(false, w, h); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override 
    public void dispose() {
        if(background != null) background.dispose();
        batch.dispose();
        shapeRenderer.dispose();
    }
}
