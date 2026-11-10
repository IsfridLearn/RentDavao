package com.example.rentdavao.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.rentdavao.R;
import com.example.rentdavao.auth.GoogleAuthHelper;
import com.example.rentdavao.auth.LoginActivity;
import com.example.rentdavao.main.MainActivity;
import com.example.rentdavao.util.EdgeToEdgeHelper;
import com.example.rentdavao.util.FirebaseRefs;

import java.util.Locale;

/** The Profile tab. Connected to fragment_profile.xml. */
public class ProfileFragment extends Fragment {

    private TextView avatar;
    private TextView nameText;
    private TextView emailText;
    private TextView phoneText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        EdgeToEdgeHelper.padBelowStatusBar(view);
        avatar = view.findViewById(R.id.avatar);
        nameText = view.findViewById(R.id.nameText);
        emailText = view.findViewById(R.id.emailText);
        phoneText = view.findViewById(R.id.phoneText);

        view.findViewById(R.id.editProfileRow).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        view.findViewById(R.id.myListingsRow).setOnClickListener(
                v -> ((MainActivity) requireActivity()).selectTab(R.id.nav_listings));
        view.findViewById(R.id.logoutRow).setOnClickListener(v -> logOut());
    }

    /** Runs every time the tab appears, so edits show up after returning from Edit Profile. */
    @Override
    public void onResume() {
        super.onResume();
        FirebaseRefs.currentUser().get().addOnSuccessListener(snapshot -> {
            if (!isAdded()) {
                return;
            }
            String name = snapshot.child("fullName").getValue(String.class);
            String phone = snapshot.child("phoneNumber").getValue(String.class);
            emailText.setText(snapshot.child("email").getValue(String.class));
            nameText.setText(name);
            avatar.setText(name == null || name.isEmpty()
                    ? "" : name.substring(0, 1).toUpperCase(Locale.getDefault()));
            if (phone == null || phone.isEmpty()) {
                phoneText.setText(R.string.no_phone);
            } else {
                phoneText.setText(phone);
            }
        });
    }

    private void logOut() {
        GoogleAuthHelper.signOut(requireContext(), () -> {
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
