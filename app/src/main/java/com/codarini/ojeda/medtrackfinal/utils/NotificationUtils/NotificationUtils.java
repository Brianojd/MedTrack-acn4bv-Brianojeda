package com.codarini.ojeda.medtrackfinal.utils.NotificationUtils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import androidx.annotation.RequiresPermission;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.codarini.ojeda.medtrackfinal.R;

public class NotificationUtils {

    private static final String TAG = "NotificationUtils";
    public static final String CHANNEL_ID = "medtrack_medicacion";

    public static void createChannel(Context context) {
        if (context == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Recordatorios de medicación",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notificaciones para avisar la toma de medicación");

            NotificationManager nm = context.getSystemService(NotificationManager.class);
            if (nm != null) {
                nm.createNotificationChannel(channel);
            }
        }
    }

    public static NotificationCompat.Builder build(Context context, String title, String body) {
        return new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_name)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    public static void show(Context context, int notifId, String title, String body) {
        if (context == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        try {
            NotificationCompat.Builder builder =
                    new NotificationCompat.Builder(context, CHANNEL_ID)
                            .setSmallIcon(R.drawable.ic_stat_name)
                            .setContentTitle(title)
                            .setContentText(body)
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setAutoCancel(true);

            NotificationManagerCompat.from(context)
                    .notify(notifId, builder.build());
        } catch (SecurityException se) {
            Log.w(TAG, "Permiso de notificaciones no otorgado", se);
        } catch (Exception e) {
            Log.e(TAG, "Error mostrando notificación", e);
        }
    }
}