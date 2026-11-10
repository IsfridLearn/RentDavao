package com.example.rentdavao.main;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.rentdavao.auth.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Every screen that requires a login extends this class. Anyone who is not logged in is sent to
 * the Login screen. Subclasses must stop their onCreate if isFinishing() returns true.
 */
public abstract class BaseAuthActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        redirectIfLoggedOut();
    }

    @Override
    protected void onStart() {
        super.onStart();
        redirectIfLoggedOut();
    }

    protected void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void redirectIfLoggedOut() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null && !isFinishing()) {
            openLogin();
        }
    }
}
