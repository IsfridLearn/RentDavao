package com.example.rentdavao.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.rentdavao.R;
import com.example.rentdavao.main.MainActivity;
import com.example.rentdavao.util.EdgeToEdgeHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;

public class    LoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private MaterialButton loginButton;
    private MaterialButton googleButton;
    private LinearProgressIndicator progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        EdgeToEdgeHelper.applyInsets(findViewById(R.id.main));

        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        loginButton = findViewById(R.id.loginButton);
        googleButton = findViewById(R.id.googleButton);
        progress = findViewById(R.id.progress);

        loginButton.setOnClickListener(v -> attemptLogin());
        googleButton.setOnClickListener(v -> attemptGoogleLogin());
        findViewById(R.id.registerLink).setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = emailLayout.getEditText().getText().toString().trim();
        String password = passwordLayout.getEditText().getText().toString();

        emailLayout.setError(null);
        passwordLayout.setError(null);
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.error_password_required));
            return;
        }

        setLoading(true);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        openHome();
                        return;
                    }
                    setLoading(false);
                    boolean offline = task.getException() instanceof FirebaseNetworkException;
                    Toast.makeText(this,
                            offline ? R.string.error_no_internet : R.string.error_login_failed,
                            Toast.LENGTH_LONG).show();
                });
    }

    private void attemptGoogleLogin() {
        setLoading(true);
        GoogleAuthHelper.signIn(this, new GoogleAuthHelper.Callback() {
            @Override
            public void onSuccess() {
                openHome();
            }

            @Override
            public void onCancelled() {
                setLoading(false);
            }

            @Override
            public void onError() {
                setLoading(false);
                Toast.makeText(LoginActivity.this, R.string.error_google_failed,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openHome() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        loginButton.setEnabled(!loading);
        googleButton.setEnabled(!loading);
    }
}
