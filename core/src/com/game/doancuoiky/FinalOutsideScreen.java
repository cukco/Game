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

public class FinalOutsideScreen implements Screen {
    private MainGame game;
    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private OrthographicCamera camera;
    
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    
    // Player
    private Vector2 playerPos;
    private Rectangle playerRect;
    private float playerSpeed = 150f;
    private Animation<TextureRegion> walkDown, walkUp, walkLeft, walkRight;
    private Animation<TextureRegion> currentAnimation;
    private float stateTime;
    
    public FinalOutsideScreen(MainGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);
        
        map = new TmxMapLoader().load("Final Outside.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(map);
        
        loadPlayerAnimations();
        
        playerPos = new Vector2(400, 300); // map center roughly
        playerRect = new Rectangle(playerPos.x, playerPos.y, 32, 48); // Assuming 32x48 sprite size
    }
    
    private void loadPlayerAnimations() {
        // According to specs, load frames 4.png to 25.png
        // I will mock this with simple texture loading if not perfectly aligned in a spritesheet
        // Group into 4 directions (~4-5 frames each)
        // Down: 4,5,6,7,8
        // Up: 9,10,11,12,13
        // Left: 14,15,16,17,18,19
        // Right: 20,21,22,23,24,25
        
        TextureRegion[] downFrames = new TextureRegion[5];
        for(int i=0; i<5; i++) downFrames[i] = new TextureRegion(new Texture(Gdx.files.local("" + (4 + i) + ".png")));
        walkDown = new Animation<>(0.1f, downFrames);
        
        TextureRegion[] upFrames = new TextureRegion[5];
        for(int i=0; i<5; i++) upFrames[i] = new TextureRegion(new Texture(Gdx.files.local("" + (9 + i) + ".png")));
        walkUp = new Animation<>(0.1f, upFrames);
        
        TextureRegion[] leftFrames = new TextureRegion[6];
        for(int i=0; i<6; i++) leftFrames[i] = new TextureRegion(new Texture(Gdx.files.local("" + (14 + i) + ".png")));
        walkLeft = new Animation<>(0.1f, leftFrames);
        
        TextureRegion[] rightFrames = new TextureRegion[6];
        for(int i=0; i<6; i++) rightFrames[i] = new TextureRegion(new Texture(Gdx.files.local("" + (20 + i) + ".png")));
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
        
        drawHUD();
    }
    
    private void handleInput(float delta) {
        float moveX = 0;
        float moveY = 0;
        float speed = playerSpeed;
        
        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) && GameState.instance.stamina > 0) {
            speed *= 1.5f;
            GameState.instance.stamina -= 10 * delta;
        } else if (GameState.instance.stamina < GameState.instance.maxStamina) {
            GameState.instance.stamina += 5 * delta;
        }
        
        boolean isMoving = false;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) { moveX -= speed * delta; currentAnimation = walkLeft; isMoving = true; }
        else if (Gdx.input.isKeyPressed(Input.Keys.D)) { moveX += speed * delta; currentAnimation = walkRight; isMoving = true; }
        else if (Gdx.input.isKeyPressed(Input.Keys.W)) { moveY += speed * delta; currentAnimation = walkUp; isMoving = true; }
        else if (Gdx.input.isKeyPressed(Input.Keys.S)) { moveY -= speed * delta; currentAnimation = walkDown; isMoving = true; }
        
        if (isMoving) stateTime += delta;
        else stateTime = 0;
        
        // Simple collision
        Rectangle nextXRect = new Rectangle(playerPos.x + moveX, playerPos.y, playerRect.width, playerRect.height);
        if (!checkCollision(nextXRect)) playerPos.x += moveX;
        
        Rectangle nextYRect = new Rectangle(playerPos.x, playerPos.y + moveY, playerRect.width, playerRect.height);
        if (!checkCollision(nextYRect)) playerPos.y += moveY;
        
        playerRect.setPosition(playerPos.x, playerPos.y);
        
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
        Rectangle libraryDoor = new Rectangle(800, 1150, 300, 150); // Hardcoded region based on building coords
        if (playerRect.overlaps(libraryDoor)) {
            game.screenTransition.fadeOut(new Tang1Screen(game), 0.5f);
        }
    }
    
    private void drawHUD() {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // HP Bar Background
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(20, Gdx.graphics.getHeight() - 40, 200, 20);
        // HP Bar Foreground
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(20, Gdx.graphics.getHeight() - 40, (GameState.instance.hp / (float)GameState.instance.maxHp) * 200, 20);
        
        // Stamina Bar Background
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(20, Gdx.graphics.getHeight() - 70, 200, 15);
        // Stamina Bar Foreground
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(20, Gdx.graphics.getHeight() - 70, (GameState.instance.stamina / (float)GameState.instance.maxStamina) * 200, 15);
        
        shapeRenderer.end();
    }

    @Override public void resize(int width, int height) { camera.setToOrtho(false, width, height); }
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
