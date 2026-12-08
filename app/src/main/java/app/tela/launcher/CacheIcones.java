package app.tela.launcher;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

public class CacheIcones {

    private final File pastaCache;
    private final PackageManager pm;

    public CacheIcones(Context contexto) {
        this.pm = contexto.getPackageManager();
        this.pastaCache = new File(contexto.getFilesDir(), "icones");
        if (!pastaCache.exists()) pastaCache.mkdirs();
    }

    public void sincronizar(List<ResolveInfo> apps, boolean isTV) {
        for (ResolveInfo app : apps) {
            String pacote = app.activityInfo.packageName;
            String sufixo = isTV ? "_banner.png" : "_icon.png";
            File arquivoImagem = new File(pastaCache, pacote + sufixo);

            if (arquivoImagem.exists()) continue;

            try {
                Drawable drawable;
                int targetW = isTV ? 320 : 150; // Banner é mais largo
                int targetH = isTV ? 180 : 150; // Banner tem proporção 16:9

                if (isTV) {
                    drawable = app.activityInfo.applicationInfo.loadBanner(pm);
                } else {
                    drawable = app.loadIcon(pm);
                }

                // Se o app de TV não tiver banner, usa o ícone normal
                if (drawable == null) {
                    drawable = app.loadIcon(pm);
                    targetW = 150;
                    targetH = 150;
                }

                Bitmap bitmapOriginal;
                if (drawable instanceof BitmapDrawable) {
                    bitmapOriginal = ((BitmapDrawable) drawable).getBitmap();
                } else {
                    int w = drawable.getIntrinsicWidth() > 0 ? drawable.getIntrinsicWidth() : targetW;
                    int h = drawable.getIntrinsicHeight() > 0 ? drawable.getIntrinsicHeight() : targetH;
                    bitmapOriginal = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(bitmapOriginal);
                    drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
                    drawable.draw(canvas);
                }
                
                Bitmap bitmapOtimizado = Bitmap.createScaledBitmap(bitmapOriginal, targetW, targetH, true);
                FileOutputStream fos = new FileOutputStream(arquivoImagem);
                bitmapOtimizado.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.close();
                bitmapOtimizado.recycle();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    public Bitmap carregarImagem(String pacote, boolean isTV) {
        String sufixo = isTV ? "_banner.png" : "_icon.png";
        File arquivo = new File(pastaCache, pacote + sufixo);
        if (arquivo.exists()) {
            return BitmapFactory.decodeFile(arquivo.getAbsolutePath());
        }
        return null;
    }
}