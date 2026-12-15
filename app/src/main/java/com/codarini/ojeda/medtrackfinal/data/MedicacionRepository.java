package com.codarini.ojeda.medtrackfinal.data;

import android.util.Log;

import com.codarini.ojeda.medtrackfinal.model.MedicamentoItem;
import com.codarini.ojeda.medtrackfinal.utils.FirebaseErrorMapper;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class MedicacionRepository {

    private static final String TAG = "MedicacionRepository";

    public interface MedicamentosCallback {
        void onResult(List<MedicamentoItem> items);
        void onError(String message);
    }

    public interface DeleteCallback {
        void onSuccess();
        void onError(String message);
    }

    public ListenerRegistration escucharPendientesDeHoy(String uid, MedicamentosCallback cb) {
        return FirebaseFirestore.getInstance()
                .collection("usuarios").document(uid)
                .collection("medicaciones")
                .whereEqualTo("pendiente", true)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "Error escuchando medicaciones", e);
                        cb.onError(FirebaseErrorMapper.mapFirestoreError(e, "Error al cargar los medicamentos"));
                        return;
                    }
                    if (snap == null) {
                        return;
                    }

                    List<MedicamentoItem> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        try {
                            MedicamentoItem m = d.toObject(MedicamentoItem.class);
                            if (m != null) {
                                m.id = d.getId();
                                list.add(m);
                            }
                        } catch (Exception ex) {
                            Log.e(TAG, "Documento de medicamento inválido: " + d.getId(), ex);
                        }
                    }

                    list.sort((m1, m2) -> {
                        if (m1.programadaParaMillis == null) return 1;
                        if (m2.programadaParaMillis == null) return -1;
                        return m1.programadaParaMillis.compareTo(m2.programadaParaMillis);
                    });

                    cb.onResult(list);
                });
    }

    public void borrarMedicamento(String uid, String medicamentoId, DeleteCallback cb) {
        if (uid == null || medicamentoId == null) {
            if (cb != null) cb.onError("No se pudo identificar el medicamento.");
            return;
        }
        FirebaseFirestore.getInstance()
                .collection("usuarios").document(uid)
                .collection("medicaciones").document(medicamentoId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    if (cb != null) cb.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error borrando medicamento", e);
                    if (cb != null) {
                        cb.onError(FirebaseErrorMapper.mapFirestoreError(e, "Error al borrar el medicamento"));
                    }
                });
    }
}