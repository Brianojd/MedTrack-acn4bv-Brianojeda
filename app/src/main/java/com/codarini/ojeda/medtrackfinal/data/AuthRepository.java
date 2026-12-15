package com.codarini.ojeda.medtrackfinal.data;

import com.codarini.ojeda.medtrackfinal.utils.FirebaseErrorMapper;
import com.google.firebase.auth.FirebaseAuth;

public class AuthRepository {

    private final FirebaseAuth auth;

    public AuthRepository(FirebaseAuth auth) {
        this.auth = auth;
    }

    public interface LoginCallback {
        void onSuccess();
        void onError(String message);
    }

    public void login(String email, String password, LoginCallback callback) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            callback.onError("Completá tu correo y contraseña.");
            return;
        }
        try {
            auth.signInWithEmailAndPassword(email.trim(), password)
                    .addOnSuccessListener(result -> callback.onSuccess())
                    .addOnFailureListener(e -> callback.onError(FirebaseErrorMapper.mapAuthError(e)));
        } catch (IllegalArgumentException e) {
            callback.onError("Completá tu correo y contraseña.");
        }
    }
}
