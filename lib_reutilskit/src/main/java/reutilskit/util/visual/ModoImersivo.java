package reutilskit.util.visual;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public final class ModoImersivo {

    private ModoImersivo() { }

    public static void aplicar(Activity atividade) {
        if (atividade == null) return;
        Window window = atividade.getWindow();
        if (window == null) return;

        // 1. Desenhar atrás do Notch (Android 9+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams params = window.getAttributes();
            params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(params);
        }

        // 2. O pulo do gato: usar o post() garante que a janela está pronta antes de esconder
        window.getDecorView().post(() -> {
            WindowCompat.setDecorFitsSystemWindows(window, false);
            
            WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
            if (controller != null) {
                controller.hide(WindowInsetsCompat.Type.systemBars());
                controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        });
    }
}