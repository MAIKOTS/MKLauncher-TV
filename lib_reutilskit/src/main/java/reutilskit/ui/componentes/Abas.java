package reutilskit.ui.componentes;

import android.graphics.Typeface;
import android.view.View;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Gerenciador de Abas customizadas em um layout.
 * Alterna entre visibilidade de containers e estilização dos títulos das abas.
 */
public class Abas {

    private final List<TextView> textosAbas;
    private final List<View> containers;
    private int corAtiva = 0xFF00E676;   // Verde padrão
    private int corInativa = 0xFF858585; // Cinza padrão
    private OnAbaSelecionada listener;

    public interface OnAbaSelecionada {
        void onSelecionada(int posicao);
    }

    private Abas(List<TextView> textosAbas, List<View> containers) {
        this.textosAbas = textosAbas;
        this.containers = containers;
    }

    /**
     * Inicia a configuração das abas.
     * @param textosAsAbas As TextViews que representam os títulos (na ordem).
     * @param containersOsContainers As Views que representam o conteúdo (na ordem).
     */
    public static Abas novo(TextView[] textosAsAbas, View[] containersOsContainers) {
        return new Abas(Arrays.asList(textosAsAbas), Arrays.asList(containersOsContainers));
    }

    /** Define a cor da aba ativa (padrão: verde) */
    public Abas corAtiva(int cor) {
        this.corAtiva = cor;
        return this;
    }

    /** Define a cor das abas inativas (padrão: cinza) */
    public Abas corInativa(int cor) {
        this.corInativa = cor;
        return this;
    }

    /** Callback para quando uma aba for clicada (útil para carregar dados só quando a aba for aberta) */
    public Abas aoSelecionar(OnAbaSelecionada listener) {
        this.listener = listener;
        return this;
    }

    /** Aplica as configurações, configura os cliques e seleciona a primeira aba por padrão */
    public void iniciar() {
        iniciar(0);
    }

    /** Aplica as configurações e seleciona a aba de índice específico */
    public void iniciar(int abaInicial) {
        if (textosAbas.size() != containers.size()) {
            throw new IllegalArgumentException("A quantidade de abas precisa ser igual à quantidade de containers.");
        }

        for (int i = 0; i < textosAbas.size(); i++) {
            final int posicao = i;
            textosAbas.get(i).setOnClickListener(v -> selecionar(posicao));
        }

        selecionar(abaInicial);
    }

    private void selecionar(int posicao) {
        // Atualiza a cor e estilo dos textos
        for (int i = 0; i < textosAbas.size(); i++) {
            TextView txt = textosAbas.get(i);
            boolean isAtiva = (i == posicao);

            txt.setTextColor(isAtiva ? corAtiva : corInativa);
            txt.setTypeface(null, isAtiva ? Typeface.BOLD : Typeface.NORMAL);
        }

        // Atualiza a visibilidade dos containers
        for (int i = 0; i < containers.size(); i++) {
            containers.get(i).setVisibility(i == posicao ? View.VISIBLE : View.GONE);
        }

        // Dispara o listener (se existir)
        if (listener != null) {
            listener.onSelecionada(posicao);
        }
    }
}