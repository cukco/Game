package com.game.doancuoiky;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WaveManager {
    private int currentWave = 1;
    private List<BaseEnemy> enemies = new ArrayList<>();
    private LabScreen lab;
    private boolean allCleared = false;
    
    public WaveManager(LabScreen lab) {
        this.lab = lab;
        startWave(1);
    }
    
    public void startWave(int wave) {
        enemies.clear();
        currentWave = wave;
        
        if (wave == 1) {
            spawnNPE(5);
        } else if (wave == 2) {
            spawnNPE(3);
            spawnSyntaxErr(2);
        } else if (wave == 3) {
            spawnInfLoop(1);
            spawnNPE(4);
        } else if (wave == 4) {
            spawnInfLoop(2);
            spawnSyntaxErr(2);
        } else if (wave == 5) {
            spawnStackOverflow(400, 500, 1);
        }
    }
    
    private void spawnNPE(int count) {
        for(int i=0; i<count; i++) enemies.add(new NullPointerEnemy(Math.random()*700+50, Math.random()*200+400));
    }
    private void spawnSyntaxErr(int count) {
        for(int i=0; i<count; i++) enemies.add(new SyntaxErrorEnemy(Math.random()*700+50, Math.random()*200+400));
    }
    private void spawnInfLoop(int count) {
        for(int i=0; i<count; i++) enemies.add(new InfiniteLoopEnemy(Math.random()*700+50, Math.random()*200+400));
    }
    public void spawnStackOverflow(double x, double y, int size) {
        enemies.add(new StackOverflowEnemy(x, y, size, this));
    }
    
    public void update(float delta, Rectangle playerRect, boolean isStunned) {
        if (isStunned) return;
        
        List<BaseEnemy> newEnemies = new ArrayList<>();
        
        for (Iterator<BaseEnemy> it = enemies.iterator(); it.hasNext();) {
            BaseEnemy e = it.next();
            e.update(delta, playerRect);
            if (e.getRect().overlaps(playerRect)) {
                GameState.instance.hp -= e.getDamage();
            }
            
            if (e.isDead()) {
                lab.dropItem(e.getRect().x, e.getRect().y);
                if (e instanceof StackOverflowEnemy && ((StackOverflowEnemy)e).getSize() < 2) {
                    ((StackOverflowEnemy)e).split(newEnemies);
                }
                it.remove();
            }
        }
        
        enemies.addAll(newEnemies);
        
        if (enemies.isEmpty()) {
            if (currentWave < 5) startWave(currentWave + 1);
            else allCleared = true;
        }
    }
    
    public void render(ShapeRenderer sr, float delta, boolean reveal) {
        for (BaseEnemy e : enemies) {
            e.render(sr, reveal);
        }
    }
    
    public boolean checkBulletCollision(Rectangle bullet) {
        for (BaseEnemy e : enemies) {
            if (e.getRect().overlaps(bullet)) {
                e.takeDamage(10);
                return true;
            }
        }
        return false;
    }
    
    public boolean isDarkWave() { return currentWave == 4; }
    public boolean isAllCleared() { return allCleared; }
}

abstract class BaseEnemy {
    protected float hp;
    protected Rectangle rect;
    protected float damage;
    
    public BaseEnemy(double x, double y, float w, float h, float hp, float damage) {
        this.rect = new Rectangle((float)x, (float)y, w, h);
        this.hp = hp;
        this.damage = damage;
    }
    
    public abstract void update(float delta, Rectangle playerRect);
    public abstract void render(ShapeRenderer sr, boolean reveal);
    
    public void takeDamage(float d) { hp -= d; }
    public boolean isDead() { return hp <= 0; }
    public Rectangle getRect() { return rect; }
    public float getDamage() { return damage; }
}

class NullPointerEnemy extends BaseEnemy {
    public NullPointerEnemy(double x, double y) {
        super(x, y, 20, 20, 30, 10);
    }
    @Override public void update(float delta, Rectangle playerRect) {
        Vector2 dir = new Vector2(playerRect.x - rect.x, playerRect.y - rect.y).nor();
        rect.x += dir.x * 50 * delta;
        rect.y += dir.y * 50 * delta;
    }
    @Override public void render(ShapeRenderer sr, boolean reveal) {
        sr.setColor(Color.RED);
        sr.rect(rect.x, rect.y, rect.width, rect.height);
    }
}

class SyntaxErrorEnemy extends BaseEnemy {
    public SyntaxErrorEnemy(double x, double y) {
        super(x, y, 20, 20, 25, 5); // Projects not fully implemented here due to space, using contact damage
    }
    @Override public void update(float delta, Rectangle playerRect) {
        // Keeps distance
        float dist = Vector2.dst(rect.x, rect.y, playerRect.x, playerRect.y);
        if (dist < 200) {
            Vector2 dir = new Vector2(rect.x - playerRect.x, rect.y - playerRect.y).nor();
            rect.x += dir.x * 30 * delta;
            rect.y += dir.y * 30 * delta;
        }
    }
    @Override public void render(ShapeRenderer sr, boolean reveal) {
        sr.setColor(Color.ORANGE);
        sr.rect(rect.x, rect.y, rect.width, rect.height);
    }
}

class InfiniteLoopEnemy extends BaseEnemy {
    public InfiniteLoopEnemy(double x, double y) {
        super(x, y, 40, 40, 80, 20);
    }
    private Vector2 vel = new Vector2(100, 100);
    @Override public void update(float delta, Rectangle playerRect) {
        rect.x += vel.x * delta;
        rect.y += vel.y * delta;
        if(rect.x < 0 || rect.x > 800 - rect.width) vel.x = -vel.x;
        if(rect.y < 0 || rect.y > 600 - rect.height) vel.y = -vel.y;
    }
    @Override public void render(ShapeRenderer sr, boolean reveal) {
        sr.setColor(Color.PURPLE);
        sr.circle(rect.x + 20, rect.y + 20, 20);
    }
}

class StackOverflowEnemy extends BaseEnemy {
    private WaveManager manager;
    private int splitSize;
    public StackOverflowEnemy(double x, double y, int splitSize, WaveManager manager) {
        super(x, y, 60 / splitSize, 60 / splitSize, 100 / splitSize, 30 / splitSize);
        this.splitSize = splitSize;
        this.manager = manager;
    }
    @Override public void update(float delta, Rectangle playerRect) {
        Vector2 dir = new Vector2(playerRect.x - rect.x, playerRect.y - rect.y).nor();
        rect.x += dir.x * (40 * splitSize) * delta;
        rect.y += dir.y * (40 * splitSize) * delta;
    }
    @Override public void render(ShapeRenderer sr, boolean reveal) {
        sr.setColor(Color.FIREBRICK);
        sr.rect(rect.x, rect.y, rect.width, rect.height);
    }
    public int getSize() { return splitSize; }
    public void split(List<BaseEnemy> newEnemies) {
        newEnemies.add(new StackOverflowEnemy(rect.x - 20, rect.y, splitSize + 1, manager));
        newEnemies.add(new StackOverflowEnemy(rect.x + 20, rect.y, splitSize + 1, manager));
    }
}
