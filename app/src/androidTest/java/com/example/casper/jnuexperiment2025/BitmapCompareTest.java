package com.example.casper.jnuexperiment2025;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

// 验证图片内容是否一致（需要Android环境）
@RunWith(AndroidJUnit4.class)
public class BitmapCompareTest {

    @Test
    public void testBitmapContentIsIdentical() {
        Context context = ApplicationProvider.getApplicationContext();

        // 1. 加载两张**应该相同**的图片 (例如，同一张图片加载两次)
        Bitmap bitmap1 = BitmapFactory.decodeResource(context.getResources(), R.drawable.jnu_logo);
        Bitmap bitmap2 = BitmapFactory.decodeResource(context.getResources(), R.drawable.jnu_logo);

        // 验证1: 不是同一个对象，但内容应相同
        assertNotSame("两个Bitmap不应是同一个对象", bitmap1, bitmap2);

        // 验证2: 宽高一致
        assertEquals("宽度应相同", bitmap1.getWidth(), bitmap2.getWidth());
        assertEquals("高度应相同", bitmap1.getHeight(), bitmap2.getHeight());

        // 验证3: (关键) 比较所有像素点是否完全相同
        assertTrue("两张图片的像素内容应完全相同", compareBitmapByPixel(bitmap1, bitmap2));
    }

    @Test
    public void testBitmapContentIsDifferent() {
        Context context = ApplicationProvider.getApplicationContext();

        // 加载两张**明显不同**的图片
        Bitmap bitmapA = BitmapFactory.decodeResource(context.getResources(), R.drawable.jnu_logo);
        // 创建一个纯色Bitmap作为对比
        Bitmap bitmapB = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapB);
        canvas.drawColor(Color.RED);

        // 验证：两张不同的图片，内容比较应返回false
        assertFalse("不同的图片内容应不同", compareBitmapByPixel(bitmapA, bitmapB));
    }

    /**
     * 核心方法：通过逐像素对比，验证两张Bitmap的内容是否完全相同。
     * 这是验证“图片一致”而不仅是“ID一致”的关键。
     */
    private boolean compareBitmapByPixel(Bitmap bmp1, Bitmap bmp2) {
        if (bmp1.getWidth() != bmp2.getWidth() || bmp1.getHeight() != bmp2.getHeight()) {
            return false;
        }
        int width = bmp1.getWidth();
        int height = bmp1.getHeight();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (bmp1.getPixel(x, y) != bmp2.getPixel(x, y)) {
                    return false; // 发现一个不同的像素点即返回false
                }
            }
        }
        return true; // 所有像素点都相同
    }
}