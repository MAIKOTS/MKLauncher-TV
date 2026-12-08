package reutilskit.net.callback;

/**
 * Interface genérica para representar uma resposta de rede.
 * Implementa o padrão Observer com Sucesso/Erro.
 */
public interface Resposta<T> {
    void sucesso(T resultado);
    void erro(String mensagem);
}