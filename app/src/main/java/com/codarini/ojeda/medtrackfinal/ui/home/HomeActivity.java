package com.codarini.ojeda.medtrackfinal.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.codarini.ojeda.medtrackfinal.R;
import com.codarini.ojeda.medtrackfinal.model.Usuario;
import com.codarini.ojeda.medtrackfinal.ui.login.LoginActivity;
import com.codarini.ojeda.medtrackfinal.ui.medicamentos.MedicamentosFragment;
import com.codarini.ojeda.medtrackfinal.ui.register.CompletarPerfilActivity;
import com.codarini.ojeda.medtrackfinal.utils.EdadUtils.EdadUtils;
import com.codarini.ojeda.medtrackfinal.utils.FirebaseErrorMapper;
import com.codarini.ojeda.medtrackfinal.utils.ImcUtils.ImcUtils;
import com.codarini.ojeda.medtrackfinal.viewmodel.UserViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";

    private FloatingActionButton fabAgregar;

    // ---- Resumen salud (del include)
    private TextView tvEdad;
    private TextView tvAltura;
    private TextView tvPeso;
    private TextView tvImc;
    private ImageView ivFace;

    private TextView tvCategoria;
    private LinearLayout rowMuyExtrema;
    private LinearLayout rowExtrema;
    private LinearLayout rowDelgadez;
    private LinearLayout rowNormal;
    private LinearLayout rowSobrepeso;
    private LinearLayout rowOb1;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // -----------------------------
        // Conectando el Fab con el Fragment
        // -----------------------------
        fabAgregar = findViewById(R.id.fab_agregar);
        fabAgregar.setOnClickListener(v -> {
            MedicamentosFragment fragment = (MedicamentosFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.fragment_medicamentos_container);
            if (fragment != null) {
                fragment.onAgregarMedicamento();
            }
        });

        // -----------------------------
        // Bind include: view_resumen_salud
        // -----------------------------
        View resumenSalud = findViewById(R.id.include_resumen_salud);
        if (resumenSalud == null) {
            Log.e(TAG, "include_resumen_salud es NULL. Revisar activity_home.xml");
            return;
        }

        ivFace = resumenSalud.findViewById(R.id.iv_face);
        if (ivFace == null) {
            Log.e(TAG, "ivFace es NULL. Revisar include y id");
            return;
        }

        tvEdad = resumenSalud.findViewById(R.id.tv_edad);
        tvAltura = resumenSalud.findViewById(R.id.tv_altura);
        tvPeso = resumenSalud.findViewById(R.id.tv_peso);
        tvImc = resumenSalud.findViewById(R.id.tv_imc);
        tvCategoria = resumenSalud.findViewById(R.id.tv_categoria);

        rowMuyExtrema = resumenSalud.findViewById(R.id.row_delgadez_muy_extrema);
        rowExtrema    = resumenSalud.findViewById(R.id.row_delgadez_extrema);
        rowDelgadez   = resumenSalud.findViewById(R.id.row_delgadez);
        rowNormal     = resumenSalud.findViewById(R.id.row_normal);
        rowSobrepeso  = resumenSalud.findViewById(R.id.row_sobrepeso);
        rowOb1        = resumenSalud.findViewById(R.id.row_obesidad_1);

        // -----------------------------
        // ViewModel
        // -----------------------------
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        cargarUsuario();
        observarUsuario();
    }

    private void clearRows(LinearLayout... rows) {
        for (LinearLayout row : rows) {
            if (row != null) {
                row.setBackground(null);
            }
        }
    }

    private void highlightRow(LinearLayout row) {
        if (row != null) {
            row.setBackgroundResource(android.R.color.darker_gray);
        }
    }

    private void cargarUsuario() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String uid = currentUser.getUid();

        FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (isFinishing() || isDestroyed()) return;

                    if (doc == null || !doc.exists()) {
                        Toast.makeText(this, "No se encontraron los datos del perfil", Toast.LENGTH_SHORT).show();
                        FirebaseAuth.getInstance().signOut();
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                        return;
                    }

                    Usuario usuario = doc.toObject(Usuario.class);
                    if (usuario == null) {
                        Toast.makeText(this, "Error al leer los datos del perfil", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!usuario.isActivo()
                            || usuario.getFecha_nacimiento() == null
                            || usuario.getAltura_cm() <= 0
                            || usuario.getPeso() <= 0) {
                        startActivity(new Intent(this, CompletarPerfilActivity.class));
                        finish();
                        return;
                    }

                    userViewModel.setUsuario(usuario);
                })
                .addOnFailureListener(e -> {
                    if (isFinishing() || isDestroyed()) return;
                    Log.e(TAG, "Error al cargar usuario", e);
                    Toast.makeText(this,
                            FirebaseErrorMapper.mapFirestoreError(e, "Error al cargar tu perfil"),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void aplicarEstadoImc(
            double imc,
            ImageView ivFace,
            TextView tvImc,
            TextView tvCategoria,
            LinearLayout... rows
    ) {
        clearRows(rows);

        if (imc <= 0 || Double.isNaN(imc) || Double.isInfinite(imc)) {
            ivFace.setImageResource(R.drawable.ic_face_neutral);
            return;
        }

        if (imc <= 15.9) {
            ivFace.setImageResource(R.drawable.ic_face_sad);
            tvImc.setTextColor(getColor(R.color.red_danger));
            tvCategoria.setTextColor(getColor(R.color.red_danger));
            highlightRow(rows[0]); // delgadez muy extrema
        }
        else if (imc <= 16.9) {
            ivFace.setImageResource(R.drawable.ic_face_sad);
            tvImc.setTextColor(getColor(R.color.red_danger));
            tvCategoria.setTextColor(getColor(R.color.red_danger));
            highlightRow(rows[1]); // delgadez extrema
        }
        else if (imc <= 18.4) {
            ivFace.setImageResource(R.drawable.ic_face_neutral);
            tvImc.setTextColor(getColor(R.color.yellow_warning));
            tvCategoria.setTextColor(getColor(R.color.yellow_warning));
            highlightRow(rows[2]); // delgadez
        }
        else if (imc <= 24.9) {
            ivFace.setImageResource(R.drawable.ic_face_happy);
            tvImc.setTextColor(getColor(R.color.green_healthy));
            tvCategoria.setTextColor(getColor(R.color.green_healthy));
            highlightRow(rows[3]); // normal
        }
        else if (imc <= 29.9) {
            ivFace.setImageResource(R.drawable.ic_face_neutral);
            tvImc.setTextColor(getColor(R.color.yellow_warning));
            tvCategoria.setTextColor(getColor(R.color.yellow_warning));
            highlightRow(rows[4]); // sobrepeso
        }
        else {
            ivFace.setImageResource(R.drawable.ic_face_sad);
            tvImc.setTextColor(getColor(R.color.red_danger));
            tvCategoria.setTextColor(getColor(R.color.red_danger));
            highlightRow(rows[5]); // obesidad I+
        }
    }

    private void observarUsuario() {
        userViewModel.getUsuario().observe(this, usuario -> {
            if (usuario == null) return;

            int edad = EdadUtils.calcular(usuario.getFecha_nacimiento());
            double imc = ImcUtils.calcular(usuario.getPeso(), usuario.getAltura_cm());

            tvEdad.setText(edad >= 0 ? String.valueOf(edad) : "--");
            tvAltura.setText(usuario.getAltura_cm() > 0 ? (usuario.getAltura_cm() + " cm") : "--");
            tvPeso.setText(usuario.getPeso() > 0 ? (usuario.getPeso() + " kg") : "--");

            if (imc > 0 && !Double.isNaN(imc) && !Double.isInfinite(imc)) {
                tvImc.setText(String.format(Locale.getDefault(), "%.1f", imc));
                tvCategoria.setText(ImcUtils.categoria(imc));
            } else {
                tvImc.setText("--");
                tvCategoria.setText("--");
            }

            aplicarEstadoImc(
                    imc,
                    ivFace,
                    tvImc,
                    tvCategoria,
                    rowMuyExtrema,
                    rowExtrema,
                    rowDelgadez,
                    rowNormal,
                    rowSobrepeso,
                    rowOb1
            );
        });
    }
}
