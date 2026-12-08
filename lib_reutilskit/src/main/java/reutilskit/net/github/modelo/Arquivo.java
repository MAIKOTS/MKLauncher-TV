package reutilskit.net.github.modelo;

public class Arquivo {
    public String sha;
    public String conteudo;

    public Arquivo() { }

    public Arquivo(String sha, String conteudo) {
        this.sha = sha;
        this.conteudo = conteudo;
    }
}