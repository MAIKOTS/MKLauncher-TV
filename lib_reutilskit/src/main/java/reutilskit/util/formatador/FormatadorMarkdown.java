package reutilskit.util.formatador;

import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.LeadingMarginSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FormatadorMarkdown {

    private static final int COR_TITULO = 0xFF569CD6;
    private static final int COR_CODIGO = 0xFFCE9178;
    private static final int COR_CODIGO_BG = 0xFF2D2D2D;
    private static final int COR_LINK = 0xFF4FC1FF;
    private static final int COR_LISTA = 0xFF00E676;

    public static CharSequence formatar(String markdown) {
        if (markdown == null || markdown.isEmpty()) return "";

        SpannableStringBuilder sb = new SpannableStringBuilder(markdown);

        // A ordem dos métodos importa!
        aplicarBlocosDeCodigo(sb);
        aplicarLinks(sb);
        aplicarTitulos(sb);
        aplicarCodigoInline(sb);
        aplicarNegrito(sb);
        aplicarItalico(sb);
        aplicarListas(sb);

        return sb;
    }

    private static class MatchData {
        int start;
        int end;
        String text;
        int extra; 

        MatchData(int s, int e, String t, int ex) {
            this.start = s;
            this.end = e;
            this.text = t;
            this.extra = ex;
        }
    }

    // 1. Blocos de Código (```)
    private static void aplicarBlocosDeCodigo(SpannableStringBuilder sb) {
        Pattern pattern = Pattern.compile("(?s)```[a-zA-Z0-9]*\n(.*?)```");
        Matcher matcher = pattern.matcher(sb.toString());
        List<MatchData> matches = new ArrayList<>();
        
        while (matcher.find()) {
            String codigo = matcher.group(1);
            matches.add(new MatchData(matcher.start(), matcher.end(), codigo, 0));
        }

        for (int i = matches.size() - 1; i >= 0; i--) {
            MatchData m = matches.get(i);
            String codigoFormatado = "\n" + m.text + "\n";
            sb.replace(m.start, m.end, codigoFormatado);
            
            int start = m.start;
            int end = start + codigoFormatado.length();
            
            // Aplica estilo de bloco de código inteiro
            sb.setSpan(new TypefaceSpan("monospace"), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.setSpan(new BackgroundColorSpan(COR_CODIGO_BG), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.setSpan(new ForegroundColorSpan(COR_CODIGO), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    // 2. Negrito
    private static void aplicarNegrito(SpannableStringBuilder sb) {
        aplicarRegex(sb, "\\*\\*(.*?)\\*\\*", 1, (builder, start, end) -> {
            builder.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        });
    }

    // 3. Itálico
    private static void aplicarItalico(SpannableStringBuilder sb) {
        aplicarRegex(sb, "(?<!\\*)\\*([^\\*]+)\\*(?!\\*)", 1, (builder, start, end) -> {
            builder.setSpan(new StyleSpan(Typeface.ITALIC), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        });
    }

    // 4. Código Inline (`)
    private static void aplicarCodigoInline(SpannableStringBuilder sb) {
        aplicarRegex(sb, "`([^`\n]+)`", 1, (builder, start, end) -> {
            builder.setSpan(new TypefaceSpan("monospace"), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new ForegroundColorSpan(COR_CODIGO), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new BackgroundColorSpan(COR_CODIGO_BG), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        });
    }

    // 5. Links
    private static void aplicarLinks(SpannableStringBuilder sb) {
        aplicarRegex(sb, "\\[([^\\]]+)\\]\\(([^\\)]+)\\)", 1, (builder, start, end) -> {
            builder.setSpan(new ForegroundColorSpan(COR_LINK), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        });
    }

    // 6. Títulos (#)
    private static void aplicarTitulos(SpannableStringBuilder sb) {
        Pattern pattern = Pattern.compile("^(#{1,6})\\s+(.*)$", Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(sb.toString());
        List<MatchData> matches = new ArrayList<>();
        
        while (matcher.find()) {
            int nivel = matcher.group(1).length();
            String texto = matcher.group(2);
            matches.add(new MatchData(matcher.start(), matcher.end(), texto, nivel));
        }

        for (int i = matches.size() - 1; i >= 0; i--) {
            MatchData m = matches.get(i);
            sb.replace(m.start, m.end, m.text);
            
            sb.setSpan(new StyleSpan(Typeface.BOLD), m.start, m.start + m.text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.setSpan(new ForegroundColorSpan(COR_TITULO), m.start, m.start + m.text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            
            float escala = 1.6f;
            if (m.extra == 2) escala = 1.4f;
            else if (m.extra == 3) escala = 1.2f;
            else if (m.extra >= 4) escala = 1.1f;
            
            sb.setSpan(new RelativeSizeSpan(escala), m.start, m.start + m.text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    // 7. Listas com Recuo (Hanging Indent)
    private static void aplicarListas(SpannableStringBuilder sb) {
        Pattern pattern = Pattern.compile("^(\\s*)[-*]\\s+", Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(sb.toString());
        List<MatchData> matches = new ArrayList<>();
        
        while (matcher.find()) {
            String indentacao = matcher.group(1);
            matches.add(new MatchData(matcher.start(), matcher.end(), indentacao + "• ", 0));
        }

        for (int i = matches.size() - 1; i >= 0; i--) {
            MatchData m = matches.get(i);
            sb.replace(m.start, m.end, m.text);
            int indexBullet = m.start + m.text.length() - 2; 
            
            // Encontra o fim da linha para aplicar o recuo apenas nela
            int endOfLine = sb.toString().indexOf("\n", indexBullet);
            if (endOfLine == -1) endOfLine = sb.length();
            
            // 48px de recuo para o texto quebrar alinhado
            sb.setSpan(new LeadingMarginSpan.Standard(0, 48), m.start, endOfLine, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            
            sb.setSpan(new ForegroundColorSpan(COR_LISTA), indexBullet, indexBullet + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.setSpan(new StyleSpan(Typeface.BOLD), indexBullet, indexBullet + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private interface Aplicador {
        void aplicar(SpannableStringBuilder builder, int start, int end);
    }

    private static void aplicarRegex(SpannableStringBuilder sb, String regex, int grupoTexto, Aplicador aplicador) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(sb.toString());

        List<MatchData> matches = new ArrayList<>();
        while (matcher.find()) {
            matches.add(new MatchData(matcher.start(), matcher.end(), matcher.group(grupoTexto), 0));
        }

        for (int i = matches.size() - 1; i >= 0; i--) {
            MatchData m = matches.get(i);
            sb.replace(m.start, m.end, m.text);
            aplicador.aplicar(sb, m.start, m.start + m.text.length());
        }
    }
}