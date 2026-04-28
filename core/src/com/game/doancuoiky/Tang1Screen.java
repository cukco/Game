package com.game.doancuoiky;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

public class Tang1Screen implements Screen {
    private MainGame game;
    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private OrthographicCamera camera;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    
    private Vector2 playerPos;
    private Rectangle playerRect;
    private float playerSpeed = 150f;
    private Animation<TextureRegion> walkDown, walkUp, walkLeft, walkRight;
    private Animation<TextureRegion> currentAnimation;
    private float stateTime;

    // Items and NPCs
    private List<Rectangle> coffees = new ArrayList<>();
    private Rectangle noteItem;
    private boolean showNote = false;
    
    public Tang1Screen(MainGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);
        
        map = new TmxMapLoader().load("tang1.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(map);
        
        loadPlayerAnimations();
        
        playerPos = new Vector2(350, 150); // Mocks
        playerRect = new Rectangle(playerPos.x, playerPos.y, 32, 48);
        
        coffees.add(new Rectangle(300, 300, 20, 20));
        noteItem = new Rectangle(500, 350, 30, 20);
    }
    
    private void loadPlayerAnimations() {
        TextureRegion[] downFrames = new TextureRegion[5];
        for(int i=0; i<5; i++) downFrames[i] = new TextureRegion(new Texture(Gdx.files.internal("" + (4 + i) + ".png")));
        walkDown = new Animation<>(0.1f, downFrames);
        
        TextureRegion[] upFrames = new TextureRegion[5];
        for(int i=0; i<5; i++) upFrames[i] = new TextureRegion(new Texture(Gdx.files.internal("" + (9 + i) + ".png")));
        walkUp = new Animation<>(0.1f, upFrames);
        
        TextureRegion[] leftFrames = new TextureRegion[6];
        for(int i=0; i<6; i++) leftFrames[i] = new TextureRegion(new Texture(Gdx.files.internal("" + (14 + i) + ".png")));
        walkLeft = new Animation<>(0.1f, leftFrames);
        
        TextureRegion[] rightFrames = new TextureRegion[6];
        for(int i=0; i<6; i++) rightFrames[i] = new TextureRegion(new Texture(Gdx.files.internal("" + (20 + i) + ".png")));
        walkRight = new Animation<>(0.1f, rightFrames);
        
        currentAnimation = walkDown;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        handleInput(delta);
        
        camera.position.set(playerPos.x, playerPos.y, 0);
        camera.update();
        mapRenderer.setView(camera);
        mapRenderer.render();
        
        TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, true);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(currentFrame, playerPos.x, playerPos.y);
        batch.end();
        
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Draw NPCs
        shapeRenderer.setColor(Color.GRAY);
        shapeRenderer.rect(400, 400, 40, 20);
        shapeRenderer.rect(200, 200, 40, 20);
        
        // Draw items
        shapeRenderer.setColor(Color.YELLOW);
        for (Rectangle coffee : coffees) {
            shapeRenderer.circle(coffee.x + 10, coffee.y + 10, 10);
        }
        
        if (noteItem != null) {
            shapeRenderer.setColor(Color.WHITE);
            shapeRenderer.rect(noteItem.x, noteItem.y, noteItem.width, noteItem.height);
        }
        shapeRenderer.end();
        
        if (showNote) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.DARK_GRAY);
            shapeRenderer.rect(camera.position.x - 200, camera.position.y - 150, 400, 50);
            shapeRenderer.end();
        }
    }
    
    private void handleInput(float delta) {
        float moveX = 0, moveY = 0;
        
        boolean isMoving = false;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) { moveX -= playerSpeed * delta; currentAnimation = walkLeft; isMoving = true; }
        else if (Gdx.input.isKeyPressed(Input.Keys.D)) { moveX += playerSpeed * delta; currentAnimation = walkRight; isMoving = true; }
        else if (Gdx.input.isKeyPressed(Input.Keys.W)) { moveY += playerSpeed * delta; currentAnimation = walkUp; isMoving = true; }
        else if (Gdx.input.isKeyPressed(Input.Keys.S)) { moveY -= playerSpeed * delta; currentAnimation = walkDown; isMoving = true; }
        
        if (isMoving) stateTime += delta;
        else stateTime = 0;
        
        // Collision
        Rectangle nextXRect = new Rectangle(playerPos.x + moveX, playerPos.y, playerRect.width, playerRect.height);
        if (!checkCollision(nextXRect)) playerPos.x += moveX;
        
        Rectangle nextYRect = new Rectangle(playerPos.x, playerPos.y + moveY, playerRect.width, playerRect.height);
        if (!checkCollision(nextYRect)) playerPos.y += moveY;
        
        playerRect.setPosition(playerPos.x, playerPos.y);
        
        // Items collection
        for (int i = coffees.size() - 1; i >= 0; i--) {
            if (playerRect.overlaps(coffees.get(i))) {
                GameState.instance.stamina = Math.min(GameState.instance.maxStamina, GameState.instance.stamina + 30);
                GameState.instance.coffeeCount++;
                coffees.remove(i);
            }
        }
        
        if (noteItem != null && playerRect.overlaps(noteItem)) {
            showNote = true;
        } else {
            showNote = false;
        }
        
        checkTriggers();
    }
    
    private boolean checkCollision(Rectangle rect) {
        MapLayer collisionLayer = map.getLayers().get("Object Layer 1");
        if (collisionLayer == null) return false;
        
        MapObjects objects = collisionLayer.getObjects();
        for (MapObject object : objects) {
            if (object instanceof RectangleMapObject) {
                Rectangle r = ((RectangleMapObject) object).getRectangle();
                if (r.overlaps(rect)) return true;
            }
        }
        return false;
    }

    private void checkTriggers() {
        Rectangle exitOutside = new Rectangle(300, 300, 100, 100); // Stage2 left object area
        Rectangle enterLibrary = new Rectangle(650, 300, 100, 100); // Stage2 right object area
        
        if (playerRect.overlaps(exitOutside)) {
            game.screenTransition.fadeOut(new FinalOutsideScreen(game), 0.5f);
        } else if (playerRect.overlaps(enterLibrary)) {
            game.screenTransition.fadeOut(new LibraryScreen(game), 0.5f);
        }
    }

    @Override public void resize(int w, int h) { camera.setToOrtho(false, w, h); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override 
    public void dispose() {
        map.dispose();
        mapRenderer.dispose();
        batch.dispose();
        shapeRenderer.dispose();
    }
}
