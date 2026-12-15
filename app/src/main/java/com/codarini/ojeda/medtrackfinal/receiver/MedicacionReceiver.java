package com.codarini.ojeda.medtrackfinal.receiver;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.RequiresPermission;

import com.codarini.ojeda.medtrackfinal.utils.NotificationUtils.NotificationUtils;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MedicacionReceiver extends BroadcastReceiver {

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_BODY  = "extra_body";
    public static final String EXTRA_ID    = "extra_id";
    public static final String EXTRA_UID   = "extra_uid";
    public static final String EXTRA_DOC_ID= "extra_doc_id";

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;

        NotificationUtils.createChannel(context);

        String title = intent.getStringExtra(EXTRA_TITLE);
        String body = intent.getStringExtra(EXTRA_BODY);
        int id = intent.getIntExtra(EXTRA_ID, 1001);
        String uid = intent.getStringExtra(EXTRA_UID);
        String docId = intent.getStringExtra(EXTRA_DOC_ID);

        if (title == null) title = "MedTrack";
        if (body == null) body = "Hora de tu medicación";

        NotificationUtils.show(context, id, title, body);

        // Actualizar Firestore para sacar la medicación de "pendientes"
        if (uid != null && !uid.isEmpty() && docId != null && !docId.isEmpty()) {
            Map<String, Object> upd = new HashMap<>();
            upd.put("pendiente", false);

            FirebaseFirestore.getInstance()
                    .collection("usuarios").document(uid)
                    .collection("medicaciones").document(docId)
                    .update(upd)
                    .addOnSuccessListener(aVoid -> Log.d("Receiver", "Medicación marcada como tomada"))
                    .addOnFailureListener(e -> Log.e("Receiver", "Error actualizando Firestore", e));
        }
    }
}