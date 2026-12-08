package reutilskit.util.validador;

import android.text.TextUtils;

public class Validador {

    public static class Campo {
        private final String valor;
        private final String nomeCampo;
        private String mensagemErro = null;

        public Campo(String valor, String nomeCampo) {
            this.valor = valor != null ? valor : "";
            this.nomeCampo = nomeCampo;
        }

        public Campo naoVazio() {
            if (mensagemErro == null && TextUtils.isEmpty(valor.trim())) {
                mensagemErro = "O campo " + nomeCampo + " não pode ser vazio.";
            }
            return this;
        }

        public Campo maxLength(int max) {
            if (mensagemErro == null && valor.length() > max) {
                mensagemErro = "O campo " + nomeCampo + " deve ter no máximo " + max + " caracteres.";
            }
            return this;
        }

        public Campo regex(String regex, String mensagemCustom) {
            if (mensagemErro == null && !valor.matches(regex)) {
                mensagemErro = mensagemCustom;
            }
            return this;
        }

        public String getErro() {
            return mensagemErro;
        }
    }

    private final Campo[] campos;
    private String primeiroErro = null;

    private Validador(Campo... campos) {
        this.campos = campos;
    }

    public static Validador de(Campo... campos) {
        return new Validador(campos);
    }

    /** Retorna a primeira mensagem de erro encontrada, ou null se tudo estiver válido */
    public String validar() {
        for (Campo c : campos) {
            if (c.getErro() != null) {
                return c.getErro();
            }
        }
        return null;
    }
}