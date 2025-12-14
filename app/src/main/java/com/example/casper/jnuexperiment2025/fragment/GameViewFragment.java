package com.example.casper.jnuexperiment2025.fragment;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.casper.jnuexperiment2025.R;
import com.example.casper.jnuexperiment2025.dataop.Bomb;
import com.example.casper.jnuexperiment2025.dataop.Submarine;

import java.util.ArrayList;
import java.util.Random;

public class GameViewFragment extends Fragment implements SurfaceHolder.Callback {

    private SurfaceView surfaceView;
    private SurfaceHolder holder;
    private GameThread gameThread;
    private TextView scoreText, timeText;
    private Button restartButton;

    // 游戏资源
    private Bitmap submarineBitmap;
    private Bitmap bombBitmap;

    // 游戏对象
    private Submarine submarine;
    private ArrayList<Bomb> bombs;

    // 游戏状态
    private int score = 0;
    private long startTime;
    private long gameTime = 0;
    private boolean isGameRunning = false;
    private boolean isGameOver = false;
    private boolean isSurfaceAvailable = false;

    // 游戏参数
    private int bombSpeed = 5;
    private int bombInterval = 1000; // 初始生成间隔(ms)
    private int bombCount = 0;
    private Random random = new Random();
    private Handler bombHandler = new Handler(Looper.getMainLooper());
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_game, container, false);

        // 初始化视图
        surfaceView = view.findViewById(R.id.game_surface);
        scoreText = view.findViewById(R.id.score_text);
        timeText = view.findViewById(R.id.time_text);
        restartButton = view.findViewById(R.id.restart_button);

        holder = surfaceView.getHolder();
        holder.addCallback(this);

        // 加载资源
        submarineBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.submarine);
        bombBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.bomb);

        // 缩放图片
        submarineBitmap = Bitmap.createScaledBitmap(submarineBitmap, 150, 100, false);
        bombBitmap = Bitmap.createScaledBitmap(bombBitmap, 80, 80, false);

        // 初始化游戏对象
        bombs = new ArrayList<>();

        // 触摸控制
        surfaceView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_MOVE) {
                if (submarine != null && isGameRunning && !isGameOver) {
                    submarine.update((int) event.getX());
                }
            }
            return true;
        });

        // 重新开始按钮
        restartButton.setOnClickListener(v -> restartGame());

        return view;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        isSurfaceAvailable = true;
        startGame();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        // 重新创建潜艇对象以适应新尺寸
        if (submarine == null) {
            submarine = new Submarine(submarineBitmap, width, height);
        }
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        isSurfaceAvailable = false;
        stopGame();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopGame();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isSurfaceAvailable && !isGameRunning) {
            startGame();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopGame();
        bombHandler.removeCallbacksAndMessages(null);
        mainHandler.removeCallbacksAndMessages(null);
    }

    private void startGame() {
        score = 0;
        gameTime = 0;
        bombSpeed = 5;
        bombInterval = 1000;
        bombCount = 0;
        isGameRunning = true;
        isGameOver = false;
        startTime = System.currentTimeMillis();

        bombs.clear();

        // 创建潜艇
        submarine = new Submarine(submarineBitmap,
                surfaceView.getWidth(), surfaceView.getHeight());

        // 更新UI
        updateUI();

        // 隐藏重新开始按钮
        mainHandler.post(() -> restartButton.setVisibility(View.GONE));

        // 开始游戏线程
        if (gameThread != null) {
            gameThread.interrupt();
        }
        gameThread = new GameThread();
        gameThread.start();

        // 开始生成炸弹
        startBombGeneration();
    }

    private void stopGame() {
        isGameRunning = false;
        bombHandler.removeCallbacksAndMessages(null);
        if (gameThread != null) {
            gameThread.interrupt();
            try {
                gameThread.join(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            gameThread = null;
        }
    }

    private void restartGame() {
        stopGame();
        startGame();
    }

    private void startBombGeneration() {
        bombHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isGameRunning && !isGameOver) {
                    generateBomb();

                    // 随时间增加难度
                    bombCount++;
                    if (bombCount % 10 == 0) {
                        bombSpeed++;
                        bombInterval = Math.max(200, bombInterval - 100);
                    }

                    bombHandler.postDelayed(this, bombInterval);
                }
            }
        }, bombInterval);
    }

    private void generateBomb() {
        int x = random.nextInt(surfaceView.getWidth() - bombBitmap.getWidth());
        Bomb bomb = new Bomb(bombBitmap, x, -bombBitmap.getHeight());
        bomb.setSpeed(bombSpeed);
        bombs.add(bomb);
    }

    private void updateGame() {
        if (!isGameRunning || isGameOver) return;

        // 更新时间
        gameTime = System.currentTimeMillis() - startTime;

        // 更新炸弹
        for (int i = bombs.size() - 1; i >= 0; i--) {
            Bomb bomb = bombs.get(i);
            bomb.update();

            // 碰撞检测
            if (bomb.getRect().intersect(submarine.getRect())) {
                gameOver();
                return;
            }

            // 移除屏幕外的炸弹
            if (!bomb.isVisible()) {
                bombs.remove(i);
                score++;
                updateUI();
            }
        }
    }

    private void gameOver() {
        isGameOver = true;
        // 在主线程更新UI
        mainHandler.post(() -> restartButton.setVisibility(View.VISIBLE));
    }

    private void updateUI() {
        mainHandler.post(() -> {
            scoreText.setText("躲过炸弹: " + score);
            timeText.setText("生存时间: " + (gameTime / 1000) + "秒");
        });
    }

    private void drawGame() {
        if (!isSurfaceAvailable || !holder.getSurface().isValid()) return;

        Canvas canvas = holder.lockCanvas();
        if (canvas != null) {
            try {
                // 清空画布
                canvas.drawColor(Color.CYAN);

                // 绘制游戏对象
                if (submarine != null) {
                    submarine.draw(canvas);
                }
                for (Bomb bomb : bombs) {
                    bomb.draw(canvas);
                }

                // 绘制游戏状态
                Paint paint = new Paint();
                paint.setColor(Color.BLACK);
                paint.setTextSize(40);
                canvas.drawText("分数: " + score, 20, 50, paint);
                canvas.drawText("时间: " + (gameTime / 1000) + "秒", 20, 100, paint);

                if (isGameOver) {
                    paint.setColor(Color.RED);
                    paint.setTextSize(60);
                    paint.setTextAlign(Paint.Align.CENTER);
                    canvas.drawText("游戏结束!",
                            canvas.getWidth() / 2, canvas.getHeight() / 2, paint);
                    paint.setTextSize(40);
                    canvas.drawText("最终分数: " + score,
                            canvas.getWidth() / 2, canvas.getHeight() / 2 + 60, paint);
                }

            } finally {
                holder.unlockCanvasAndPost(canvas);
            }
        }
    }

    private class GameThread extends Thread {
        @Override
        public void run() {
            while (isGameRunning && !isInterrupted()) {
                try {
                    updateGame();
                    drawGame();
                    Thread.sleep(16); // 约60FPS
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}