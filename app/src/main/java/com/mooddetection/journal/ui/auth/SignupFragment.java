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
import com.mooddetection.journal.repository.UserRepository;
import com.mooddetection.journal.util.HashUtils;

/**
 * Sign up fragment with simple validation.
 */
public class SignupFragment extends Fragment {
    private EditText etUser, etPass, etConfirm;
    private UserRepository repo;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_signup, container, false);
        etUser = v.findViewById(R.id.et_username);
        etPass = v.findViewById(R.id.et_password);
        etConfirm = v.findViewById(R.id.et_confirm);
        v.findViewById(R.id.btn_create).setOnClickListener(view -> onCreateAccount());

        repo = new UserRepository();
        return v;
    }

    private void onCreateAccount() {
        String u = etUser.getText().toString().trim();
        String p = etPass.getText().toString();
        String c = etConfirm.getText().toString();

        if (TextUtils.isEmpty(u) || TextUtils.isEmpty(p)) {
            Toast.makeText(getContext(), "Username and password required", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!p.equals(c)) {
            Toast.makeText(getContext(), "Password confirmation doesn't match", Toast.LENGTH_SHORT).show();
            return;
        }
        if (p.length() < 6) {
            Toast.makeText(getContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }
        String hash = HashUtils.sha256(p);
        long id = repo.register(u, hash);
        if (id > 0) {
            Toast.makeText(getContext(), "Account created. Please login.", Toast.LENGTH_SHORT).show();
            getActivity().getSupportFragmentManager().popBackStack();
        } else {
            Toast.makeText(getContext(), "Username already taken", Toast.LENGTH_SHORT).show();
        }
    }
}