package com.example.casper.jnuexperiment2025.dataop;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;

public class Submarine {
    private Bitmap bitmap;
    private int x, y, width, height;

    public Submarine(Bitmap bitmap, int screenWidth, int screenHeight) {
        this.bitmap = bitmap;
        this.width = bitmap.getWidth();
        this.height = bitmap.getHeight();
        this.x = screenWidth/2 - width/2;
        this.y = screenHeight - height - 50;
    }

    public void update(int touchX) {
        x = touchX - width/2;
    }

    public void draw(Canvas canvas) {
        canvas.drawBitmap(bitmap, x, y, null);
    }

    public Rect getRect() {
        return new Rect(x, y, x + width, y + height);
    }
}