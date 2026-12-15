package com.codarini.ojeda.medtrackfinal.utils.MedicacionAlarmSheduler;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.codarini.ojeda.medtrackfinal.receiver.MedicacionReceiver;
import com.codarini.ojeda.medtrackfinal.utils.NotificationUtils.NotificationUtils;

import java.util.Calendar;
import java.util.Locale;

public class MedicacionAlarmScheduler {

    private static final String TAG = "MedicacionAlarmSched";

    // Convierte "HH:mm" a Calendar (hoy, o mañana si ya pasó)
    private static Calendar nextTrigger(String horaHHmm) {
        String[] parts = horaHHmm.split(":");
        int hh = Integer.parseInt(parts[0]);
        int mm = Integer.parseInt(parts[1]);

        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, hh);
        c.set(Calendar.MINUTE, mm);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        // Si ya pasó la hora, lo programamos para mañana
        if (c.getTimeInMillis() <= System.currentTimeMillis()) {
            c.add(Calendar.DAY_OF_YEAR, 1);
        }
        return c;
    }

    private static PendingIntent buildPI(Context ctx, int notifId, String title, String body, String uid, String docId) {
        Intent i = new Intent(ctx, MedicacionReceiver.class);
        i.putExtra(MedicacionReceiver.EXTRA_ID, notifId);
        i.putExtra(MedicacionReceiver.EXTRA_TITLE, title);
        i.putExtra(MedicacionReceiver.EXTRA_BODY, body);
        i.putExtra(MedicacionReceiver.EXTRA_UID, uid);
        i.putExtra(MedicacionReceiver.EXTRA_DOC_ID, docId);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        // requestCode = notifId para que sea único por medicamento
        return PendingIntent.getBroadcast(ctx, notifId, i, flags);
    }

    public static void schedule(Context ctx, int notifId, String horaHHmm, String nombreMed, String extraInfo, String uid, String docId, long timeInMillis) {
        if (ctx == null) return;
        NotificationUtils.createChannel(ctx);

        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        String title = "Hora de tu medicación";
        String body = String.format(Locale.getDefault(),
                "%s %s",
                nombreMed != null ? nombreMed : "",
                (extraInfo != null && !extraInfo.isEmpty() ? ("- " + extraInfo) : "")).trim();

        PendingIntent pi = buildPI(ctx, notifId, title, body, uid, docId);

        boolean canExact = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            canExact = am.canScheduleExactAlarms();
        }

        try {
            if (canExact) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pi);
                } else {
                    am.setExact(AlarmManager.RTC_WAKEUP, timeInMillis, pi);
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pi);
                } else {
                    am.set(AlarmManager.RTC_WAKEUP, timeInMillis, pi);
                }
            }
        } catch (SecurityException se) {
            Log.w(TAG, "Sin permiso para alarma exacta; usando alarma inexacta como fallback", se);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pi);
            } else {
                am.set(AlarmManager.RTC_WAKEUP, timeInMillis, pi);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error programando alarma", e);
        }
    }

    public static void cancel(Context ctx, int notifId) {
        if (ctx == null) return;
        try {
            AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;

            PendingIntent pi = buildPI(ctx, notifId, "x", "x", "", "");
            am.cancel(pi);
        } catch (Exception e) {
            Log.e(TAG, "Error cancelando alarma", e);
        }
    }
}