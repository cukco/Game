package com.game.doancuoiky;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

public class QuestionPanel {
    private String[] questions = {
        "Tại sao em chọn thuật toán này?",
        "Dataset của em có bao nhiêu records?",
        "Kết quả accuracy 99% - em có tin không?",
        "Code của em O(n²) - tại sao không dùng O(n log n)?",
        "Hệ thống của em deploy ở đâu?"
    };
    private int[] correctAnswers = {2, 2, 1, 1, 1}; // 0 = A, 1 = B, 2 = C
    
    private int currentIdx = -1;
    private float timer = 5.0f;
    
    private Rectangle platA = new Rectangle(100, 200, 100, 50);
    private Rectangle platB = new Rectangle(350, 200, 100, 50);
    private Rectangle platC = new Rectangle(600, 200, 100, 50);
    
    public void showNextQuestion() {
        currentIdx++;
        timer = 5.0f;
        if (currentIdx >= questions.length) currentIdx = questions.length - 1; // max out
    }
    
    public void update(float delta, Rectangle playerRect, THTBoss boss) {
        if (currentIdx == -1) return;
        
        timer -= delta;
        if (timer <= 0) {
            // Time out logic, check where player is standing
            int answer = -1;
            if (playerRect.overlaps(platA)) answer = 0;
            else if (playerRect.overlaps(platB)) answer = 1;
            else if (playerRect.overlaps(platC)) answer = 2;
            
            if (answer == correctAnswers[currentIdx]) {
                GameState.instance.hp += 10;
                boss.takeDamage(80); // To transition phase faster
            } else {
                GameState.instance.hp -= 25; // Wrong answer penalty
            }
            showNextQuestion();
        }
    }
    
    public void render(ShapeRenderer sr) {
        if (currentIdx == -1) return;
        
        // Question area
        sr.setColor(Color.BROWN);
        sr.rect(50, 500, 700, 60);
        
        // Platforms
        sr.setColor(Color.LIGHT_GRAY);
        sr.rect(platA.x, platA.y, platA.width, platA.height);
        sr.rect(platB.x, platB.y, platB.width, platB.height);
        sr.rect(platC.x, platC.y, platC.width, platC.height);
        
        // Timer bar
        sr.setColor(Color.RED);
        sr.rect(200, 450, (timer / 5.0f) * 400, 10);
    }
}
