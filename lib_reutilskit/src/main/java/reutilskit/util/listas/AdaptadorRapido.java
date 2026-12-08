package reutilskit.util.listas;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import java.util.List;

/**
 * Um adaptador genérico que elimina o código repetitivo de criar um BaseAdapter.
 * Basta informar o layout e a função que preenche os dados.
 * 
 * Usa RetentorDeViews internamente para cachear as Views e evitar findViewById() repetidos.
 *
 * @param <T> O tipo de dado da lista (ex: JSONObject, ArvoreGit, String)
 */
public class AdaptadorRapido<T> extends BaseAdapter {

    /**
     * Interface funcional que você implementa para preencher a View da linha.
     * O primeiro parâmetro é o RetentorDeViews, que já tem as Views em cache.
     */
    public interface Preenchedor<T> {
        void preencher(RetentorDeViews retentor, T item, int position);
    }

    private final Context context;
    private final List<T> itens;
    private final int layoutId;
    private final Preenchedor<T> preenchedor;

    public AdaptadorRapido(Context context, List<T> itens, int layoutId, Preenchedor<T> preenchedor) {
        this.context = context;
        this.itens = itens;
        this.layoutId = layoutId;
        this.preenchedor = preenchedor;
    }

    @Override
    public int getCount() {
        return itens != null ? itens.size() : 0;
    }

    @Override
    public T getItem(int position) {
        return itens.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        
        // 1. Infla a view se ainda não existir (reciclagem)
        if (view == null) {
            view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        }

        // 2. Cria (ou recupera do cache) o RetentorDeViews e chama o seu preenchedor
        if (preenchedor != null) {
            preenchedor.preencher(RetentorDeViews.de(view), getItem(position), position);
        }

        return view;
    }

    /**
     * Atualiza a lista de itens e avisa a ListView para redesenhar na tela.
     * Útil para quando você faz um "Refresh".
     */
    public void atualizar(List<T> novaLista) {
        if (this.itens != null) {
            this.itens.clear();
            if (novaLista != null) {
                this.itens.addAll(novaLista);
            }
        }
        notifyDataSetChanged();
    }
}