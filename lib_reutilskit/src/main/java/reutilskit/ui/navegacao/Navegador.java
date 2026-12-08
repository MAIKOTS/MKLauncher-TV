package reutilskit.ui.navegacao;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.util.Stack;

/**
 * Gerenciador de navegação entre telas (Views) usando Pilha (Stack).
 * Permite transições rápidas sem a necessidade de criar várias Activities.
 */
public final class Navegador {

    private static WeakReference<Activity> activityRef;
    private static ViewGroup container;
    
    // A "pilha" de telas. O topo (peek) é a tela atual.
    private static final Stack<View> historico = new Stack<>();
    
    private static Runnable acaoAoVoltarSemHistorico;

    private Navegador() { }

    /**
     * Inicializa o navegador. Deve ser chamado apenas uma vez, no onCreate da sua Activity Principal.
     *
     * @param activity     A Activity principal.
     * @param container    O ViewGroup (ex: FrameLayout) onde as telas serão desenhadas.
     * @param telaInicial  A primeira tela a ser exibida (ex: TelaLogin ou TelaPrincipal).
     */
    public static void iniciar(Activity activity, ViewGroup container, View telaInicial) {
        Navegador.activityRef = new WeakReference<>(activity);
        Navegador.container = container;
        
        historico.clear();
        historico.push(telaInicial);
        
        container.removeAllViews();
        container.addView(telaInicial);
    }

    /**
     * Define o que deve acontecer se o usuário apertar "Voltar" e não houver mais telas.
     * Geralmente, usar isso para fechar o app (finish()).
     */
    public static void aoVoltarSemHistorico(Runnable acao) {
        acaoAoVoltarSemHistorico = acao;
    }

    /**
     * Navega para uma nova tela e a coloca no topo da pilha.
     * O botão "Voltar" do Android voltará para a tela atual.
     *
     * @param novaTela A nova View a ser exibida.
     */
    public static void irPara(View novaTela) {
        if (container == null) return;
        
        historico.push(novaTela);
        container.removeAllViews();
        container.addView(novaTela);
    }

    /**
     * Substitui a tela atual por uma nova, limpando TODO o histórico de navegação.
     * Ideal para ser usado após o Login, para que o usuário não volte para a tela de senha.
     *
     * @param novaTela A nova View a ser exibida.
     */
    public static void substituir(View novaTela) {
        if (container == null) return;
        
        historico.clear();
        historico.push(novaTela);
        
        container.removeAllViews();
        container.addView(novaTela);
    }

    /**
     * Volta para a tela anterior no histórico.
     * Se não houver tela anterior, executa o callback definido em aoVoltarSemHistorico().
     *
     * @return true se conseguiu voltar, false se não havia mais telas.
     */
    public static boolean voltar() {
        if (container == null) return false;

        if (historico.size() > 1) {
            historico.pop(); // Remove a tela atual
            View telaAnterior = historico.peek(); // Pega a que estava embaixo
            
            container.removeAllViews();
            container.addView(telaAnterior);
            return true;
        } else {
            // Se estiver na tela inicial, executa a ação (ex: fechar o app)
            if (acaoAoVoltarSemHistorico != null) {
                acaoAoVoltarSemHistorico.run();
            }
            return false;
        }
    }

    /**
     * Retorna a View da tela que está visível no momento.
     * Útil para repassar o onActivityResult para a tela correta.
     */
    public static View getTelaAtual() {
        return historico.isEmpty() ? null : historico.peek();
    }

    /**
     * Retorna a Activity principal (se ainda estiver ativa).
     */
    public static Activity getActivity() {
        return activityRef != null ? activityRef.get() : null;
    }
}