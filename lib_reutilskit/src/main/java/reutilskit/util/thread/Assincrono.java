package reutilskit.util.thread;

import android.os.Handler;
import android.os.Looper;

public class Assincrono {

    public interface Tarefa<T> {
        T executar() throws Exception;
    }

    public interface Resultado<T> {
        void sucesso(T resultado);
        void erro(String mensagem);
    }

    private static final Handler uiHandler = new Handler(Looper.getMainLooper());

    /** Executa uma tarefa pesada em segundo plano e retorna o resultado na UI Thread */
    public static <T> void executar(Tarefa<T> tarefa, Resultado<T> resultado) {
        new Thread(() -> {
            try {
                T res = tarefa.executar();
                uiHandler.post(() -> resultado.sucesso(res));
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : e.toString();
                uiHandler.post(() -> resultado.erro(msg));
            }
        }).start();
    }

    /** Executa algo apenas na UI Thread com um pequeno atraso */
    public static void rodarNaUI(Runnable acao) {
        uiHandler.post(acao);
    }
}