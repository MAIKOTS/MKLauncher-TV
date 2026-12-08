package app.tela.launcher;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;

import reutilskit.ui.dialogos.DialogoApp;
import reutilskit.ui.dialogos.ItemAcao;

public class MenuAppContexto {

    public static void mostrar(Context contexto, String pacote) {
        PackageManager pm = contexto.getPackageManager();
        List<ItemAcao> itens = new ArrayList<>();

        try {
            ApplicationInfo info = pm.getApplicationInfo(pacote, 0);
            String nomeApp = pm.getApplicationLabel(info).toString();
            boolean isSystemApp = (info.flags & ApplicationInfo.FLAG_SYSTEM) != 0;

            // 1. Desinstalar (Apenas se não for app de sistema)
            if (!isSystemApp) {
                itens.add(new ItemAcao(0, "Desinstalar " + nomeApp, 0xFFFF5252, () -> {
                    Intent intent = new Intent(Intent.ACTION_DELETE);
                    intent.setData(Uri.parse("package:" + pacote));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    contexto.startActivity(intent);
                }));
            }

            // 2. Gerenciar no Sistema (Abre a tela onde tem Forçar Parada, Limpar Dados, etc.)
            itens.add(new ItemAcao(0, "Forçar parada / Limpar Dados", 0, () -> {
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + pacote));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                contexto.startActivity(intent);
            }));

            // 3. Congelar / Desativar (Aviso: Exige ação manual na tela do sistema na maioria dos casos)
            if (!isSystemApp) {
                itens.add(new ItemAcao(0, "Desativar / Congelar App", 0, () -> {
                    // Abre a mesma tela de detalhes. O usuário deverá clicar em "Desativar" lá.
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:" + pacote));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    contexto.startActivity(intent);
                    
                    DialogoApp.mensagem(contexto, "Aviso", "Para congelar, clique no botão 'Desativar' na tela que abriu.");
                }));
            }

        } catch (PackageManager.NameNotFoundException e) {
            DialogoApp.mensagem(contexto, "Erro", "App não encontrado no sistema.");
        }

        itens.add(new ItemAcao(0, "Cancelar", 0, null));

        DialogoApp.listaAcoes(contexto, "Opções do App", itens);
    }
}