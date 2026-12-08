package reutilskit.util.tela;

import android.content.Context;
import android.util.TypedValue;

/**
 * Utilitário para conversão de medidas de tela (DP, PX, SP).
 */
public class MedidasTela {

    /** Converte DP para Pixels. */
    public static int dpParaPx(Context contexto, float dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, contexto.getResources().getDisplayMetrics());
    }

    /** Converte Pixels para DP. */
    public static float pxParaDp(Context contexto, float px) {
        return px / contexto.getResources().getDisplayMetrics().density;
    }

    /** Converte SP (texto) para Pixels. */
    public static int spParaPx(Context contexto, float sp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, contexto.getResources().getDisplayMetrics());
    }
}