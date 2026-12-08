package reutilskit.util.retorno;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.HapticFeedbackConstants;
import android.view.View;

/**
 * Utilitário para fornecer feedback tátil (vibração e háptico).
 */
public class RetornoFisico {

    /** Vibração curta de confirmação (ex: item excluído). */
    public static void sucesso(View view) {
        if (view != null) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
    }

    /** Vibração curta de rejeição (ex: erro de validação). */
    public static void erro(View view) {
        if (view != null) view.performHapticFeedback(HapticFeedbackConstants.REJECT);
    }

    /** Vibração customizada com duração em milissegundos. */
    public static void vibrar(Context contexto, long milissegundos) {
        Vibrator vibrador = (Vibrator) contexto.getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrador != null && vibrador.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrador.vibrate(VibrationEffect.createOneShot(milissegundos, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrador.vibrate(milissegundos);
            }
        }
    }
}