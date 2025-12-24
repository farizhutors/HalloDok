package com.example.hallodok;

import androidx.appcompat.app.AppCompatActivity;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash_screen);

        ImageView logo = findViewById(R.id.logo);
        ProgressBar loading = findViewById(R.id.loading);

        // Animasi masuk untuk logo
        logo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1000)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        // Tampilkan loading setelah logo muncul
                        loading.setVisibility(View.VISIBLE);
                        loading.animate()
                                .alpha(1f)
                                .setDuration(300);

                        // Pindah ke LoginActivity setelah delay
                        new Handler().postDelayed(() -> {
                            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                            startActivity(intent);
                            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                            finish();
                        }, 1500);
                    }
                }).start(); // JANGAN LUPA .start()!
    }
}