package reutilskit.util.seletor;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import androidx.documentfile.provider.DocumentFile;

import java.util.ArrayList;
import java.util.List;

/**
 * Facilita a seleção de arquivos e pastas usando o Storage Access Framework (SAF).
 * Oculta a complexidade de Intents, DocumentFile e permissões.
 */
public class SeletorArquivos {

    private static final int REQ_ARQUIVOS = 8001;
    private static final int REQ_PASTA = 8002;

    public interface OnSelecionar {
        void aoSelecionar(List<ArquivoSelecionado> arquivos);
    }

    private final Activity activity;
    private boolean multiplos = false;
    private boolean selecionandoPasta = false;
    private OnSelecionar callback;

    // Referência estática para o processamento no onActivityResult
    private static SeletorArquivos instanciaAtiva;

    private SeletorArquivos(Activity activity) {
        this.activity = activity;
    }

    public static SeletorArquivos novo(Activity activity) {
        return new SeletorArquivos(activity);
    }

    /** Permite selecionar um ou vários arquivos */
    public SeletorArquivos arquivos(boolean permitirMultiplos) {
        this.multiplos = permitirMultiplos;
        this.selecionandoPasta = false;
        return this;
    }

    /** Permite selecionar uma pasta inteira */
    public SeletorArquivos pasta() {
        this.selecionandoPasta = true;
        return this;
    }

    public SeletorArquivos aoSelecionar(OnSelecionar callback) {
        this.callback = callback;
        return this;
    }

    public void abrir() {
        instanciaAtiva = this;

        if (selecionandoPasta) {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            activity.startActivityForResult(intent, REQ_PASTA);
        } else {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            if (multiplos) {
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            }
            activity.startActivityForResult(intent, REQ_ARQUIVOS);
        }
    }

    /**
     * MÉTODO OBRIGATÓRIO NO APP: Deve ser chamado dentro do onActivityResult da Activity.
     * Retorna true se o Seletor conseguiu processar o resultado.
     */
    public static boolean processarResultado(int requestCode, int resultCode, Intent data) {
        if (instanciaAtiva == null) return false;

        if (requestCode == REQ_ARQUIVOS) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                List<ArquivoSelecionado> arquivos = new ArrayList<>();
                if (data.getClipData() != null) {
                    for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                        Uri uri = data.getClipData().getItemAt(i).getUri();
                        arquivos.add(new ArquivoSelecionado(uri, obterNome(instanciaAtiva.activity, uri), null));
                    }
                } else if (data.getData() != null) {
                    Uri uri = data.getData();
                    arquivos.add(new ArquivoSelecionado(uri, obterNome(instanciaAtiva.activity, uri), null));
                }
                if (instanciaAtiva.callback != null) instanciaAtiva.callback.aoSelecionar(arquivos);
            }
            instanciaAtiva = null;
            return true;
        } 
        
        if (requestCode == REQ_PASTA) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                Uri treeUri = data.getData();
                if (treeUri != null) {
                    DocumentFile raiz = DocumentFile.fromTreeUri(instanciaAtiva.activity, treeUri);
                    if (raiz != null && raiz.isDirectory()) {
                        List<ArquivoSelecionado> arquivos = new ArrayList<>();
                        varrerPasta(instanciaAtiva.activity, raiz, raiz.getName() != null ? raiz.getName() : "", arquivos);
                        if (instanciaAtiva.callback != null) instanciaAtiva.callback.aoSelecionar(arquivos);
                    }
                }
            }
            instanciaAtiva = null;
            return true;
        }

        return false;
    }

    private static void varrerPasta(Activity act, DocumentFile dir, String caminho, List<ArquivoSelecionado> lista) {
        for (DocumentFile f : dir.listFiles()) {
            String nome = f.getName();
            if (nome == null) continue;
            String novoCaminho = caminho.isEmpty() ? nome : caminho + "/" + nome;
            
            if (f.isDirectory()) {
                varrerPasta(act, f, novoCaminho, lista);
            } else if (f.isFile()) {
                lista.add(new ArquivoSelecionado(f.getUri(), nome, novoCaminho));
            }
        }
    }

    private static String obterNome(Activity act, Uri uri) {
        String nome = "arquivo";
        try (Cursor cursor = act.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index != -1) nome = cursor.getString(index);
            }
        } catch (Exception ignored) {}
        return nome;
    }
}