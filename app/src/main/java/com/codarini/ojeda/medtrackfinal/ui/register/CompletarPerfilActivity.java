package com.codarini.ojeda.medtrackfinal.ui.register;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.codarini.ojeda.medtrackfinal.R;
import com.codarini.ojeda.medtrackfinal.ui.home.HomeActivity;
import com.codarini.ojeda.medtrackfinal.ui.login.LoginActivity;
import com.codarini.ojeda.medtrackfinal.utils.FirebaseErrorMapper;
import com.codarini.ojeda.medtrackfinal.utils.validation.ProfileValidator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class CompletarPerfilActivity extends AppCompatActivity {

    private static final String TAG = "CompletarPerfil";

    private TextView textSaludo, txtFechaNac;
    private EditText editPeso, editAltura;
    private Spinner spinnerSexo, spinnerActividad;
    private Button btnGuardar;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_completar_perfil);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        textSaludo = findViewById(R.id.textSaludo);
        txtFechaNac = findViewById(R.id.editFechaNacimiento);
        editPeso = findViewById(R.id.editPeso);
        editAltura = findViewById(R.id.editAltura);
        spinnerSexo = findViewById(R.id.spinnerSexo);
        spinnerActividad = findViewById(R.id.spinnerActividad);
        btnGuardar = findViewById(R.id.btnGuardar);

        String uid = currentUser.getUid();
        db.collection("usuarios").document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (doc != null && doc.exists()) {
                        String nombre = doc.getString("nombre");
                        if (nombre != null && !nombre.isEmpty()) {
                            textSaludo.setText("Hola, " + nombre);
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error cargando saludo", e));

        ArrayAdapter<CharSequence> adapterSexo = ArrayAdapter.createFromResource(
                this,
                R.array.sexo_array,
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerSexo.setAdapter(adapterSexo);

        ArrayAdapter<CharSequence> adapterActividad = ArrayAdapter.createFromResource(
                this,
                R.array.actividad_array,
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerActividad.setAdapter(adapterActividad);

        // DatePicker para fecha de nacimiento
        txtFechaNac.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dp = new DatePickerDialog(
                    this,
                    (DatePicker view, int y, int m, int d) -> {
                        txtFechaNac.setText(d + "/" + (m + 1) + "/" + y);
                    }, year, month, day
            );
            dp.getDatePicker().setMaxDate(System.currentTimeMillis());
            dp.show();
        });

        btnGuardar.setOnClickListener(v -> guardarPerfil());
    }

    private int calcularEdad(int year, int month, int day) {
        Calendar nacimiento = Calendar.getInstance();
        nacimiento.set(year, month - 1, day);

        Calendar hoy = Calendar.getInstance();

        int edad = hoy.get(Calendar.YEAR) - nacimiento.get(Calendar.YEAR);

        if (hoy.get(Calendar.DAY_OF_YEAR) < nacimiento.get(Calendar.DAY_OF_YEAR)) {
            edad--;
        }

        return Math.max(edad, 0);
    }

    private int calcularEdadDesdeFecha(String fecha) {
        String[] partes = fecha.split("/");
        if (partes.length != 3) {
            throw new IllegalArgumentException("Formato de fecha inválido");
        }
        int d = Integer.parseInt(partes[0].trim());
        int m = Integer.parseInt(partes[1].trim());
        int y = Integer.parseInt(partes[2].trim());
        return calcularEdad(y, m, d);
    }

    // Guardar datos en Firestore
    private void guardarPerfil() {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Sesión expirada. Iniciá sesión nuevamente.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        String uid = currentUser.getUid();

        String fechaNac = txtFechaNac.getText().toString().trim();
        String peso = editPeso.getText().toString().trim().replace(",", ".");
        String altura = editAltura.getText().toString().trim();
        String sexo = spinnerSexo.getSelectedItem() != null ? spinnerSexo.getSelectedItem().toString() : "";
        String actividad = spinnerActividad.getSelectedItem() != null ? spinnerActividad.getSelectedItem().toString() : "";

        if (fechaNac.isEmpty() || peso.isEmpty() || altura.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!ProfileValidator.isValidFecha(fechaNac)) {
            Toast.makeText(this, "Seleccioná tu fecha de nacimiento", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!ProfileValidator.isValidPeso(peso)) {
            editPeso.setError("Peso inválido (entre 20 y 500 kg)");
            editPeso.requestFocus();
            return;
        }

        if (!ProfileValidator.isValidAltura(altura)) {
            editAltura.setError("Altura inválida (entre 50 y 250 cm)");
            editAltura.requestFocus();
            return;
        }

        if (spinnerSexo.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Seleccioná tu sexo", Toast.LENGTH_SHORT).show();
            return;
        }

        if (spinnerActividad.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Seleccioná tu nivel de actividad", Toast.LENGTH_SHORT).show();
            return;
        }

        int edad;
        float pesoNum;
        int alturaNum;
        try {
            edad = calcularEdadDesdeFecha(fechaNac);
            pesoNum = Float.parseFloat(peso);
            alturaNum = Integer.parseInt(altura);
        } catch (Exception e) {
            Toast.makeText(this, "Verificá los datos ingresados", Toast.LENGTH_SHORT).show();
            return;
        }

        btnGuardar.setEnabled(false);

        Map<String, Object> data = new HashMap<>();
        data.put("fecha_nacimiento", fechaNac);
        data.put("edad", edad);
        data.put("peso", pesoNum);
        data.put("altura_cm", alturaNum);
        data.put("sexo", sexo);
        data.put("nivel_actividad", actividad);
        data.put("activo", true);

        db.collection("usuarios").document(uid)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(a -> {
                    if (isFinishing() || isDestroyed()) return;
                    Toast.makeText(this, "Perfil completado", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, HomeActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    if (isFinishing() || isDestroyed()) return;
                    Log.e(TAG, "Error al guardar perfil", e);
                    btnGuardar.setEnabled(true);
                    Toast.makeText(this,
                            FirebaseErrorMapper.mapFirestoreError(e, "Error al guardar tu perfil"),
                            Toast.LENGTH_SHORT).show();
                });
    }
}
