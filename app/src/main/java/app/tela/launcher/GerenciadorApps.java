package app.tela.launcher;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import reutilskit.util.thread.Assincrono;

public class GerenciadorApps {

    public interface Callback {
        void onCarregado(List<List<ResolveInfo>> resultado);
        void onErro(String mensagem);
    }

    public static void carregar(Context contexto, CacheIcones cacheIcones, Callback callback) {
        Assincrono.executar(
            () -> {
                PackageManager pm = contexto.getPackageManager();
                List<ResolveInfo> listaTV = new ArrayList<>();
                List<ResolveInfo> listaMobile = new ArrayList<>();
                List<ResolveInfo> listaSistema = new ArrayList<>();
                Set<String> pacotesAdicionados = new HashSet<>();

                Intent leanbackIntent = new Intent(Intent.ACTION_MAIN, null);
                leanbackIntent.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
                List<ResolveInfo> tvApps = pm.queryIntentActivities(leanbackIntent, 0);
                
                Intent launcherIntent = new Intent(Intent.ACTION_MAIN, null);
                launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
                List<ResolveInfo> normalApps = pm.queryIntentActivities(launcherIntent, 0);

                for (ResolveInfo app : tvApps) {
                    String pkg = app.activityInfo.packageName;
                    if (pkg.equals(contexto.getPackageName())) continue; 
                    if (pacotesAdicionados.add(pkg)) listaTV.add(app);
                }

                for (ResolveInfo app : normalApps) {
                    String pkg = app.activityInfo.packageName;
                    if (pacotesAdicionados.contains(pkg) || pkg.equals(contexto.getPackageName())) continue;
                    
                    boolean isSystem = (app.activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                    if (isSystem) {
                        if (pacotesAdicionados.add(pkg)) listaSistema.add(app);
                    } else {
                        if (pacotesAdicionados.add(pkg)) listaMobile.add(app);
                    }
                }

                boolean temConfig = false;
                for (ResolveInfo app : listaSistema) {
                    if (app.activityInfo.packageName.toLowerCase().contains("settings")) {
                        temConfig = true; break;
                    }
                }
                if (!temConfig) {
                    Intent settingsIntent = new Intent(android.provider.Settings.ACTION_SETTINGS);
                    ResolveInfo settingsInfo = pm.resolveActivity(settingsIntent, 0);
                    if (settingsInfo != null && pacotesAdicionados.add(settingsInfo.activityInfo.packageName)) {
                        listaSistema.add(settingsInfo);
                    }
                }

                List<ResolveInfo> todas = new ArrayList<>();
                todas.addAll(listaTV);
                todas.addAll(listaMobile);
                todas.addAll(listaSistema);

                if (cacheIcones != null) {
                     cacheIcones.sincronizar(listaTV, true); // Salva banners
                     cacheIcones.sincronizar(listaMobile, false); // Salva ícones
                     cacheIcones.sincronizar(listaSistema, false); // Salva ícones
                }

                List<List<ResolveInfo>> resultado = new ArrayList<>();
                resultado.add(listaTV);
                resultado.add(listaMobile);
                resultado.add(listaSistema);
                return resultado;
            },
            new Assincrono.Resultado<List<List<ResolveInfo>>>() {
                @Override
                public void sucesso(List<List<ResolveInfo>> resultado) {
                    callback.onCarregado(resultado);
                }

                @Override
                public void erro(String mensagem) {
                    callback.onErro(mensagem);
                }
            }
        );
    }
}