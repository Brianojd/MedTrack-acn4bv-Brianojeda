package com.codarini.ojeda.medtrackfinal.utils.EdadUtils;

import java.util.Calendar;

public class EdadUtils {

    public static int calcular(String fecha) {
        if (fecha == null || fecha.trim().isEmpty()) {
            return -1;
        }
        try {
            // formato dd/MM/yyyy
            String[] partes = fecha.trim().split("/");
            if (partes.length != 3) {
                return -1;
            }
            int d = Integer.parseInt(partes[0].trim());
            int m = Integer.parseInt(partes[1].trim()) - 1;
            int y = Integer.parseInt(partes[2].trim());

            Calendar nac = Calendar.getInstance();
            nac.set(y, m, d);

            Calendar hoy = Calendar.getInstance();

            int edad = hoy.get(Calendar.YEAR) - nac.get(Calendar.YEAR);
            if (hoy.get(Calendar.DAY_OF_YEAR) < nac.get(Calendar.DAY_OF_YEAR)) edad--;

            return Math.max(edad, 0);
        } catch (Exception e) {
            return -1;
        }
    }
}