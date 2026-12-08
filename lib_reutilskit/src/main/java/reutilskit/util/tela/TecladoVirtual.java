package reutilskit.util.tela;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

/**
 * Utilitário para controle do teclado virtual (abrir/fechar).
 */
public class TecladoVirtual {

    /** Abre o teclado focando em uma View (ex: EditText). */
    public static void abrir(View view) {
        if (view == null) return;
        view.requestFocus();
        InputMethodManager ime = (InputMethodManager) view.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (ime != null) ime.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
    }

    /** Fecha o teclado virtual da tela atual. */
    public static void fechar(Activity atividade) {
        if (atividade == null) return;
        View view = atividade.getCurrentFocus();
        if (view == null) view = new View(atividade);
        
        InputMethodManager ime = (InputMethodManager) atividade.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (ime != null) ime.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}