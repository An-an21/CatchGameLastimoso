package com.example.catchgamelastimoso;

import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    TextView apple, basket, tvScore, tvLives;
    Button btnRestart;

    int screenWidth, screenHeight;
    int appleX, appleY;
    int basketX;

    int score = 0;
    int lives = 3;

    Handler handler = new Handler();
    Random random = new Random();

    Runnable runnable = new Runnable() {
        @Override
        public void run() {

            appleY += 20;
            apple.setY(appleY);

            // Catch apple
            if (appleY >= basket.getY() - 50 &&
                    appleX >= basketX &&
                    appleX <= basketX + basket.getWidth()) {

                score++;
                tvScore.setText("Score: " + score);
                resetApple();
            }

            // Miss apple
            if (appleY > screenHeight) {

                lives--;
                tvLives.setText("Lives: " + lives);
                resetApple();

                if (lives == 0) {
                    gameOver();
                    return;
                }
            }

            handler.postDelayed(this, 30);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        apple = findViewById(R.id.fallingObject);
        basket = findViewById(R.id.catcher);
        tvScore = findViewById(R.id.tvScore);
        tvLives = findViewById(R.id.tvLives);
        btnRestart = findViewById(R.id.btnRestart);

        screenWidth = getResources().getDisplayMetrics().widthPixels;
        screenHeight = getResources().getDisplayMetrics().heightPixels;

        resetApple();

        handler.postDelayed(runnable, 1000);

        btnRestart.setOnClickListener(v -> restartGame());
    }

    private void resetApple() {

        appleX = random.nextInt(screenWidth - 100);
        appleY = 0;

        apple.setX(appleX);
        apple.setY(appleY);
    }

    private void gameOver() {

        handler.removeCallbacks(runnable);
        btnRestart.setVisibility(View.VISIBLE);
    }

    private void restartGame() {

        score = 0;
        lives = 3;

        tvScore.setText("Score: 0");
        tvLives.setText("Lives: 3");

        btnRestart.setVisibility(View.GONE);

        resetApple();
        handler.postDelayed(runnable, 30);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        float touchX = event.getX();

        basketX = (int) touchX - basket.getWidth() / 2;

        if (basketX < 0) basketX = 0;
        if (basketX > screenWidth - basket.getWidth())
            basketX = screenWidth - basket.getWidth();

        basket.setX(basketX);

        return true;
    }
}
