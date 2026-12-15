package com.codarini.ojeda.medtrackfinal.utils;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

public class FirebaseErrorMapper {

    public static String mapAuthError(Exception e) {
        if (e == null) {
            return "Ocurrió un error inesperado. Intentá nuevamente.";
        }
        if (e instanceof FirebaseNetworkException) {
            return "Sin conexión a internet. Verificá tu red e intentá nuevamente.";
        }
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "La contraseña es demasiado débil. Usá al menos 6 caracteres.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "Ya existe una cuenta registrada con ese correo electrónico.";
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            return "No existe una cuenta registrada con ese correo electrónico.";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Correo o contraseña incorrectos.";
        }
        String msg = e.getMessage();
        return (msg != null && !msg.trim().isEmpty())
                ? msg
                : "Ocurrió un error de autenticación. Intentá nuevamente.";
    }

    public static String mapFirestoreError(Exception e, String fallback) {
        if (e instanceof FirebaseNetworkException) {
            return "Sin conexión a internet. Verificá tu red e intentá nuevamente.";
        }
        return (fallback != null && !fallback.isEmpty())
                ? fallback
                : "Ocurrió un error al comunicarse con el servidor.";
    }
}
