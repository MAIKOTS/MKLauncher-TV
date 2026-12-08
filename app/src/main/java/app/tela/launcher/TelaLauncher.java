package app.tela.launcher;

import android.content.Context;
import android.content.pm.ResolveInfo;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import app.R;

public class TelaLauncher extends LinearLayout implements AdaptadorApps.NavegacaoListener, MenuOpcoes.Callback {

    private final Context contexto;
    private ScrollView scrollPrincipal;
    private LinearLayout containerSecoes;
    private TextView textoCarregando;
    private TextView botaoMenuHamburger;
    
    // Gerenciadores
    private GerenciadorRelogio gerenciadorRelogio;
    private GerenciadorRede gerenciadorRede;
    
    private final List<RecyclerView> listaFileiras = new ArrayList<>();
    private final List<View> listaSecoes = new ArrayList<>();
    private final List<View> listaContainersIcones = new ArrayList<>();
    private final List<Integer> posicoesSalvas = new ArrayList<>();
    
    private CacheIcones cacheIcones;

    public TelaLauncher(Context contexto) {
        super(contexto);
        this.contexto = contexto;

        LayoutInflater.from(contexto).inflate(R.layout.tela_launcher, this, true);

        scrollPrincipal = findViewById(R.id.scroll_principal);
        containerSecoes = findViewById(R.id.container_secoes);
        textoCarregando = findViewById(R.id.txt_carregando);
        botaoMenuHamburger = findViewById(R.id.btn_menu_hamburger);
        
        TextView txtRelogio = findViewById(R.id.txt_relogio);
        ImageView imgWifi = findViewById(R.id.img_wifi);

        botaoMenuHamburger.setOnClickListener(v -> MenuOpcoes.mostrar(contexto, this));

        // Configura os gerenciadores
        gerenciadorRelogio = new GerenciadorRelogio(contexto, txtRelogio);
        gerenciadorRede = new GerenciadorRede(contexto, imgWifi, conectado -> {
            // Se a rede voltar, ressincroniza a hora
            if (conectado && gerenciadorRelogio != null) {
                gerenciadorRelogio.sincronizarComInternet();
            }
        });

        cacheIcones = new CacheIcones(contexto);
        iniciarCarregamento();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        gerenciadorRelogio.iniciar();
        gerenciadorRede.iniciar();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        gerenciadorRelogio.parar();
        gerenciadorRede.parar();
    }

    @Override
    public void aoRecarregar() {
        containerSecoes.removeAllViews();
        containerSecoes.setPadding(0, 0, 0, 0);
        listaFileiras.clear();
        listaSecoes.clear();
        listaContainersIcones.clear();
        posicoesSalvas.clear();
        
        textoCarregando.setVisibility(View.VISIBLE);
        textoCarregando.setText(R.string.otimizando_sistema);
        
        iniciarCarregamento();
    }

    private void iniciarCarregamento() {
        GerenciadorApps.carregar(contexto, cacheIcones, new GerenciadorApps.Callback() {
            @Override
            public void onCarregado(List<List<ResolveInfo>> resultado) {
                textoCarregando.setVisibility(View.GONE);
                List<ResolveInfo> appsTV = resultado.get(0);
                List<ResolveInfo> appsMobile = resultado.get(1);
                List<ResolveInfo> appsSistema = resultado.get(2);

                boolean focou = false;
                if (!appsTV.isEmpty()) { adicionarSecao(R.drawable.ic_categoria_tv, appsTV, !focou, true); focou = true; }
                if (!appsMobile.isEmpty()) { adicionarSecao(R.drawable.ic_categoria_celular, appsMobile, !focou, false); focou = true; }
                if (!appsSistema.isEmpty()) { adicionarSecao(R.drawable.ic_categoria_sistema, appsSistema, !focou, false); focou = true; }

                if (!focou) {
                    textoCarregando.setVisibility(View.VISIBLE);
                    textoCarregando.setText(R.string.nenhum_app);
                } else {
                    containerSecoes.post(() -> ajustarPaddingCentralizacao());
                }
            }

            @Override
            public void onErro(String mensagem) {
                textoCarregando.setText(contexto.getString(R.string.erro_carregar, mensagem));
            }
        });
    }

    private void ajustarPaddingCentralizacao() {
        if (listaSecoes.isEmpty() || scrollPrincipal.getHeight() == 0) return;
        
        View primeiraSecao = listaSecoes.get(0);
        primeiraSecao.post(() -> {
            int alturaTela = scrollPrincipal.getHeight();
            int alturaSecao = primeiraSecao.getHeight();
            
            int padding = (alturaTela / 2) - (alturaSecao / 2);
            if (padding < 0) padding = 0;
            
            containerSecoes.setPadding(0, padding, 0, padding);
        });
    }

    private void adicionarSecao(int iconeResId, List<ResolveInfo> apps, boolean focarPrimeiro, boolean isTV) {
        View secaoView = LayoutInflater.from(contexto).inflate(R.layout.item_secao, containerSecoes, false);
        
        View containerIcone = secaoView.findViewById(R.id.container_icone_categoria);
        ImageView imgIcone = secaoView.findViewById(R.id.img_icone_categoria);
        imgIcone.setImageResource(iconeResId);
        
        RecyclerView recycler = secaoView.findViewById(R.id.recycler_apps);
        recycler.setLayoutManager(new LinearLayoutManager(contexto, LinearLayoutManager.HORIZONTAL, false));
        recycler.setHasFixedSize(true);
        
        int indiceFileira = listaFileiras.size();
        
        listaFileiras.add(recycler);
        listaSecoes.add(secaoView);
        listaContainersIcones.add(containerIcone);
        posicoesSalvas.add(0); 

        recycler.setAdapter(new AdaptadorApps(contexto, apps, cacheIcones, indiceFileira, focarPrimeiro, this, imgIcone, isTV));
        containerSecoes.addView(secaoView);
    }

    @Override
    public boolean onNavegacaoVertical(int direcao, int posicaoAtual, int indiceFileira) {
        int proximoIndice = indiceFileira + direcao;
        
        if (proximoIndice < 0) {
            botaoMenuHamburger.requestFocus();
            return true;
        }

        if (proximoIndice >= listaFileiras.size()) return true;

        RecyclerView proximoRecycler = listaFileiras.get(proximoIndice);
        int totalItensProximo = proximoRecycler.getAdapter() != null ? proximoRecycler.getAdapter().getItemCount() : 0;
        
        if (totalItensProximo == 0) return onNavegacaoVertical(direcao, posicaoAtual, proximoIndice);

        int posicaoDestino = posicoesSalvas.get(proximoIndice);
        if (posicaoDestino >= totalItensProximo) {
            posicaoDestino = totalItensProximo - 1;
        }

        final int destinoFinal = posicaoDestino;

        proximoRecycler.post(() -> {
            RecyclerView.ViewHolder vh = proximoRecycler.findViewHolderForAdapterPosition(destinoFinal);
            if (vh != null) {
                vh.itemView.requestFocus();
            } else {
                proximoRecycler.scrollToPosition(destinoFinal);
                proximoRecycler.post(() -> {
                    RecyclerView.ViewHolder vhNovo = proximoRecycler.findViewHolderForAdapterPosition(destinoFinal);
                    if (vhNovo != null) vhNovo.itemView.requestFocus();
                });
            }
        });
        return true;
    }

    @Override
    public void onItemFocado(int posicao, int indiceFileira, View itemView) {
        posicoesSalvas.set(indiceFileira, posicao);
        centralizarSecao(listaSecoes.get(indiceFileira));
        
        for (int i = 0; i < listaContainersIcones.size(); i++) {
            View container = listaContainersIcones.get(i);
            ImageView img = container.findViewById(R.id.img_icone_categoria);
            if (i == indiceFileira) {
                img.setColorFilter(contexto.getResources().getColor(R.color.destaque), PorterDuff.Mode.SRC_IN);
            } else {
                img.setColorFilter(android.graphics.Color.WHITE, PorterDuff.Mode.SRC_IN);
            }
        }
    }

    private void centralizarSecao(View secaoView) {
        scrollPrincipal.post(() -> {
            int alturaTela = scrollPrincipal.getHeight();
            int alturaSecao = secaoView.getHeight();
            int topoDaSecao = secaoView.getTop();

            int scrollY = topoDaSecao - (alturaTela / 2) + (alturaSecao / 2);
            scrollPrincipal.smoothScrollTo(0, scrollY);
        });
    }
}