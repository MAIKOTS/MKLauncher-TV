package app.tela.launcher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import app.R;
import reutilskit.ui.dialogos.DialogoApp;
import reutilskit.ui.dialogos.ItemAcao;

public class MenuOpcoes {

    public interface Callback {
        void aoRecarregar();
    }

    public static void mostrar(Context contexto, Callback callback) {
        List<ItemAcao> itens = new ArrayList<>();
        
        // Cor branca para o texto normal
        int corTexto = Color.parseColor("#ECECF1");
        // Cor vermelha para ações destrutivas ou de reiniciar
        int corAlerta = Color.parseColor("#F44747");

        itens.add(new ItemAcao(0, contexto.getString(R.string.menu_limpar_memoria), corTexto, () -> limparMemoria(contexto)));
        itens.add(new ItemAcao(0, "Atualizar Lista de Apps", corTexto, () -> atualizarApps(contexto, callback)));
        itens.add(new ItemAcao(0, "Informações do Sistema", corTexto, () -> infoSistema(contexto)));
        itens.add(new ItemAcao(0, "Reiniciar Launcher", corAlerta, () -> reiniciarLauncher(contexto)));
        itens.add(new ItemAcao(0, contexto.getString(R.string.menu_configuracoes), corTexto, () -> abrirConfiguracoes(contexto)));
        itens.add(new ItemAcao(0, "Cancelar", 0xFFA1A1AA, null));

        // Usa a sua biblioteca que já está 100% configurada
        DialogoApp.listaAcoes(contexto, "Opções", itens);
    }

    private static void limparMemoria(Context contexto) {
        try {
            android.app.ActivityManager am = (android.app.ActivityManager) contexto.getSystemService(Context.ACTIVITY_SERVICE);
            PackageManager pm = contexto.getPackageManager();
            List<ApplicationInfo> appsInstalados = pm.getInstalledApplications(0);
            int appsFechados = 0;

            for (ApplicationInfo app : appsInstalados) {
                if (app.packageName.equals(contexto.getPackageName())) continue;
                am.killBackgroundProcesses(app.packageName);
                appsFechados++;
            }
            
            System.gc();
            Runtime.getRuntime().gc();

            DialogoApp.mensagem(contexto, "Sucesso", "Memória RAM liberada!\n" + appsFechados + " apps em segundo plano foram encerrados.");
        } catch (Exception e) {
            DialogoApp.mensagem(contexto, "Aviso", "O sistema bloqueou a limpeza total.");
        }
    }

    private static void atualizarApps(Context contexto, Callback callback) {
        File pasta = new File(contexto.getFilesDir(), "icones");
        if (pasta.exists()) {
            File[] arquivos = pasta.listFiles();
            if (arquivos != null) {
                for (File f : arquivos) f.delete();
            }
        }
        
        if (callback != null) callback.aoRecarregar();
        DialogoApp.mensagem(contexto, "Sucesso", "Lista de apps e ícones recarregada!");
    }

    private static void infoSistema(Context contexto) {
        android.app.ActivityManager am = (android.app.ActivityManager) contexto.getSystemService(Context.ACTIVITY_SERVICE);
        android.app.ActivityManager.MemoryInfo mi = new android.app.ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);

        String totalFormat = android.text.format.Formatter.formatFileSize(contexto, mi.totalMem);
        String disponivelFormat = android.text.format.Formatter.formatFileSize(contexto, mi.availMem);
        long usadaBytes = mi.totalMem - mi.availMem;
        String usadaFormat = android.text.format.Formatter.formatFileSize(contexto, usadaBytes);

        String info = "Memória RAM:\n"
                + "• Total: " + totalFormat + "\n"
                + "• Em uso: " + usadaFormat + "\n"
                + "• Livre: " + disponivelFormat;

        DialogoApp.mensagem(contexto, "Informações da TV Box", info);
    }

    private static void reiniciarLauncher(Context contexto) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        contexto.startActivity(intent);

        if (contexto instanceof Activity) {
            ((Activity) contexto).finishAffinity();
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Process.killProcess(Process.myPid());
            System.exit(0);
        }, 300);
    }

    private static void abrirConfiguracoes(Context contexto) {
        try {
            contexto.startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception ignored) { }
    }
}