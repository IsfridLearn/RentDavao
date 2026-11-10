package com.example.rentdavao.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.rentdavao.R;
import com.example.rentdavao.main.MainActivity;
import com.example.rentdavao.util.EdgeToEdgeHelper;
import com.example.rentdavao.util.FirebaseRefs;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";
    private static final int MIN_PASSWORD_LENGTH = 6;

    private TextInputLayout nameLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout phoneLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private MaterialButton registerButton;
    private LinearProgressIndicator progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        EdgeToEdgeHelper.applyInsets(findViewById(R.id.main));

        nameLayout = findViewById(R.id.nameLayout);
        emailLayout = findViewById(R.id.emailLayout);
        phoneLayout = findViewById(R.id.phoneLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        confirmLayout = findViewById(R.id.confirmLayout);
        registerButton = findViewById(R.id.registerButton);
        progress = findViewById(R.id.progress);

        registerButton.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.loginLink).setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String name = textOf(nameLayout).trim();
        String email = textOf(emailLayout).trim();
        String phone = textOf(phoneLayout).trim();
        String password = textOf(passwordLayout);
        String confirm = textOf(confirmLayout);

        nameLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmLayout.setError(null);
        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.error_name_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            passwordLayout.setError(getString(R.string.error_password_short));
            return;
        }
        if (!password.equals(confirm)) {
            confirmLayout.setError(getString(R.string.error_password_mismatch));
            return;
        }

        setLoading(true);
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        saveProfile(name, phone);
                    } else {
                        setLoading(false);
                        showRegisterError(task.getException());
                    }
                });
    }

    private void saveProfile(String name, String phone) {
        FirebaseRefs.createUserProfile(FirebaseAuth.getInstance().getCurrentUser(), name, phone)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful()) {
                        Log.w(TAG, "Could not save the profile", task.getException());
                        Toast.makeText(this, R.string.error_profile_not_saved,
                                Toast.LENGTH_LONG).show();
                    }
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
    }

    private void showRegisterError(Exception error) {
        if (error instanceof FirebaseAuthUserCollisionException) {
            emailLayout.setError(getString(R.string.error_email_taken));
        } else {
            Log.w(TAG, "Registration failed", error);
            Toast.makeText(this,
                    error instanceof FirebaseNetworkException
                            ? R.string.error_no_internet : R.string.error_register_failed,
                    Toast.LENGTH_LONG).show();
        }
    }

    private String textOf(TextInputLayout layout) {
        return layout.getEditText().getText().toString();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        registerButton.setEnabled(!loading);
    }
}
