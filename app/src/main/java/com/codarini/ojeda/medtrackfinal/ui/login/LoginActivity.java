package com.codarini.ojeda.medtrackfinal.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.codarini.ojeda.medtrackfinal.R;
import com.codarini.ojeda.medtrackfinal.data.AuthRepository;
import com.codarini.ojeda.medtrackfinal.ui.home.HomeActivity;
import com.codarini.ojeda.medtrackfinal.ui.register.CompletarPerfilActivity;
import com.codarini.ojeda.medtrackfinal.ui.register.RegisterActivity;
import com.codarini.ojeda.medtrackfinal.utils.FirebaseErrorMapper;
import com.codarini.ojeda.medtrackfinal.viewmodel.LoginViewModel;
import com.codarini.ojeda.medtrackfinal.viewmodel.LoginViewModelFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText email;
    private EditText password;
    private Button sendData;
    private ProgressBar loading;
    private LoginViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // -----------------------------
        // 1. Vincular vistas
        // -----------------------------
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        sendData = findViewById(R.id.sendData);
        loading = findViewById(R.id.loading);

        TextView btnRegister = findViewById(R.id.btnRegister);
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
        });

        // -----------------------------
        // 2. Crear Repository
        // -----------------------------
        FirebaseAuth auth = FirebaseAuth.getInstance();
        AuthRepository repository = new AuthRepository(auth);

        // -----------------------------
        // 3. Crear ViewModel con Factory
        // -----------------------------
        LoginViewModelFactory factory = new LoginViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(LoginViewModel.class);

        // -----------------------------
        // 4. Observadores de LiveData
        // -----------------------------
        setupObservers();

        // -----------------------------
        // 5. Botón Login
        // -----------------------------
        sendData.setOnClickListener(v -> {
            String emailValue = email.getText().toString().trim();
            String passValue = password.getText().toString().trim();

            if (emailValue.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(emailValue).matches()) {
                email.setError(getString(R.string.error_invalid_email));
                email.requestFocus();
                return;
            }

            if (passValue.isEmpty()) {
                password.setError(getString(R.string.error_empty_field));
                password.requestFocus();
                return;
            }

            viewModel.login(emailValue, passValue);
        });
    }

    private void setupObservers() {

        viewModel.getLoading().observe(this, isLoading -> {
            boolean busy = Boolean.TRUE.equals(isLoading);
            loading.setVisibility(busy ? View.VISIBLE : View.GONE);
            sendData.setEnabled(!busy);
        });

        viewModel.getLoginSuccess().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                verificarPerfilYNavegar();
            }
        });

        viewModel.getLoginError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void verificarPerfilYNavegar() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "No se pudo verificar la sesión. Intentá nuevamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        loading.setVisibility(View.VISIBLE);
        sendData.setEnabled(false);

        FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (isFinishing() || isDestroyed()) return;

                    boolean activo = doc != null && doc.exists() && Boolean.TRUE.equals(doc.getBoolean("activo"));
                    if (activo) {
                        startActivity(new Intent(this, HomeActivity.class));
                    } else {
                        startActivity(new Intent(this, CompletarPerfilActivity.class));
                    }
                    finish();
                })
                .addOnFailureListener(e -> {
                    if (isFinishing() || isDestroyed()) return;
                    Log.e(TAG, "Error verificando perfil tras login", e);
                    loading.setVisibility(View.GONE);
                    sendData.setEnabled(true);
                    Toast.makeText(this,
                            FirebaseErrorMapper.mapFirestoreError(e, "Error al cargar tu perfil. Intentá nuevamente."),
                            Toast.LENGTH_SHORT).show();
                });
    }
}
