package com.codarini.ojeda.parcial1.data;

import java.util.ArrayList;
import java.util.List;
import com.codarini.ojeda.parcial1.model.MedicamentoItem;
import com.codarini.ojeda.parcial1.utils.DateUtils.DateUtils;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class MedicacionRepository {

    public interface MedicamentosCallback {
        void onResult(List<MedicamentoItem> items);
    }

    public void escucharPendientesDeHoy(String uid, MedicamentosCallback cb) {
        // En lugar de usar rangos de fechas (lo que requiere índices compuestos en Firebase),
        // pedimos todos los pendientes y ordenamos por hora.
        FirebaseFirestore.getInstance()
                .collection("usuarios").document(uid)
                .collection("medicaciones")
                .whereEqualTo("pendiente", true)
                // ELIMINAMOS el orderBy de Firestore porque exige un Índice Compuesto que no tenemos creado en la consola.
                .addSnapshotListener((snap, e) -> {
                    if (e != null || snap == null) {
                        return;
                    }

                    List<MedicamentoItem> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        MedicamentoItem m = d.toObject(MedicamentoItem.class);
                        if (m != null) {
                            m.id = d.getId();
                            list.add(m);
                        }
                    }
                    
                    // Ordenamos la lista localmente en lugar de pedírselo a Firestore
                    list.sort((m1, m2) -> {
                        if (m1.programadaParaMillis == null) return 1;
                        if (m2.programadaParaMillis == null) return -1;
                        return m1.programadaParaMillis.compareTo(m2.programadaParaMillis);
                    });

                    cb.onResult(list);
                });
    }

    // Nuevo método para borrar el medicamento
    public void borrarMedicamento(String uid, String medicamentoId) {
        FirebaseFirestore.getInstance()
                .collection("usuarios").document(uid)
                .collection("medicaciones").document(medicamentoId)
                .delete();
    }
}