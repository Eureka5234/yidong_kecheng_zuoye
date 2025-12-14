package com.example.casper.jnuexperiment2025.dataop;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;

public class Bomb {
    private Bitmap bitmap;
    private int x, y;
    private int width, height;
    private int speed = 5;
    private boolean visible = true;

    public Bomb(Bitmap bitmap, int x, int y) {
        this.bitmap = bitmap;
        this.x = x;
        this.y = y;
        this.width = bitmap.getWidth();
        this.height = bitmap.getHeight();
    }

    public void update() { y += speed; }

    public void draw(Canvas canvas) {
        if (visible) canvas.drawBitmap(bitmap, x, y, null);
    }

    public Rect getRect() {
        return new Rect(x, y, x + width, y + height);
    }

    public boolean isVisible() { return visible && y < 2000; }
    public void setSpeed(int speed) { this.speed = speed; }
}