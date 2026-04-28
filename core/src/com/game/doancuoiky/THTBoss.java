package com.game.doancuoiky;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.List;

public class THTBoss {
    private int hp = 1000;
    private Rectangle rect;
    private BossRoomScreen screen;
    
    // Phase 2 mechanic
    private List<Rectangle> papers = new ArrayList<>();
    private float paperSpawnTimer = 0f;
    
    public THTBoss(BossRoomScreen screen) {
        this.screen = screen;
        this.rect = new Rectangle(300, 450, 200, 150); // top center roughly
    }
    
    public void update(float delta, Rectangle playerRect) {
        if (hp <= 700 && hp > 350) {
            // Phase 2 logic: throw falling papers
            paperSpawnTimer += delta;
            if (paperSpawnTimer > 0.5f) {
                paperSpawnTimer = 0;
                papers.add(new Rectangle((float)(Math.random() * 750), 600, 40, 20));
            }
            
            for (int i = papers.size() - 1; i >= 0; i--) {
                Rectangle p = papers.get(i);
                p.y -= 150 * delta;
                if (p.overlaps(playerRect)) {
                    GameState.instance.hp -= 10;
                    papers.remove(i);
                } else if (p.y < -50) {
                    papers.remove(i);
                }
            }
        }
    }
    
    public void render(ShapeRenderer sr) {
        // Draw boss rect if texture fails
        // sr.setColor(Color.RED);
        // sr.rect(rect.x, rect.y, rect.width, rect.height);
        
        // Draw falling papers
        if (hp <= 700 && hp > 350) {
            sr.setColor(Color.WHITE);
            for (Rectangle p : papers) {
                sr.rect(p.x, p.y, p.width, p.height);
            }
        }
    }
    
    public void takeDamage(int dmg) {
        hp -= dmg;
    }
    
    public int getHp() { return hp; }
    public Rectangle getRect() { return rect; }
}
