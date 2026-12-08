package reutilskit.net.github;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import reutilskit.net.callback.Resposta;
import reutilskit.net.github.modelo.Arquivo;

public class ClienteGitHub {

    private static final String API = "https://api.github.com";
    private final String token;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Handler ui = new Handler(Looper.getMainLooper());

    // Compatibilidade com código antigo (agora é um alias para Resposta)
    public interface Callback<T> extends Resposta<T> { }

    public ClienteGitHub(String token) { this.token = token; }

    private HttpURLConnection abrir(String metodo, String caminho) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(API + caminho).openConnection();
        c.setRequestMethod(metodo);
        c.setRequestProperty("Authorization", "Bearer " + token);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
        c.setRequestProperty("User-Agent", "Gitigin-Studio");
        c.setConnectTimeout(20000);
        c.setReadTimeout(20000);
        return c;
    }

    private static String ler(HttpURLConnection c) throws IOException {
        InputStream is = c.getResponseCode() >= 400 ? c.getErrorStream() : c.getInputStream();
        if (is == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l).append('\n');
            return sb.toString();
        }
    }

    private static void escreverJson(HttpURLConnection c, JSONObject body) throws IOException {
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json");
        try (OutputStream os = c.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    private interface Acao<T> { T executar() throws Exception; }

    // Agora aceita Resposta<T> em vez de Callback<T>
    private <T> void rodar(final Acao<T> acao, final Resposta<T> cb) {
        executor.execute(() -> {
            try {
                final T r = acao.executar();
                ui.post(() -> cb.sucesso(r));
            } catch (Exception e) {
                final String msg = e.getMessage() == null ? e.toString() : e.getMessage();
                ui.post(() -> cb.erro(msg));
            }
        });
    }

    private static void checar(HttpURLConnection c, String body) throws IOException {
        int code = c.getResponseCode();
        if (code / 100 != 2) throw new IOException("HTTP " + code + ": " + body);
    }

    // ---------- Usuário ----------
    public void obterUsuario(Resposta<JSONObject> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("GET", "/user");
            String body = ler(c);
            checar(c, body);
            return new JSONObject(body);
        }, cb);
    }

    // ---------- Repositórios ----------
    public void listarRepositorios(Resposta<JSONArray> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("GET", "/user/repos?per_page=100&sort=updated");
            String body = ler(c);
            checar(c, body);
            return new JSONArray(body);
        }, cb);
    }

    public void criarRepositorio(String nome, String descricao, boolean privado, Resposta<JSONObject> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("POST", "/user/repos");
            JSONObject b = new JSONObject();
            b.put("name", nome);
            b.put("description", descricao);
            b.put("private", privado);
            b.put("auto_init", true);
            escreverJson(c, b);
            String resp = ler(c);
            checar(c, resp);
            return new JSONObject(resp);
        }, cb);
    }

    public void editarRepositorio(String dono, String nome, String novaDescricao,
                                  Boolean privado, Resposta<JSONObject> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("PATCH", "/repos/" + dono + "/" + nome);
            JSONObject b = new JSONObject();
            if (novaDescricao != null) b.put("description", novaDescricao);
            if (privado != null) b.put("private", privado);
            escreverJson(c, b);
            String resp = ler(c);
            checar(c, resp);
            return new JSONObject(resp);
        }, cb);
    }

    public void deletarRepositorio(String dono, String nome, Resposta<Boolean> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("DELETE", "/repos/" + dono + "/" + nome);
            checar(c, ler(c));
            return true;
        }, cb);
    }

    // ---------- Conteúdo ----------
    public void listarConteudo(String dono, String repo, String caminho, Resposta<JSONArray> cb) {
        rodar(() -> {
            String p = (caminho == null || caminho.isEmpty()) ? "" : "/" + caminho;
            HttpURLConnection c = abrir("GET", "/repos/" + dono + "/" + repo + "/contents" + p);
            String body = ler(c);
            int code = c.getResponseCode();
            if (code == 404) return new JSONArray();
            checar(c, body);
            if (body.trim().startsWith("{")) {
                JSONArray a = new JSONArray();
                a.put(new JSONObject(body));
                return a;
            }
            return new JSONArray(body);
        }, cb);
    }

    public void obterArquivo(String dono, String repo, String caminho, Resposta<Arquivo> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("GET", "/repos/" + dono + "/" + repo + "/contents/" + caminho);
            String body = ler(c);
            checar(c, body);
            JSONObject o = new JSONObject(body);
            Arquivo a = new Arquivo();
            a.sha = o.getString("sha");
            String b64 = o.getString("content").replaceAll("\\s", "");
            byte[] dec = android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
            a.conteudo = new String(dec, StandardCharsets.UTF_8);
            return a;
        }, cb);
    }

    public void salvarArquivo(String dono, String repo, String caminho, String conteudo,
                              String shaExistente, String mensagem, Resposta<JSONObject> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("PUT", "/repos/" + dono + "/" + repo + "/contents/" + caminho);
            JSONObject b = new JSONObject();
            b.put("message", mensagem);
            b.put("content", android.util.Base64.encodeToString(
                    conteudo.getBytes(StandardCharsets.UTF_8), android.util.Base64.NO_WRAP));
            if (shaExistente != null) b.put("sha", shaExistente);
            escreverJson(c, b);
            String resp = ler(c);
            checar(c, resp);
            return new JSONObject(resp);
        }, cb);
    }

    public void deletarArquivo(String dono, String repo, String caminho, String sha,
                               String mensagem, Resposta<Boolean> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("DELETE", "/repos/" + dono + "/" + repo + "/contents/" + caminho);
            JSONObject b = new JSONObject();
            b.put("message", mensagem);
            b.put("sha", sha);
            escreverJson(c, b);
            checar(c, ler(c));
            return true;
        }, cb);
    }

    public void obterShaArquivo(String dono, String repo, String caminho, Resposta<String> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("GET", "/repos/" + dono + "/" + repo + "/contents/" + caminho);
            String body = ler(c);
            int code = c.getResponseCode();
            if (code == 404) throw new IOException("404");
            checar(c, body);
            return new JSONObject(body).getString("sha");
        }, cb);
    }

    public void salvarArquivoBytesInteligente(String dono, String repo, String caminho, byte[] bytes, String mensagem, Resposta<JSONObject> cb) {
        rodar(() -> {
            try {
                return fazerPutBytes(dono, repo, caminho, bytes, null, mensagem);
            } catch (IOException e) {
                if (e.getMessage() != null && e.getMessage().contains("HTTP 422")) {
                    String sha = obterSha(dono, repo, caminho);
                    return fazerPutBytes(dono, repo, caminho, bytes, sha, mensagem);
                }
                throw e;
            }
        }, cb);
    }

    private JSONObject fazerPutBytes(String dono, String repo, String caminho, byte[] bytes, String sha, String mensagem) throws Exception {
        HttpURLConnection c = abrir("PUT", "/repos/" + dono + "/" + repo + "/contents/" + caminho);
        JSONObject b = new JSONObject();
        b.put("message", mensagem);
        b.put("content", android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP));
        if (sha != null) b.put("sha", sha);
        escreverJson(c, b);
        String resp = ler(c);
        checar(c, resp);
        return new JSONObject(resp);
    }

    private String obterSha(String dono, String repo, String caminho) throws Exception {
        HttpURLConnection c = abrir("GET", "/repos/" + dono + "/" + repo + "/contents/" + caminho);
        String body = ler(c);
        checar(c, body);
        return new JSONObject(body).getString("sha");
    }

public void obterArvore(String dono, String repo, String branch, Resposta<JSONArray> cb) {
        rodar(() -> {
            HttpURLConnection cRef = abrir("GET", "/repos/" + dono + "/" + repo + "/git/ref/heads/" + branch);
            String bodyRef = ler(cRef);
            checar(cRef, bodyRef);
            String shaCommit = new JSONObject(bodyRef).getJSONObject("object").getString("sha");

            HttpURLConnection cCommit = abrir("GET", "/repos/" + dono + "/" + repo + "/git/commits/" + shaCommit);
            String bodyCommit = ler(cCommit);
            checar(cCommit, bodyCommit);
            String shaTree = new JSONObject(bodyCommit).getJSONObject("tree").getString("sha");

            HttpURLConnection cTree = abrir("GET", "/repos/" + dono + "/" + repo + "/git/trees/" + shaTree + "?recursive=1");
            String bodyTree = ler(cTree);
            checar(cTree, bodyTree);
            return new JSONObject(bodyTree).getJSONArray("tree");
        }, cb);
    }

    public void copiarArquivo(String dono, String repo, String caminhoAntigo, String caminhoNovo, String mensagem, Resposta<Boolean> cb) {
        rodar(() -> {
            HttpURLConnection cGet = abrir("GET", "/repos/" + dono + "/" + repo + "/contents/" + caminhoAntigo);
            String bodyGet = ler(cGet);
            checar(cGet, bodyGet);
            JSONObject o = new JSONObject(bodyGet);
            String contentBase64 = o.getString("content").replaceAll("\\s", "");

            HttpURLConnection cPut = abrir("PUT", "/repos/" + dono + "/" + repo + "/contents/" + caminhoNovo);
            JSONObject bPut = new JSONObject();
            bPut.put("message", mensagem);
            bPut.put("content", contentBase64);
            escreverJson(cPut, bPut);
            checar(cPut, ler(cPut));
            return true;
        }, cb);
    }

    public void moverArquivo(String dono, String repo, String caminhoAntigo, String caminhoNovo, String mensagem, Resposta<Boolean> cb) {
        copiarArquivo(dono, repo, caminhoAntigo, caminhoNovo, mensagem, new Resposta<Boolean>() {
            @Override public void sucesso(Boolean ok) {
                obterShaArquivo(dono, repo, caminhoAntigo, new Resposta<String>() {
                    @Override public void sucesso(String sha) {
                        deletarArquivo(dono, repo, caminhoAntigo, sha, "Mover: " + mensagem, cb);
                    }
                    @Override public void erro(String m) { cb.erro(m); }
                });
            }
            @Override public void erro(String m) { cb.erro(m); }
        });
    }

    public void baixarArquivoBytes(String dono, String repo, String caminho, Resposta<byte[]> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("GET", "/repos/" + dono + "/" + repo + "/contents/" + caminho);
            String body = ler(c);
            checar(c, body);
            String b64 = new JSONObject(body).getString("content").replaceAll("\\s", "");
            return android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
        }, cb);
    }

    public void deletarPastaEmLote(String dono, String repo, String branch,
                                   String prefixoPasta,
                                   String mensagem, Resposta<JSONObject> cb) {
        rodar(() -> {
            HttpURLConnection cRef = abrir("GET", "/repos/" + dono + "/" + repo + "/git/ref/heads/" + branch);
            String respRef = ler(cRef);
            checar(cRef, respRef);
            String parentSha = new JSONObject(respRef).getJSONObject("object").getString("sha");

            HttpURLConnection cCommit = abrir("GET", "/repos/" + dono + "/" + repo + "/git/commits/" + parentSha);
            String respCommit = ler(cCommit);
            checar(cCommit, respCommit);
            String treeSha = new JSONObject(respCommit).getJSONObject("tree").getString("sha");

            HttpURLConnection cTree = abrir("GET", "/repos/" + dono + "/" + repo + "/git/trees/" + treeSha + "?recursive=1");
            String respTree = ler(cTree);
            checar(cTree, respTree);
            JSONArray tree = new JSONObject(respTree).getJSONArray("tree");

            JSONArray novosItems = new JSONArray();
            String prefixo = prefixoPasta.endsWith("/") ? prefixoPasta : prefixoPasta + "/";

            for (int i = 0; i < tree.length(); i++) {
                JSONObject item = tree.getJSONObject(i);
                String path = item.getString("path");

                if (path.startsWith(prefixo) || path.equals(prefixoPasta)) {
                    JSONObject remover = new JSONObject();
                    remover.put("path", path);
                    remover.put("mode", item.getString("mode"));
                    remover.put("type", item.getString("type"));
                    remover.put("sha", JSONObject.NULL);
                    novosItems.put(remover);
                }
            }

            HttpURLConnection cNewTree = abrir("POST", "/repos/" + dono + "/" + repo + "/git/trees");
            JSONObject bTree = new JSONObject();
            bTree.put("base_tree", treeSha);
            bTree.put("tree", novosItems);
            escreverJson(cNewTree, bTree);
            String respNewTree = ler(cNewTree);
            checar(cNewTree, respNewTree);
            String novaTreeSha = new JSONObject(respNewTree).getString("sha");

            HttpURLConnection cNewCommit = abrir("POST", "/repos/" + dono + "/" + repo + "/git/commits");
            JSONObject bCommit = new JSONObject();
            bCommit.put("message", mensagem);
            bCommit.put("tree", novaTreeSha);
            bCommit.put("parents", new JSONArray().put(parentSha));
            escreverJson(cNewCommit, bCommit);
            String respNewCommit = ler(cNewCommit);
            checar(cNewCommit, respNewCommit);
            String novoCommitSha = new JSONObject(respNewCommit).getString("sha");

            HttpURLConnection cRefUpdate = abrir("PATCH", "/repos/" + dono + "/" + repo + "/git/refs/heads/" + branch);
            JSONObject bRef = new JSONObject();
            bRef.put("sha", novoCommitSha);
            escreverJson(cRefUpdate, bRef);
            checar(cRefUpdate, ler(cRefUpdate));

            return new JSONObject(respNewCommit);
        }, cb);
    }

    public void enviarArquivosEmLote(String dono, String repo, String branch,
                                     java.util.List<String> caminhos,
                                     java.util.List<byte[]> conteudos,
                                     String mensagem, Resposta<JSONObject> cb) {
        rodar(() -> {
            org.json.JSONArray treeItems = new org.json.JSONArray();
            for (int i = 0; i < caminhos.size(); i++) {
                HttpURLConnection cBlob = abrir("POST", "/repos/" + dono + "/" + repo + "/git/blobs");
                JSONObject bBlob = new JSONObject();
                bBlob.put("content", android.util.Base64.encodeToString(conteudos.get(i), android.util.Base64.NO_WRAP));
                bBlob.put("encoding", "base64");
                escreverJson(cBlob, bBlob);
                String respBlob = ler(cBlob);
                checar(cBlob, respBlob);
                String blobSha = new JSONObject(respBlob).getString("sha");

                JSONObject item = new JSONObject();
                item.put("path", caminhos.get(i));
                item.put("mode", "100644");
                item.put("type", "blob");
                item.put("sha", blobSha);
                treeItems.put(item);
            }

            HttpURLConnection cRef = abrir("GET", "/repos/" + dono + "/" + repo + "/git/ref/heads/" + branch);
            String respRef = ler(cRef);
            checar(cRef, respRef);
            String parentSha = new JSONObject(respRef).getJSONObject("object").getString("sha");

            HttpURLConnection cCommitAtual = abrir("GET", "/repos/" + dono + "/" + repo + "/git/commits/" + parentSha);
            String respCommitAtual = ler(cCommitAtual);
            checar(cCommitAtual, respCommitAtual);
            String baseTreeSha = new JSONObject(respCommitAtual).getJSONObject("tree").getString("sha");

            HttpURLConnection cTree = abrir("POST", "/repos/" + dono + "/" + repo + "/git/trees");
            JSONObject bTree = new JSONObject();
            bTree.put("base_tree", baseTreeSha);
            bTree.put("tree", treeItems);
            escreverJson(cTree, bTree);
            String respTree = ler(cTree);
            checar(cTree, respTree);
            String treeSha = new JSONObject(respTree).getString("sha");

            HttpURLConnection cCommit = abrir("POST", "/repos/" + dono + "/" + repo + "/git/commits");
            JSONObject bCommit = new JSONObject();
            bCommit.put("message", mensagem);
            bCommit.put("tree", treeSha);
            bCommit.put("parents", new org.json.JSONArray().put(parentSha));
            escreverJson(cCommit, bCommit);
            String respCommit = ler(cCommit);
            checar(cCommit, respCommit);
            String commitSha = new JSONObject(respCommit).getString("sha");

            HttpURLConnection cRefUpdate = abrir("PATCH", "/repos/" + dono + "/" + repo + "/git/refs/heads/" + branch);
            JSONObject bRef = new JSONObject();
            bRef.put("sha", commitSha);
            escreverJson(cRefUpdate, bRef);
            checar(cRefUpdate, ler(cRefUpdate));

            return new JSONObject(respCommit);
        }, cb);
    }

    public void obterRepositorio(String dono, String repo, Resposta<JSONObject> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("GET", "/repos/" + dono + "/" + repo);
            String body = ler(c);
            checar(c, body);
            return new JSONObject(body);
        }, cb);
    }

    public void obterReadme(String dono, String repo, Resposta<String> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("GET", "/repos/" + dono + "/" + repo + "/readme");
            String body = ler(c);
            checar(c, body);
            JSONObject o = new JSONObject(body);
            String b64 = o.getString("content").replaceAll("\\s", "");
            byte[] dec = android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
            return new String(dec, StandardCharsets.UTF_8);
        }, cb);
    }

    public void obterBranchPadrao(String dono, String repo, Resposta<String> cb) {
        rodar(() -> {
            HttpURLConnection c = abrir("GET", "/repos/" + dono + "/" + repo);
            String body = ler(c);
            checar(c, body);
            return new JSONObject(body).getString("default_branch");
        }, cb);
    }
}