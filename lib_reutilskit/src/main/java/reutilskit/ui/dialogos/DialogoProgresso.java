package reutilskit.ui.dialogos;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import reutilskit.util.visual.ModoImersivo;

public class DialogoProgresso {

    private final Context ctx;
    private final Dialog dialog;
    private final TextView mensagemView;
    
    // Referência estática para gerenciar o diálogo atual
    private static DialogoProgresso instanciaAtiva;

    public DialogoProgresso(Context ctx) {
        this.ctx = ctx;
        this.dialog = new Dialog(ctx);
        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.dialog.setCancelable(false); // Bloqueia o botão voltar
        this.dialog.setCanceledOnTouchOutside(false); // Bloqueia toque fora

        // Paleta de cores
        int COR_TEXTO = 0xFFE4E4E7;

        // Container Principal (O Card escuro)
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(24), dp(24), dp(24), dp(24));
        card.setBackgroundResource(
                ctx.getResources().getIdentifier("bg_dialogo_card", "drawable", ctx.getPackageName()));

        // Spinner (Carregamento)
        ProgressBar spinner = new ProgressBar(ctx);
        LinearLayout.LayoutParams lpSpinner = new LinearLayout.LayoutParams(dp(48), dp(48));
        spinner.setLayoutParams(lpSpinner);
        
        // Deixa o spinner com a cor verde do app (API 21+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            spinner.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(0xFF00E676));
        }

        // Texto da Mensagem
        mensagemView = new TextView(ctx);
        mensagemView.setTextColor(COR_TEXTO);
        mensagemView.setTextSize(14);
        mensagemView.setGravity(Gravity.CENTER);
        mensagemView.setPadding(0, dp(16), 0, 0);
        mensagemView.setText("Carregando...");

        card.addView(spinner);
        card.addView(mensagemView);

        // Configuração da Janela
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.CENTER);
            
            // Escurece o fundo
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.dimAmount = 0.5f;
            w.setAttributes(lp);

            // Aplica modo imersivo
            w.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

            // Ocupa a tela toda para centralizar o card
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        }

        // Adiciona o card centralizado
        FrameLayout root = new FrameLayout(ctx);
        root.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.CENTER;
        root.addView(card, flp);

        dialog.setContentView(root);

        dialog.setOnDismissListener(d -> {
            if (ctx instanceof Activity) {
                ModoImersivo.aplicar((Activity) ctx);
            }
            if (instanciaAtiva == this) {
                instanciaAtiva = null;
            }
        });
    }

    // ---------- API FLUÍDA ----------

    public static DialogoProgresso novo(Context ctx) {
        return new DialogoProgresso(ctx);
    }

    public DialogoProgresso mensagem(String texto) {
        this.mensagemView.setText(texto);
        return this;
    }

    public void mostrar() {
        instanciaAtiva = this;
        dialog.show();
    }

    // MUDOU DE NOME: Agora é 'fechar' em vez de 'esconder' para não conflitar com o static
    public void fechar() {
        if (dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    // ---------- MÉTODOS ESTÁTICOS (Atalhos Rápidos) ----------

    public static void mostrar(Context ctx, String mensagem) {
        esconder(); // Fecha qualquer outro que esteja aberto (chama o método estático abaixo)
        novo(ctx).mensagem(mensagem).mostrar();
    }

    public static void atualizarMensagem(String novaMensagem) {
        if (instanciaAtiva != null) {
            instanciaAtiva.mensagem(novaMensagem);
        }
    }

    public static void esconder() {
        if (instanciaAtiva != null) {
            instanciaAtiva.fechar(); // Chama o método de instância renomeado
            instanciaAtiva = null;
        }
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics());
    }
}