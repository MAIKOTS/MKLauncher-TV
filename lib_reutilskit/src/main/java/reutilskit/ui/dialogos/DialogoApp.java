package reutilskit.ui.dialogos;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/**
 * Fachada para o DialogoBuilder.
 * Pode ser usado de forma rápida (métodos estáticos) ou fluída (DialogoApp.novo(ctx)...).
 */
public final class DialogoApp {

    public interface OnConfirmar { void onConfirmar(); }
    public interface OnInput     { void onInput(String valor); }
    public interface OnEscolha   { void onEscolha(int posicao, String valor); }

    private DialogoApp() { }

    /** Ponto de entrada para a nova API fluída. */
    public static DialogoBuilder novo(Context ctx) {
        return new DialogoBuilder(ctx);
    }

    // ---------- MÉTODOS DE ATALHO (COMPATIBILIDADE) ----------

    public static Dialog confirmar(Context ctx, String titulo, String mensagem, 
                                   String textoPositivo, String textoNegativo, 
                                   final OnConfirmar onConfirmar) {
        return confirmar(ctx, titulo, mensagem, textoPositivo, textoNegativo, false, onConfirmar);
    }

    public static Dialog confirmar(Context ctx, String titulo, String mensagem, 
                                   String textoPositivo, String textoNegativo, 
                                   boolean destrutivo, final OnConfirmar onConfirmar) {
        DialogoBuilder builder = novo(ctx)
                .titulo(titulo)
                .mensagem(mensagem)
                .botaoPositivo(textoPositivo, () -> { if (onConfirmar != null) onConfirmar.onConfirmar(); })
                .botaoNegativo(textoNegativo, null);
        if (destrutivo) builder.destrutivo();
        return builder.mostrar();
    }

    public static Dialog mensagem(Context ctx, String titulo, String mensagem) {
        // O cast (Runnable) resolve a ambiguidade
        return novo(ctx)
                .titulo(titulo)
                .mensagem(mensagem)
                .botaoPositivo("OK", (Runnable) null)
                .botaoNegativo(null, null)
                .mostrar();
    }

    public static Dialog input(Context ctx, String titulo, String hint, String valorInicial, final OnInput onInput) {
        return input(ctx, titulo, hint, valorInicial, -1, onInput);
    }

    public static Dialog input(Context ctx, String titulo, String hint, String valorInicial, int maxLength, final OnInput onInput) {
    DialogoBuilder builder = novo(ctx)
            .titulo(titulo)
            .input(hint, maxLength, onInput);
    
    // Se veio um valor inicial, aplica antes de mostrar
    if (valorInicial != null && !valorInicial.isEmpty()) {
        builder.textoInicial(valorInicial);
    }
    
    return builder
            .botaoPositivo("OK", (Runnable) null)
            .botaoNegativo("Cancelar", null)
            .mostrar();
}

    public static Dialog customizado(Context ctx, String titulo, View conteudo, 
                                     String textoPositivo, String textoNegativo, 
                                     final OnConfirmar onConfirmar) {
        return novo(ctx)
                .titulo(titulo)
                .conteudo(conteudo)
                .botaoPositivo(textoPositivo, () -> { if (onConfirmar != null) onConfirmar.onConfirmar(); })
                .botaoNegativo(textoNegativo, null)
                .mostrar();
    }

    public static Dialog listaAcoes(Context ctx, String titulo, List<ItemAcao> itens) {
        return novo(ctx)
                .titulo(titulo)
                .listaAcoes(itens)
                .botaoPositivo(null, (Runnable) null) // Cast aqui
                .botaoNegativo(null, null)
                .mostrar();
    }

    // ==========================================================
    //  4. Seleção única (Refatorado para usar o Builder)
    // ==========================================================
    public static Dialog selecaoUnica(Context ctx, String titulo, final String[] opcoes, int idxAtual, final OnEscolha onEscolha) {
        
        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);

        final Dialog[] dialogRef = new Dialog[1]; // Usado para fechar o diálogo na ação

        for (int i = 0; i < opcoes.length; i++) {
            final int pos = i;
            final String opcao = opcoes[i];
            final boolean selecionado = (i == idxAtual);

            LinearLayout linha = new LinearLayout(ctx);
            linha.setOrientation(LinearLayout.HORIZONTAL);
            linha.setGravity(Gravity.CENTER_VERTICAL);
            linha.setBackgroundResource(ctx.getResources().getIdentifier("bg_dialogo_item", "drawable", ctx.getPackageName()));
            linha.setClickable(true);
            linha.setFocusable(true);
            linha.setPadding(dp(ctx, 18), dp(ctx, 11), dp(ctx, 18), dp(ctx, 11));

            TextView check = new TextView(ctx);
            check.setGravity(Gravity.CENTER);
            check.setTextSize(13);
            check.setText(selecionado ? "●" : "○");
            check.setTextColor(selecionado ? 0xFF00E676 : 0xFF27272A);
            LinearLayout.LayoutParams lpCheck = new LinearLayout.LayoutParams(dp(ctx, 18), dp(ctx, 18));
            lpCheck.rightMargin = dp(ctx, 12);
            check.setLayoutParams(lpCheck);
            linha.addView(check);

            TextView tv = new TextView(ctx);
            tv.setText(opcao);
            tv.setTextSize(13);
            tv.setTextColor(selecionado ? 0xFF00E676 : 0xFFE4E4E7);
            tv.setTypeface(Typeface.MONOSPACE, selecionado ? Typeface.BOLD : Typeface.NORMAL);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            linha.addView(tv);

            linha.setOnClickListener(v -> {
                if (dialogRef[0] != null) dialogRef[0].dismiss();
                if (onEscolha != null) onEscolha.onEscolha(pos, opcao);
            });

            container.addView(linha);
        }

        dialogRef[0] = novo(ctx)
                .titulo(titulo)
                .conteudo(container)
                .botaoPositivo(null, (Runnable) null) // Cast aqui
                .botaoNegativo(null, null)
                .mostrar();

        return dialogRef[0];
    }

    private static int dp(Context ctx, int v) {
        return (int) android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_DIP, v,
                ctx.getResources().getDisplayMetrics());
    }
}