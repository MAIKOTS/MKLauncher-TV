package reutilskit.ui.componentes;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.util.TypedValue;

public class Aviso {

    public static void sucesso(Activity activity, String mensagem) {
        mostrar(activity, mensagem, 0xFF00E676); // Verde
    }

    public static void erro(Activity activity, String mensagem) {
        mostrar(activity, mensagem, 0xFFFF5252); // Vermelho
    }

    public static void neutro(Activity activity, String mensagem) {
        mostrar(activity, mensagem, 0xFFA1A1AA); // Cinza
    }

    private static void mostrar(Activity activity, String mensagem, int corIcone) {
        if (activity == null) return;

        ViewGroup root = (ViewGroup) activity.findViewById(android.R.id.content);
        
        // Cria o container do aviso
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);
        container.setPadding(dp(activity, 16), dp(activity, 12), dp(activity, 16), dp(activity, 12));
        container.setBackgroundColor(0xFF252526); // Fundo escuro
        
        // Borda sutil
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(0xFF252526);
        bg.setCornerRadius(dp(activity, 8));
        bg.setStroke(dp(activity, 1), 0xFF3E3E42);
        container.setBackground(bg);

        // Bolinha colorida
        View bolinha = new View(activity);
        LinearLayout.LayoutParams lpBolinha = new LinearLayout.LayoutParams(dp(activity, 10), dp(activity, 10));
        lpBolinha.setMarginEnd(dp(activity, 12));
        bolinha.setLayoutParams(lpBolinha);
        android.graphics.drawable.GradientDrawable bgBolinha = new android.graphics.drawable.GradientDrawable();
        bgBolinha.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        bgBolinha.setColor(corIcone);
        bolinha.setBackground(bgBolinha);
        container.addView(bolinha);

        // Texto
        TextView txt = new TextView(activity);
        txt.setText(mensagem);
        txt.setTextColor(0xFFE4E4E7);
        txt.setTextSize(14);
        container.addView(txt);

        // Posiciona na parte inferior da tela
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        params.bottomMargin = dp(activity, 40);
        
        root.addView(container, params);

        // Animação de entrada
        container.setAlpha(0f);
        container.setTranslationY(dp(activity, 50));
        container.animate().alpha(1f).translationY(0f).setDuration(300).start();

        // Remove após 3 segundos
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            container.animate().alpha(0f).translationY(dp(activity, 50)).setDuration(300).withEndAction(() -> {
                root.removeView(container);
            }).start();
        }, 3000);
    }

    private static int dp(Activity activity, int valor) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, valor, activity.getResources().getDisplayMetrics());
    }
}