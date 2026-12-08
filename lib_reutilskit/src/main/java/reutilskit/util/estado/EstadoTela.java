package reutilskit.util.estado;

import android.view.View;

/**
 * Gerencia a troca de visibilidade entre "Carregando", "Conteúdo", "Erro" e "Vazio".
 * Elimina a necessidade de ficar chamando setVisibility em vários lugares.
 */
public class EstadoTela {

    private final View conteudo;
    private final View carregando;
    private final View erro;
    private final View vazio;

    private EstadoTela(View conteudo, View carregando, View erro, View vazio) {
        this.conteudo = conteudo;
        this.carregando = carregando;
        this.erro = erro;
        this.vazio = vazio;
    }

    public static EstadoTela novo(View conteudo, View carregando, View erro) {
        return new EstadoTela(conteudo, carregando, erro, null);
    }

    public static EstadoTela novo(View conteudo, View carregando, View erro, View vazio) {
        return new EstadoTela(conteudo, carregando, erro, vazio);
    }

    public void mostrarCarregando() {
        alternar(conteudo, false);
        alternar(carregando, true);
        alternar(erro, false);
        alternar(vazio, false);
    }

    public void mostrarConteudo() {
        alternar(conteudo, true);
        alternar(carregando, false);
        alternar(erro, false);
        alternar(vazio, false);
    }

    public void mostrarErro() {
        alternar(conteudo, false);
        alternar(carregando, false);
        alternar(erro, true);
        alternar(vazio, false);
    }

    public void mostrarVazio() {
        alternar(conteudo, false);
        alternar(carregando, false);
        alternar(erro, false);
        alternar(vazio, true);
    }

    /**
     * Mostra o conteúdo se a lista não estiver vazia, ou o estado "Vazio".
     */
    public void mostrarConteudoOuVazio(boolean temItens) {
        if (temItens) mostrarConteudo();
        else if (vazio != null) mostrarVazio();
        else mostrarConteudo();
    }

    private void alternar(View view, boolean visivel) {
        if (view != null) {
            view.setVisibility(visivel ? View.VISIBLE : View.GONE);
        }
    }
}