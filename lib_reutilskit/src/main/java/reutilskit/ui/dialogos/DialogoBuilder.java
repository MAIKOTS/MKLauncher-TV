package reutilskit.ui.dialogos;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import reutilskit.util.visual.ModoImersivo;

public class DialogoBuilder {

    public interface OnFormularioSubmit { void onSubmit(Formulario form); }

    private final Context ctx;
    private final Dialog dialog;
    private final LinearLayout card;
    private final LinearLayout containerFormulario;
    
    private final List<EditText> listaInputs = new ArrayList<>();
    private final List<CheckBox> listaCheckboxes = new ArrayList<>();

    private TextView tituloView;
    private TextView mensagemView;
    private View conteudoCustomView;
    private LinearLayout listaAcoesView;
    
    private String txtPositivo = "OK";
    private String txtNegativo = "Cancelar";
    private int corPositivo = 0xFF00E676;
    private int corNegativo = 0xFFA1A1AA;
    private Runnable acaoPositiva;
    private Runnable acaoNegativa;
    private DialogoApp.OnInput onInputPadrao;
    private OnFormularioSubmit onFormularioSubmit;

    private static final int COR_TITULO    = 0xFFF4F4F5;
    private static final int COR_TEXTO     = 0xFFE4E4E7;
    private static final int COR_SECUNDARIO= 0xFFA1A1AA;
    private static final int COR_HINT      = 0xFF52525B;
    private static final int COR_VERMELHO  = 0xFFFF5252;

    public DialogoBuilder(Context ctx) {
        this.ctx = ctx;
        this.dialog = new Dialog(ctx);
        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        
        this.card = new LinearLayout(ctx);
        this.card.setOrientation(LinearLayout.VERTICAL);
        this.card.setBackgroundResource(ctx.getResources().getIdentifier("bg_dialogo_card", "drawable", ctx.getPackageName()));
        this.card.setPadding(dp(18), dp(16), dp(18), dp(16));

        this.containerFormulario = new LinearLayout(ctx);
        this.containerFormulario.setOrientation(LinearLayout.VERTICAL);
        this.containerFormulario.setPadding(0, dp(10), 0, dp(10));
    }

    // ---------- CONFIGURAÇÕES FLUÍDAS ----------

    public DialogoBuilder titulo(String texto) {
        tituloView = new TextView(ctx);
        tituloView.setText(texto);
        tituloView.setTextColor(COR_TITULO);
        tituloView.setTextSize(14);
        tituloView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return this;
    }

    public DialogoBuilder mensagem(String texto) {
        mensagemView = new TextView(ctx);
        mensagemView.setText(texto);
        mensagemView.setTextColor(COR_SECUNDARIO);
        mensagemView.setTextSize(12);
        mensagemView.setPadding(0, dp(8), 0, dp(8));
        return this;
    }

    public DialogoBuilder conteudo(View view) {
        this.conteudoCustomView = view;
        return this;
    }

    // Cria um campo de texto formatado
    public DialogoBuilder campoTexto(String hint, int maxLength) {
        EditText input = new EditText(ctx);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setTextColor(COR_TEXTO);
        input.setHintTextColor(COR_HINT);
        input.setBackgroundResource(ctx.getResources().getIdentifier("bg_dialogo_input", "drawable", ctx.getPackageName()));
        input.setPadding(dp(10), dp(8), dp(10), dp(8));
        input.setTypeface(Typeface.MONOSPACE);
        input.setTextSize(12);
        if (maxLength > 0) {
            input.setFilters(new android.text.InputFilter[]{ new android.text.InputFilter.LengthFilter(maxLength) });
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        input.setLayoutParams(lp);
        
        containerFormulario.addView(input);
        listaInputs.add(input);
        return this;
    }
    
    public DialogoBuilder textoInicial(String texto) {
    if (!listaInputs.isEmpty() && texto != null) {
        listaInputs.get(0).setText(texto);
        listaInputs.get(0).setSelection(texto.length()); // Coloca o cursor no final
    }
    return this;
}

    // Mantido para compatibilidade com inputs simples
    public DialogoBuilder input(String hint, int maxLength, DialogoApp.OnInput callback) {
        this.onInputPadrao = callback;
        return campoTexto(hint, maxLength);
    }

    // Cria um checkbox
    public DialogoBuilder checkbox(String texto, boolean marcadoPorPadrao) {
        CheckBox check = new CheckBox(ctx);
        check.setText(texto);
        check.setTextColor(COR_TEXTO);
        check.setChecked(marcadoPorPadrao);
        containerFormulario.addView(check);
        listaCheckboxes.add(check);
        return this;
    }

    public DialogoBuilder listaAcoes(List<ItemAcao> itens) {
        listaAcoesView = new LinearLayout(ctx);
        listaAcoesView.setOrientation(LinearLayout.VERTICAL);
        
        for (final ItemAcao item : itens) {
            LinearLayout linha = new LinearLayout(ctx);
            linha.setOrientation(LinearLayout.HORIZONTAL);
            linha.setGravity(Gravity.CENTER_VERTICAL);
            linha.setBackgroundResource(ctx.getResources().getIdentifier("bg_dialogo_item", "drawable", ctx.getPackageName()));
            linha.setClickable(true);
            linha.setFocusable(true);
            linha.setPadding(dp(18), dp(12), dp(18), dp(12));

            if (item.iconeRes != 0) {
                ImageView icone = new ImageView(ctx);
                icone.setImageResource(item.iconeRes);
                int cor = item.cor != 0 ? item.cor : COR_SECUNDARIO;
                icone.setColorFilter(cor);
                LinearLayout.LayoutParams lpIcone = new LinearLayout.LayoutParams(dp(18), dp(18));
                lpIcone.rightMargin = dp(14);
                icone.setLayoutParams(lpIcone);
                linha.addView(icone);
            }

            TextView tv = new TextView(ctx);
            tv.setText(item.texto);
            tv.setTextSize(13);
            tv.setTextColor(item.cor != 0 ? item.cor : COR_TEXTO);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            linha.addView(tv);

            linha.setOnClickListener(v -> {
                dialog.dismiss();
                if (item.acao != null) item.acao.run();
            });

            listaAcoesView.addView(linha);
        }
        return this;
    }

    public DialogoBuilder botaoPositivo(String texto, OnFormularioSubmit acao) {
        this.txtPositivo = texto;
        this.onFormularioSubmit = acao;
        return this;
    }

    public DialogoBuilder botaoPositivo(String texto, Runnable acao) {
        this.txtPositivo = texto;
        this.acaoPositiva = acao;
        return this;
    }

    public DialogoBuilder botaoNegativo(String texto, Runnable acao) {
        this.txtNegativo = texto;
        this.acaoNegativa = acao;
        return this;
    }

    public DialogoBuilder destrutivo() {
        this.corPositivo = COR_VERMELHO;
        return this;
    }

    // ---------- MONTAGEM FINAL ----------

    public Dialog mostrar() {
        // 1. Monta a estrutura do Card
        if (tituloView != null) {
            card.addView(tituloView);
            View espaco = new View(ctx);
            espaco.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(12)));
            card.addView(espaco);
        }
        
        if (mensagemView != null) card.addView(mensagemView);
        
        if (containerFormulario.getChildCount() > 0) {
            card.addView(containerFormulario);
        }

        if (listaAcoesView != null) {
            card.addView(listaAcoesView);
        } else if (conteudoCustomView != null) {
            card.addView(conteudoCustomView);
        }

        // 2. Adiciona a barra de botões
        if ((txtPositivo != null && !txtPositivo.isEmpty()) || (txtNegativo != null && !txtNegativo.isEmpty())) {
            LinearLayout barra = new LinearLayout(ctx);
            barra.setOrientation(LinearLayout.HORIZONTAL);
            barra.setGravity(Gravity.END);
            LinearLayout.LayoutParams lpBarra = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpBarra.topMargin = dp(12);
            barra.setLayoutParams(lpBarra);

            if (txtNegativo != null && !txtNegativo.isEmpty()) {
                barra.addView(criarBotaoTexto(txtNegativo, corNegativo, () -> {
                    dialog.dismiss();
                    if (acaoNegativa != null) acaoNegativa.run();
                }));
            }

            if (txtPositivo != null && !txtPositivo.isEmpty()) {
                barra.addView(criarBotaoTexto(txtPositivo, corPositivo, () -> {
                    if (onFormularioSubmit != null) {
                        onFormularioSubmit.onSubmit(new Formulario(listaInputs, listaCheckboxes));
                        dialog.dismiss();
                    } else if (onInputPadrao != null && !listaInputs.isEmpty()) {
                        onInputPadrao.onInput(listaInputs.get(0).getText().toString().trim());
                        dialog.dismiss();
                    } else {
                        if (acaoPositiva != null) acaoPositiva.run();
                        dialog.dismiss();
                    }
                }));
            }
            card.addView(barra);
        }

        // 3. Configuração da Janela
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.CENTER); 
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lpJanela = w.getAttributes();
            lpJanela.dimAmount = 0.8f; 
            w.setAttributes(lpJanela);

            aplicarImersivo(w);
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);

            FrameLayout root = new FrameLayout(ctx);
            root.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            int larguraTela = ctx.getResources().getDisplayMetrics().widthPixels;
            int largura = (int) (larguraTela * 0.85f);
            int capDp = dp(360);
            if (largura > capDp) largura = capDp;

            ScrollView scroll = new ScrollView(ctx);
            scroll.setFillViewport(true);
            
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(largura, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.gravity = Gravity.CENTER;
            flp.setMargins(dp(16), dp(16), dp(16), dp(16));
            
            scroll.setLayoutParams(flp);
            scroll.addView(card);
            root.addView(scroll);
            
            root.setOnClickListener(v -> dialog.dismiss());
            card.setClickable(true); 
            
            dialog.setContentView(root);
        }

        dialog.setOnDismissListener(d -> {
            if (ctx instanceof Activity) {
                ModoImersivo.aplicar((Activity) ctx);
            }
        });

        dialog.show();

        if (!listaInputs.isEmpty()) {
            listaInputs.get(0).requestFocus();
            if (w != null) {
                w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
        }

        return dialog;
    }

    private TextView criarBotaoTexto(String texto, int cor, Runnable onClick) {
        TextView b = new TextView(ctx);
        b.setText(texto);
        b.setTextColor(cor);
        b.setTextSize(12);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setPadding(dp(12), dp(8), dp(12), dp(8));
        b.setBackgroundResource(ctx.getResources().getIdentifier("bg_dialogo_botao", "drawable", ctx.getPackageName()));
        b.setClickable(true);
        b.setFocusable(true);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(2);
        b.setLayoutParams(lp);

        b.setOnClickListener(v -> onClick.run());
        return b;
    }

    private void aplicarImersivo(Window w) {
        w.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics());
    }
}