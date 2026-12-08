package reutilskit.net.callback;

import java.util.function.Consumer;

/**
 * Classe utilitária que cria uma Resposta de forma simplificada usando Lambdas.
 * Evita a verbosidade do "new Interface() { @Override ... }"
 */
public class CallbackFacil {

    /**
     * Cria um callback passando duas lambdas (uma para sucesso e uma para erro).
     * 
     * @param aoSucesso Ação a ser executada em caso de sucesso (recebe o resultado).
     * @param aoErro Ação a ser executada em caso de erro (recebe a mensagem).
     * @return Uma instância de Resposta pronta.
     */
    public static <T> Resposta<T> de(Consumer<T> aoSucesso, Consumer<String> aoErro) {
        return new Resposta<T>() {
            @Override
            public void sucesso(T resultado) {
                if (aoSucesso != null) aoSucesso.accept(resultado);
            }

            @Override
            public void erro(String mensagem) {
                if (aoErro != null) aoErro.accept(mensagem);
            }
        };
    }

    /**
     * Atalho para quando só se importa com o sucesso.
     */
    public static <T> Resposta<T> sucesso(Consumer<T> aoSucesso) {
        return de(aoSucesso, null);
    }
}