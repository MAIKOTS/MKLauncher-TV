package reutilskit.util.visual;

import android.graphics.Color;

/**
 * Paleta de Cores Global do Reutilskit.
 * Baseada no tema "Dark+" do Visual Studio Code, ideal para editores de código
 * e interfaces no modo escuro (Dark Mode).
 */
public class Cores {

    // =========================================================
    // FUNDOS (BACKGROUNDS)
    // =========================================================
    
    /** Cor de fundo principal de todas as telas do app. (Cinza muito escuro) */
    public static final int FUNDO_RAIZ = Color.parseColor("#1E1E1E");
    
    /** Cor de fundo para cartões, menus flutuantes ou painéis elevados. */
    public static final int FUNDO_ELEVADO = Color.parseColor("#252526");
    
    /** Cor de fundo para campos de texto (EditText) e áreas de input. */
    public static final int FUNDO_CAMPO = Color.parseColor("#2D2D2D");
    
    /** Cor sutil usada para destacar a linha atual no editor ou o item selecionado na lista. */
    public static final int DESTAQUE_LINHA = Color.parseColor("#2A2D2E");

    // =========================================================
    // TEXTOS
    // =========================================================
    
    /** Cor padrão para textos gerais e código-fonte no editor. (Cinza claro) */
    public static final int TEXTO = Color.parseColor("#D4D4D4");
    
    /** Branco puro, usado para títulos de destaque máximo, como cabeçalhos de telas. */
    public static final int TEXTO_PRIMARIO = Color.WHITE;
    
    /** Cinza médio, usado para subtítulos, descrições de repositórios e textos secundários. */
    public static final int TEXTO_SECUNDARIO = Color.parseColor("#AAAAAA");
    
    /** Cinza escuro, usado para placeholders (hint) de campos de texto vazios. */
    public static final int TEXTO_HINT = Color.parseColor("#858585");
    
    /** Texto de itens desativados, placeholders de botões inativos ou textos de copyright. */
    public static final int TEXTO_INATIVO = Color.parseColor("#5A5A5A");

    // =========================================================
    // BORDAS E DIVISORES
    // =========================================================
    
    /** Linha divisória fina entre itens de uma lista (ListView). */
    public static final int DIVISOR = Color.parseColor("#3E3E42");
    
    /** Borda sutil usada em campos de texto e botões para destacá-los do fundo. */
    public static final int BORDA = Color.parseColor("#444444");

    // =========================================================
    // BOTÕES E AÇÕES
    // =========================================================
    
    /** Fundo padrão para botões neutros (ex: Cancelar, Voltar). (Cinza escuro) */
    public static final int BOTAO_NEUTRO = Color.parseColor("#3A3D41");
    
    /** Texto para botões neutros. */
    public static final int BOTAO_NEUTRO_TEXTO = Color.WHITE;
    
    /** Fundo para botões de ação principal (ex: Salvar, Commitar, Entrar). (Azul) */
    public static final int BOTAO_PRIMARIO = Color.parseColor("#0E639C");
    
    /** Texto para botões de ação principal. */
    public static final int BOTAO_PRIMARIO_TEXTO = Color.WHITE;

    // =========================================================
    // STATUS E FEEDBACK (Erros, Avisos, Sucesso)
    // =========================================================
    
    /** Vermelho vibrante para ícones de erro, textos de falha e botões de exclusão. */
    public static final int VERMELHO_ERRO = Color.parseColor("#F44747");
    
    /** Amarelo/Laranja para avisos (ex: repositório privado, arquivo não salvo). */
    public static final int AMARELO_AVISO = Color.parseColor("#FFC107");
    
    /** Verde principal para mensagens de sucesso, checkmarks e indicadores de conexão. */
    public static final int VERDE_SUCESSO = Color.parseColor("#4EC9B0");
    
    /** Azul claro para ícones de informação e links. */
    public static final int AZUL_INFO = Color.parseColor("#4FC1FF");

    // =========================================================
    // DESTAQUE DE SINTAXE (Baseado no VS Code Dark+)
    // =========================================================
    
    /** Azul: Usado para palavras-chave (if, else, class, return, public, etc). */
    public static final int SINTAXE_KEYWORD = Color.parseColor("#569CD6");
    
    /** Laranja claro: Usado para strings e textos entre aspas ("texto" ou 'texto'). */
    public static final int SINTAXE_STRING = Color.parseColor("#CE9178");
    
    /** Verde claro: Usado para representar números inteiros e decimais (10, 3.14, 0xFF). */
    public static final int SINTAXE_NUMERO = Color.parseColor("#B5CEA8");
    
    /** Verde musgo: Usado para comentários de linha (//) e bloco (/* * /). */
    public static final int SINTAXE_COMENTARIO = Color.parseColor("#6A9955");
    
    /** Amarelo: Usado para nomes de funções, métodos e decoradores (@Override). */
    public static final int SINTAXE_FUNCAO = Color.parseColor("#DCDCAA");
    
    /** Ciano/Verde água: Usado para tipos, classes, interfaces e variáveis de sistema. */
    public static final int SINTAXE_CLASSE = Color.parseColor("#4EC9B0");
    
    /** Azul bebê: Usado para variáveis locais, propriedades de objetos e parâmetros. */
    public static final int SINTAXE_VARIAVEL = Color.parseColor("#9CDCFE");
    
    /** Rosa/Roxo: Usado para diretivas de pré-processador (#include, #define) e tags HTML. */
    public static final int SINTAXE_DIRETIVA = Color.parseColor("#C586C0");
    
    /** Azul brilhante: Usado para constantes em maiúsculo e macros (NULL, MAX_SIZE, etc). */
    public static final int SINTAXE_MACRO = Color.parseColor("#4FC1FF");
}