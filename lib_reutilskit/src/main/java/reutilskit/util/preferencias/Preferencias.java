package reutilskit.util.preferencias;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Wrapper simplificado para SharedPreferences.
 * Elimina o boilerplate de getSharedPreferences().edit().putString().apply().
 */
public final class Preferencias {

    private static SharedPreferences prefs;

    private Preferencias() { }

    public static void inicializar(Context ctx) {
        if (prefs == null) {
            prefs = ctx.getSharedPreferences("reutilskit", Context.MODE_PRIVATE);
        }
    }

    public static void salvar(String chave, String valor) {
        prefs.edit().putString(chave, valor).apply();
    }

    public static String ler(String chave, String padrao) {
        return prefs.getString(chave, padrao);
    }

    public static void remover(String chave) {
        prefs.edit().remove(chave).apply();
    }

    public static void limpar() {
        prefs.edit().clear().apply();
    }
}