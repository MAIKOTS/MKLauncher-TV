package reutilskit.util.formatador;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class FormatadorData {

    /**
     * Converte uma data no formato ISO 8601 (ex: 2026-11-14T12:00:00Z)
     * em um texto amigável: "Hoje às 12:00", "Ontem", "14 Nov 2026", etc.
     */
    public static String formatar(String dataISO) {
        if (dataISO == null || dataISO.isEmpty()) return "";

        try {
            SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            sdfInput.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date data = sdfInput.parse(dataISO);

            Calendar agora = Calendar.getInstance();
            Calendar dataCal = Calendar.getInstance();
            dataCal.setTime(data);

            boolean mesmoAno = agora.get(Calendar.YEAR) == dataCal.get(Calendar.YEAR);
            boolean mesmoDia = mesmoAno && agora.get(Calendar.DAY_OF_YEAR) == dataCal.get(Calendar.DAY_OF_YEAR);

            if (mesmoDia) {
                SimpleDateFormat horaFormat = new SimpleDateFormat("HH:mm", new Locale("pt", "BR"));
                return "Hoje às " + horaFormat.format(data);
            }

            agora.add(Calendar.DAY_OF_YEAR, -1);
            boolean ontem = agora.get(Calendar.YEAR) == dataCal.get(Calendar.YEAR) 
                    && agora.get(Calendar.DAY_OF_YEAR) == dataCal.get(Calendar.DAY_OF_YEAR);
            
            if (ontem) return "Ontem";

            if (mesmoAno) {
                SimpleDateFormat format = new SimpleDateFormat("dd MMM", new Locale("pt", "BR"));
                return format.format(data);
            }

            SimpleDateFormat formatCompleto = new SimpleDateFormat("dd MMM yyyy", new Locale("pt", "BR"));
            return formatCompleto.format(data);

        } catch (Exception e) {
            return dataISO;
        }
    }
}