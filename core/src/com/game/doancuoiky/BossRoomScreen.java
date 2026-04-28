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
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;

public class BossRoomScreen implements Screen {
    private MainGame game;
    private OrthographicCamera camera;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private Texture background;
    private Texture bossSprite;
    
    private Vector2 playerPos;
    private Rectangle playerRect;
    
    private THTBoss boss;
    private QuestionPanel questionPanel;
    
    private int phase = 0; // 0=Intro, 1=P1, 2=P2, 3=P3, 4=Victory
    private int introDialogueIndex = 0;
    private String[] introText = {
        "...Em đã đến.",
        "Bây giờ... hãy bảo vệ đồ án của em."
    };
    
    // Scene2D for Phase 3 TextField
    private Stage stage;
    private TextField textField;
    
    private float slowMotionTimer = 0;
    
    public BossRoomScreen(MainGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        try {
            background = new Texture(Gdx.files.local("Boss Room.jpg"));
            bossSprite = new Texture(Gdx.files.local("Boss THT.png"));
        } catch(Exception e) {
            // fallback
        }
        playerPos = new Vector2(400, 100);
        playerRect = new Rectangle(playerPos.x, playerPos.y, 32, 48);
        
        boss = new THTBoss(this);
        questionPanel = new QuestionPanel();
        
        // Scene2D Setup for Phase 3
        stage = new Stage();
        Skin skin = new Skin(); 
        // Note: Realistically needs an explicit skin to load (e.g. uiskin.json)
        // For a mock, creating an empty skin might crash TextField, so using try/catch
        try {
            skin.add("default-font", new com.badlogic.gdx.graphics.g2d.BitmapFont());
            TextField.TextFieldStyle defaultStyle = new TextField.TextFieldStyle();
            defaultStyle.font = skin.getFont("default-font");
            defaultStyle.fontColor = Color.WHITE;
            skin.add("default", defaultStyle);
            textField = new TextField("", skin);
            textField.setPosition(300, 300);
            textField.setSize(200, 40);
            textField.setVisible(false);
            stage.addActor(textField);
            Gdx.input.setInputProcessor(stage);
        } catch (Exception e) {}
    }

    @Override
    public void render(float delta) {
        if (slowMotionTimer > 0) {
            delta *= 0.5f;
            slowMotionTimer -= delta;
        }
        
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        handleInput(delta);
        
        if (phase >= 1 && phase <= 2) {
            questionPanel.update(delta, playerRect, boss);
            boss.update(delta, playerRect);
        }
        
        // Render
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (background != null) batch.draw(background, 0, 0, 800, 600);
        
        if (bossSprite != null && phase < 4) {
            if (phase == 2) batch.setColor(Color.DARK_GRAY);
            batch.draw(bossSprite, boss.getRect().x, boss.getRect().y, boss.getRect().width, boss.getRect().height);
            batch.setColor(Color.WHITE);
        }
        batch.end();
        
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Player
        shapeRenderer.setColor(Color.BLUE);
        shapeRenderer.rect(playerPos.x, playerPos.y, playerRect.width, playerRect.height);
        
        if (phase == 0) {
            // Cutscene Dialogue Box
            shapeRenderer.setColor(Color.DARK_GRAY);
            shapeRenderer.rect(100, 100, 600, 100);
        } else if (phase >= 1 && phase <= 2) {
            questionPanel.render(shapeRenderer);
            boss.render(shapeRenderer);
        } else if (phase == 3) {
            // Phase 3 Puzzle render mock
            shapeRenderer.setColor(Color.BLACK);
            shapeRenderer.rect(200, 400, 400, 150);
        } else if (phase == 4) {
            // Victory screen
            shapeRenderer.setColor(Color.WHITE);
            shapeRenderer.rect(0, 0, 800, 600);
        }
        shapeRenderer.end();
        
        if (phase == 3 && stage != null) {
            stage.act(delta);
            stage.draw();
        }
        
        checkPhaseTransitions();
    }
    
    private void handleInput(float delta) {
        if (phase == 0) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                introDialogueIndex++;
                if (introDialogueIndex >= introText.length) {
                    phase = 1;
                    questionPanel.showNextQuestion();
                }
            }
            return;
        }
        
        if (phase == 4) return;
        
        float speed = 150f;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) playerPos.x -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) playerPos.x += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) playerPos.y -= speed * delta; // Reversed mock or simple mapping
        if (Gdx.input.isKeyPressed(Input.Keys.S)) playerPos.y -= speed * delta;
        
        // Artifact usage
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q) && GameState.instance.hasNao) slowMotionTimer = 3f;
        if (Gdx.input.isKeyJustPressed(Input.Keys.E) && GameState.instance.hasUsb && phase < 3) {
            // Skip question
            boss.takeDamage(100);
            questionPanel.showNextQuestion();
        }
        
        if (phase == 3 && textField != null) {
            // Phase 3 input check
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                String ans = textField.getText().trim().toUpperCase();
                if ("PASS".equals(ans) || "GRADUATE".equals(ans)) {
                    phase = 4;
                } else if ("IDK".equals(ans)) {
                    GameState.instance.hp -= 30;
                } else if ("HELP".equals(ans)) {
                    GameState.instance.hp -= 20;
                } else {
                    GameState.instance.hp -= 30;
                }
                textField.setText("");
            }
        }
        
        playerRect.setPosition(playerPos.x, playerPos.y);
    }
    
    private void checkPhaseTransitions() {
        if (phase == 1 && boss.getHp() <= 700) {
            phase = 2;
        } else if (phase == 2 && boss.getHp() <= 350) {
            phase = 3;
            if (textField != null) textField.setVisible(true);
        }
    }

    @Override public void resize(int w, int h) { camera.setToOrtho(false, w, h); if(stage!=null) stage.getViewport().update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override 
    public void dispose() {
        if(background!=null) background.dispose();
        if(bossSprite!=null) bossSprite.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        if(stage!=null) stage.dispose();
    }
}
