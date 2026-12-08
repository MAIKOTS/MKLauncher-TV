package reutilskit.util.acoes;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

/**
 * Utilitário para disparar Intents externas (links, compartilhar, e-mail).
 */
public class AcoesExternas {

    /** Abre um link no navegador ou app correspondente. */
    public static void abrirLink(Context contexto, String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        contexto.startActivity(intent);
    }

    /** Abre o menu de compartilhamento do sistema. */
    public static void compartilharTexto(Context contexto, String titulo, String texto) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, titulo);
        intent.putExtra(Intent.EXTRA_TEXT, texto);
        contexto.startActivity(Intent.createChooser(intent, "Compartilhar via").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    /** Abre o aplicativo de e-mail padrão. */
    public static void enviarEmail(Context contexto, String destinatario, String assunto, String corpo) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{destinatario});
        intent.putExtra(Intent.EXTRA_SUBJECT, assunto);
        intent.putExtra(Intent.EXTRA_TEXT, corpo);
        contexto.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }
}