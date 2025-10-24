package com.mooddetection.journal.ui.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.mooddetection.journal.AppContextProvider;
import com.mooddetection.journal.R;
import com.mooddetection.journal.ui.main.MainActivity;

/**
 * Entry Activity showing login/signup fragments.
 */
public class AuthActivity extends AppCompatActivity implements AuthNavigation {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppContextProvider.init(getApplicationContext());
        setContentView(R.layout.activity_auth);

        // onLaunch show LoginFragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.auth_container, new LoginFragment())
                    .commit();
        }
    }

    @Override
    public void onLoginSuccess(long userId) {
        // open MainActivity with user id
        Intent i = new Intent(this, MainActivity.class);
        i.putExtra("userId", userId);
        startActivity(i);
        finish();
    }

    @Override
    public void navigateToSignup() {
        // replace fragment
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.auth_container, new SignupFragment())
                .addToBackStack(null)
                .commit();
    }
}