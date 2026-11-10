package com.example.rentdavao.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;

import com.example.rentdavao.R;
import com.example.rentdavao.main.BaseAuthActivity;
import com.example.rentdavao.util.EdgeToEdgeHelper;
import com.example.rentdavao.util.FirebaseRefs;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;

/** Lets a user change their name and phone number. Connected to activity_edit_profile.xml. */
public class EditProfileActivity extends BaseAuthActivity {

    private TextInputLayout nameLayout;
    private TextInputLayout phoneLayout;
    private MaterialButton saveButton;
    private LinearProgressIndicator progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (isFinishing()) {
            return;
        }
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);
        EdgeToEdgeHelper.applyInsets(findViewById(R.id.main));

        nameLayout = findViewById(R.id.nameLayout);
        phoneLayout = findViewById(R.id.phoneLayout);
        saveButton = findViewById(R.id.saveButton);
        progress = findViewById(R.id.progress);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        saveButton.setOnClickListener(v -> save());

        loadCurrentValues();
    }

    private void loadCurrentValues() {
        setLoading(true);
        FirebaseRefs.currentUser().get().addOnCompleteListener(this, task -> {
            setLoading(false);
            if (task.isSuccessful()) {
                nameLayout.getEditText().setText(
                        task.getResult().child("fullName").getValue(String.class));
                phoneLayout.getEditText().setText(
                        task.getResult().child("phoneNumber").getValue(String.class));
            } else {
                Toast.makeText(this, R.string.error_profile_load, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void save() {
        String name = nameLayout.getEditText().getText().toString().trim();
        String phone = phoneLayout.getEditText().getText().toString().trim();

        nameLayout.setError(null);
        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.error_name_required));
            return;
        }

        setLoading(true);
        FirebaseRefs.updateCurrentUserProfile(name, phone).addOnCompleteListener(this, task -> {
            setLoading(false);
            if (task.isSuccessful()) {
                finish();
            } else {
                Toast.makeText(this, R.string.error_profile_save, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        saveButton.setEnabled(!loading);
    }
}
