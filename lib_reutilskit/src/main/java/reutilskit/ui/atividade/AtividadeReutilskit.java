package reutilskit.ui.atividade;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.FrameLayout;

import reutilskit.ui.navegacao.Navegador;
import reutilskit.util.preferencias.Preferencias;
import reutilskit.util.seletor.SeletorArquivos;
import reutilskit.util.arquivo.ExportadorArquivo;
import reutilskit.util.visual.ModoImersivo;

/**
 * Activity base do Reutilskit.
 * Já configura o Navegador, o Modo Imersivo, o Preferencias e repassa o onActivityResult.
 */
public abstract class AtividadeReutilskit extends Activity {

    protected FrameLayout container;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        
        // Inicializa a infraestrutura da SDK
        Preferencias.inicializar(this);
        
        // Cria o container que vai receber as telas
        container = new FrameLayout(this);
        setContentView(container);

        // Aplica modo imersivo e configura o que fazer no botão voltar
        ModoImersivo.aplicar(this);
        Navegador.aoVoltarSemHistorico(this::finish);
    }

    /**
     * Inicia o Navegador com a tela inicial desejada.
     * Chame isso no onCreate() da sua Activity Principal.
     */
    protected void iniciarNavegador(View telaInicial) {
        Navegador.iniciar(this, container, telaInicial);
    }

    // ---------- CICLO DE VIDA (Modo Imersivo) ----------

    @Override
    protected void onResume() {
        super.onResume();
        reaplicarImersivo();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        reaplicarImersivo();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) reaplicarImersivo();
    }

    private void reaplicarImersivo() {
        new Handler().postDelayed(() -> ModoImersivo.aplicar(this), 150);
    }

    // ---------- REPASSES DA SDK ----------

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        // Repassa para o Seletor de Arquivos e Exportador da SDK
        SeletorArquivos.processarResultado(requestCode, resultCode, data);
        ExportadorArquivo.processarResultado(this, requestCode, resultCode, data);
    }

    @Override
    public void onBackPressed() {
        // O Navegador sabe se deve voltar ou fechar o app
        Navegador.voltar();
    }
}