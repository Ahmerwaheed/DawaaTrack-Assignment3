package com.szabist.dawaatrack;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2000L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable launchLogin = this::openLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.enableEdgeToEdge(this);
        setContentView(R.layout.activity_splash);
        Ui.applyInsets(findViewById(R.id.root), true, true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(launchLogin, SPLASH_DELAY_MS);
    }

    @Override
    protected void onPause() {
        // Cancel the pending navigation if the screen is hidden before the delay ends.
        handler.removeCallbacks(launchLogin);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void openLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
