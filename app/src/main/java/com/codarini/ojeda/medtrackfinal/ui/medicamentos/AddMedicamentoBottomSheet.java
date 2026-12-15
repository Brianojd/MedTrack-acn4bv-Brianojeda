package com.codarini.ojeda.medtrackfinal.ui.medicamentos;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.codarini.ojeda.medtrackfinal.R;
import com.codarini.ojeda.medtrackfinal.utils.FirebaseErrorMapper;
import com.codarini.ojeda.medtrackfinal.utils.MedicacionAlarmSheduler.MedicacionAlarmScheduler;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AddMedicamentoBottomSheet extends BottomSheetDialogFragment {

    private static final String TAG = "AddMedicamentoSheet";
    private static final String PREFS_NAME = "medtrack_prefs";
    private static final String KEY_NOTIF_ASKED = "notif_permission_asked";

    private EditText etNombre, etForma, etConc, etUnidad, etDosis, etHora, etInstr;
    private Button btnGuardar;

    private final ActivityResultLauncher<String> requestNotifPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                Context ctx = getContext();
                if (!isGranted && ctx != null) {
                    Toast.makeText(ctx,
                            "Sin permiso de notificaciones no recibirás recordatorios. Podés activarlo luego en Ajustes.",
                            Toast.LENGTH_LONG).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.bottomsheet_add_medicamento, container, false);

        etNombre = v.findViewById(R.id.etnombre);
        etForma  = v.findViewById(R.id.etforma);
        etConc   = v.findViewById(R.id.etconcentracion);
        etUnidad = v.findViewById(R.id.etunidad);
        etDosis  = v.findViewById(R.id.etdosis);
        etHora   = v.findViewById(R.id.ethora);
        etInstr  = v.findViewById(R.id.etinstr);
        btnGuardar = v.findViewById(R.id.btnguardar);

        btnGuardar.setOnClickListener(x -> guardar());

        pedirPermisoNotificacionesSiCorresponde();

        return v;
    }

    private void pedirPermisoNotificacionesSiCorresponde() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        Context ctx = getContext();
        if (ctx == null) return;

        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }

        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (!prefs.getBoolean(KEY_NOTIF_ASKED, false)) {
            prefs.edit().putBoolean(KEY_NOTIF_ASKED, true).apply();
            requestNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void guardar() {
        Context ctx = getContext();
        if (ctx == null) return;

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(ctx, "Sesión expirada. Iniciá sesión nuevamente.", Toast.LENGTH_SHORT).show();
            dismissAllowingStateLoss();
            return;
        }
        String uid = currentUser.getUid();

        String nombre = etNombre.getText().toString().trim();
        String forma  = etForma.getText().toString().trim();
        String concS  = etConc.getText().toString().trim();
        String unidad = etUnidad.getText().toString().trim();
        String dosisS = etDosis.getText().toString().trim();
        String hora   = etHora.getText().toString().trim();
        String instr  = etInstr.getText().toString().trim();

        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(hora)) {
            Toast.makeText(ctx, "Nombre y hora son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        Long programadaMillis = parseHoraDeHoyMillis(hora);
        if (programadaMillis == null) {
            Toast.makeText(ctx, "Hora inválida. Usá HH:mm (ej 08:30)", Toast.LENGTH_SHORT).show();
            return;
        }
        if (programadaMillis == -1L) {
            Toast.makeText(ctx, "No podés programar un medicamento para una hora que ya pasó", Toast.LENGTH_LONG).show();
            return;
        }

        Double conc = null;
        if (!TextUtils.isEmpty(concS)) {
            try {
                conc = Double.parseDouble(concS.replace(",", "."));
                if (conc <= 0) {
                    etConc.setError("Ingresá un valor mayor a 0");
                    etConc.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etConc.setError("Número inválido");
                etConc.requestFocus();
                return;
            }
        }

        Double dosis = null;
        if (!TextUtils.isEmpty(dosisS)) {
            try {
                dosis = Double.parseDouble(dosisS.replace(",", "."));
                if (dosis <= 0) {
                    etDosis.setError("Ingresá un valor mayor a 0");
                    etDosis.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etDosis.setError("Número inválido");
                etDosis.requestFocus();
                return;
            }
        }

        btnGuardar.setEnabled(false);

        String docId = UUID.randomUUID().toString();
        final Context appContext = ctx.getApplicationContext();

        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre);
        data.put("forma", forma);
        data.put("concentracion", conc);
        data.put("unidad", unidad);
        data.put("dosis", dosis);
        data.put("hora", hora);
        data.put("instrucciones", instr);

        data.put("pendiente", true);
        data.put("programadaParaMillis", programadaMillis);
        data.put("creadoEnMillis", System.currentTimeMillis());

        FirebaseFirestore.getInstance()
                .collection("usuarios").document(uid)
                .collection("medicaciones").document(docId)
                .set(data)
                .addOnSuccessListener(a -> {
                    MedicacionAlarmScheduler.schedule(appContext, docId.hashCode(), hora, nombre, forma, uid, docId, programadaMillis);
                    Toast.makeText(appContext, "Guardado", Toast.LENGTH_SHORT).show();
                    if (isAdded()) {
                        dismissAllowingStateLoss();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al guardar medicamento", e);
                    if (isAdded()) {
                        btnGuardar.setEnabled(true);
                    }
                    Toast.makeText(appContext,
                            FirebaseErrorMapper.mapFirestoreError(e, "Error al guardar el medicamento"),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private Long parseHoraDeHoyMillis(String hhmm) {
        try {
            String[] parts = hhmm.split(":");
            if (parts.length != 2) return null;

            int h = Integer.parseInt(parts[0].trim());
            int m = Integer.parseInt(parts[1].trim());
            if (h < 0 || h > 23 || m < 0 || m > 59) return null;

            Calendar c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, h);
            c.set(Calendar.MINUTE, m);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);

            if (c.getTimeInMillis() <= System.currentTimeMillis()) {
                return -1L;
            }

            return c.getTimeInMillis();
        } catch (Exception ex) {
            return null;
        }
    }
}