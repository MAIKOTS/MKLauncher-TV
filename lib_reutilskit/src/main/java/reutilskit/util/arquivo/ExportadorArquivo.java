package reutilskit.util.arquivo;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.io.OutputStream;

public class ExportadorArquivo {

    private static byte[] bytesEmMemoria;
    private static String nomeArquivoAtual;
    private static final int REQUEST_CODE_EXPORT = 998;

    /** Abre a tela do Android para o usuário escolher onde salvar o arquivo */
    public static void salvar(Activity activity, String nome, byte[] bytes) {
        bytesEmMemoria = bytes;
        nomeArquivoAtual = nome;

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_TITLE, nome);
        activity.startActivityForResult(intent, REQUEST_CODE_EXPORT);
    }

    /** Repasse isso no onActivityResult da sua AtividadePrincipal */
    public static boolean processarResultado(Activity activity, int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_CODE_EXPORT) {
            if (resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
                Uri uri = data.getData();
                try (OutputStream os = activity.getContentResolver().openOutputStream(uri)) {
                    if (os != null && bytesEmMemoria != null) {
                        os.write(bytesEmMemoria);
                        Toast.makeText(activity, "Arquivo exportado com sucesso!", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(activity, "Erro ao salvar arquivo: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
            bytesEmMemoria = null;
            nomeArquivoAtual = null;
            return true;
        }
        return false;
    }
}