package reutilskit.util.transferencia;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

/**
 * Utilitário para interagir com a área de transferência (copiar e colar).
 */
public class AreaTransferencia {

    /** Copia um texto para a área de transferência e avisa o usuário. */
    public static void copiar(Context contexto, String texto) {
        ClipboardManager gerenciador = (ClipboardManager) contexto.getSystemService(Context.CLIPBOARD_SERVICE);
        if (gerenciador != null) {
            gerenciador.setPrimaryClip(ClipData.newPlainText("Reutilskit", texto));
            Toast.makeText(contexto, "Texto copiado!", Toast.LENGTH_SHORT).show();
        }
    }

    /** Recupera o texto atual da área de transferência. Retorna vazio se não houver. */
    public static String colar(Context contexto) {
        ClipboardManager gerenciador = (ClipboardManager) contexto.getSystemService(Context.CLIPBOARD_SERVICE);
        if (gerenciador != null && gerenciador.hasPrimaryClip() && gerenciador.getPrimaryClip() != null) {
            ClipData.Item item = gerenciador.getPrimaryClip().getItemAt(0);
            if (item != null && item.getText() != null) {
                return item.getText().toString();
            }
        }
        return "";
    }
}