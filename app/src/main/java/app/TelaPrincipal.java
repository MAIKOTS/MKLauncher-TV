package app;

import android.os.Bundle;
import app.tela.launcher.TelaLauncher;
import reutilskit.ui.atividade.AtividadeReutilskit;

public class TelaPrincipal extends AtividadeReutilskit {

    private TelaLauncher telaLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        telaLauncher = new TelaLauncher(this);
        iniciarNavegador(telaLauncher);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Poderíamos atualizar a lista de apps aqui no futuro, se necessário.
    }
}