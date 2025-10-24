package com.mooddetection.journal.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.mooddetection.journal.R;
import com.mooddetection.journal.data.entities.User;
import com.mooddetection.journal.repository.UserRepository;
import com.mooddetection.journal.util.HashUtils;

/**
 * Login screen.
 */
public class LoginFragment extends Fragment {
    private EditText etUsername, etPassword;
    private UserRepository repo;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_login, container, false);
        etUsername = v.findViewById(R.id.et_username);
        etPassword = v.findViewById(R.id.et_password);
        v.findViewById(R.id.btn_login).setOnClickListener(view -> onLogin());
        v.findViewById(R.id.btn_signup).setOnClickListener(view -> {
            if (getActivity() instanceof AuthNavigation) {
                ((AuthNavigation) getActivity()).navigateToSignup();
            }
        });

        repo = new UserRepository();
        return v;
    }

    private void onLogin() {
        String u = etUsername.getText().toString().trim();
        String p = etPassword.getText().toString();

        if (TextUtils.isEmpty(u) || TextUtils.isEmpty(p)) {
            Toast.makeText(getContext(), "Enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        String hash = HashUtils.sha256(p);
        long userId = -1;
        User user = repo.login(u, hash);
        if (user != null) userId = user.id;

        if (userId > 0) {
            if (getActivity() instanceof AuthNavigation) {
                ((AuthNavigation) getActivity()).onLoginSuccess(userId);
            }
        } else {
            Toast.makeText(getContext(), "Invalid credentials", Toast.LENGTH_SHORT).show();
        }
    }
}