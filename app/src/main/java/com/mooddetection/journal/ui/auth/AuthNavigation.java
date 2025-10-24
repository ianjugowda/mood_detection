package com.mooddetection.journal.ui.auth;

/**
 * Simple interface used by auth fragments to navigate.
 */
public interface AuthNavigation {
    void onLoginSuccess(long userId);
    void navigateToSignup();
}