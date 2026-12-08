package reutilskit.util.listas;

import android.util.SparseArray;
import android.view.View;

/**
 * Cache de Views de uma linha.
 * Guarda as referências para não precisar chamar findViewById() toda vez.
 */
public class RetentorDeViews {

    private final SparseArray<View> cache = new SparseArray<>();
    private final View itemView;

    private RetentorDeViews(View itemView) {
        this.itemView = itemView;
    }

    /** Cria (ou recupera do cache) o RetentorDeViews de uma linha */
    public static RetentorDeViews de(View itemView) {
        RetentorDeViews retentor = (RetentorDeViews) itemView.getTag();
        if (retentor == null) {
            retentor = new RetentorDeViews(itemView);
            itemView.setTag(retentor);
        }
        return retentor;
    }

    /** Recupera uma View pelo ID (só faz findViewById na primeira vez) */
    @SuppressWarnings("unchecked")
    public <T extends View> T obter(int id) {
        View v = cache.get(id);
        if (v == null) {
            v = itemView.findViewById(id);
            cache.put(id, v);
        }
        return (T) v;
    }
}