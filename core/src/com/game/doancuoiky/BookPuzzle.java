package com.game.doancuoiky;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.HashMap;
import java.util.Map;

public class BookPuzzle {
    private String[] bookNames = {"Toán cao cấp", "CTDL & GT", "Mạng máy tính", "CSDL", "Lập trình Java", "Kỹ nghệ PM", "AI", "Đồ án"};
    private Rectangle[] books = new Rectangle[8];
    private Rectangle[] slots = new Rectangle[8];
    private Map<Integer, Integer> correctMapping = new HashMap<>();
    private boolean[] bookPlaced = new boolean[8];
    
    // Dragging state
    private int draggingIndex = -1;
    private Vector2 dragOffset = new Vector2();
    
    private boolean isCleared = false;
    private float flashTimer = 0;
    
    public BookPuzzle() {
        // Initialize slots (Semester 1 to 8) at the bottom
        for (int i = 0; i < 8; i++) {
            slots[i] = new Rectangle(50 + i * 90, 50, 80, 40);
            books[i] = new Rectangle(50 + i * 90, 400, 80, 40); // Books at the top initially
            correctMapping.put(i, i); // Simple mapping: book[i] -> slot[i]
            bookPlaced[i] = false;
        }
    }
    
    public void handleInput() {
        if (isCleared) return;
        
        Vector2 mousePos = new Vector2(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY());
        
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            for (int i = 0; i < 8; i++) {
                if (!bookPlaced[i] && books[i].contains(mousePos)) {
                    draggingIndex = i;
                    dragOffset.set(mousePos.x - books[i].x, mousePos.y - books[i].y);
                    break;
                }
            }
        }
        
        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT) && draggingIndex != -1) {
            books[draggingIndex].setPosition(mousePos.x - dragOffset.x, mousePos.y - dragOffset.y);
        }
        
        if (!Gdx.input.isButtonPressed(Input.Buttons.LEFT) && draggingIndex != -1) {
            // Drop logic
            boolean droppedInSlot = false;
            for (int j = 0; j < 8; j++) {
                if (slots[j].contains(mousePos)) {
                    droppedInSlot = true;
                    if (correctMapping.get(draggingIndex) == j) {
                        // Correct
                        books[draggingIndex].setPosition(slots[j].x, slots[j].y);
                        bookPlaced[draggingIndex] = true;
                        checkWinCondition();
                    } else {
                        // Wrong
                        flashTimer = 0.5f;
                        GameState.instance.hp -= 10;
                        // Reset position
                        books[draggingIndex].setPosition(50 + draggingIndex * 90, 400); 
                    }
                    break;
                }
            }
            if (!droppedInSlot) {
                // Reset if dropped nowhere
                books[draggingIndex].setPosition(50 + draggingIndex * 90, 400); 
            }
            
            draggingIndex = -1;
        }
    }
    
    public void render(ShapeRenderer shapeRenderer, float delta) {
        if (flashTimer > 0) {
            flashTimer -= delta;
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        }
        
        // Draw slots
        shapeRenderer.setColor(Color.DARK_GRAY);
        for (int i = 0; i < 8; i++) {
            shapeRenderer.rect(slots[i].x, slots[i].y, slots[i].width, slots[i].height);
        }
        
        // Draw books (placeholder colors)
        for (int i = 0; i < 8; i++) {
            if (i == draggingIndex) shapeRenderer.setColor(Color.YELLOW);
            else if (bookPlaced[i]) shapeRenderer.setColor(Color.GREEN);
            else shapeRenderer.setColor(Color.BROWN);
            
            shapeRenderer.rect(books[i].x, books[i].y, books[i].width, books[i].height);
        }
        
        // Note: Text rendering would use BitmapFont from SpriteBatch, omitted in ShapeRenderer mockup
    }
    
    private void checkWinCondition() {
        for (boolean b : bookPlaced) {
            if (!b) return;
        }
        isCleared = true;
    }
    
    public boolean isCleared() { return isCleared; }
}
