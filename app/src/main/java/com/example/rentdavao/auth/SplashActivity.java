package com.example.rentdavao.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.example.rentdavao.R;
import com.example.rentdavao.main.MainActivity;
import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    private static final long DELAY_MS = 1000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openNextScreen = this::openNextScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
        handler.postDelayed(openNextScreen, DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openNextScreen);
        super.onDestroy();
    }

    private void openNextScreen() {
        Class<?> next;
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            next = MainActivity.class;
        } else if (OnboardingActivity.hasBeenSeen(this)) {
            next = LoginActivity.class;
        } else {
            next = OnboardingActivity.class;
        }
        startActivity(new Intent(this, next));
        finish();
    }
}
