package reutilskit.util.seletor;

import android.content.Context;
import android.net.Uri;
import android.provider.OpenableColumns;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Representa um arquivo ou pasta selecionada pelo usuário.
 */
public class ArquivoSelecionado {

    private final Uri uri;
    private final String nome;
    private final String caminhoRelativo; // Usado quando seleciona uma pasta inteira

    public ArquivoSelecionado(Uri uri, String nome, String caminhoRelativo) {
        this.uri = uri;
        this.nome = nome;
        this.caminhoRelativo = caminhoRelativo;
    }

    public Uri getUri() { return uri; }

    public String getNome() { return nome; }

    public String getCaminhoRelativo() { return caminhoRelativo; }

    /**
     * Lê todo o conteúdo do arquivo e retorna um array de bytes.
     * Excelente para fazer upload de imagens, PDFs, etc.
     */
    public byte[] lerBytes(Context context) throws Exception {
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            if (is == null) throw new Exception("Não foi possível abrir o arquivo.");
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int len;
            while ((len = is.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            return baos.toByteArray();
        }
    }
}