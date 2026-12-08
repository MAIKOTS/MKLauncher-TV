package app.tela.launcher;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import app.R;

public class AdaptadorApps extends RecyclerView.Adapter<AdaptadorApps.AppViewHolder> {

    public interface NavegacaoListener {
        boolean onNavegacaoVertical(int direcao, int posicaoAtual, int indiceFileira);
        void onItemFocado(int posicao, int indiceFileira, View itemView);
    }

    private final Context context;
    private final List<ResolveInfo> appsList;
    private final PackageManager pm;
    private final CacheIcones cacheIcones;
    private final int indiceFileira;
    private final boolean focarPrimeiroDaLista;
    private final NavegacaoListener listener;
    private final ImageView iconeCategoria;
    private final boolean isTV;

    public AdaptadorApps(Context context, List<ResolveInfo> appsList, CacheIcones cacheIcones, 
                         int indiceFileira, boolean focarPrimeiroDaLista, NavegacaoListener listener,
                         ImageView iconeCategoria, boolean isTV) {
        this.context = context;
        this.appsList = appsList;
        this.pm = context.getPackageManager();
        this.cacheIcones = cacheIcones;
        this.indiceFileira = indiceFileira;
        this.focarPrimeiroDaLista = focarPrimeiroDaLista;
        this.listener = listener;
        this.iconeCategoria = iconeCategoria;
        this.isTV = isTV;
    }

    @NonNull
    @Override
    public AppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_app, parent, false);
        
        // CORREÇÃO: Usar ViewGroup.LayoutParams para evitar crash de cast
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (isTV) {
            params.width = (int) (200 * context.getResources().getDisplayMetrics().density);
        } else {
            params.width = (int) (120 * context.getResources().getDisplayMetrics().density);
        }
        view.setLayoutParams(params);

        return new AppViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppViewHolder holder, int position) {
        ResolveInfo app = appsList.get(position);
        String pacote = app.activityInfo.packageName;

        holder.nome.setText(app.loadLabel(pm).toString());

        // Ajusta o tamanho da Imagem com segurança
        LinearLayout.LayoutParams imgParams = (LinearLayout.LayoutParams) holder.icone.getLayoutParams();
        if (isTV) {
            imgParams.width = (int) (184 * context.getResources().getDisplayMetrics().density);
            imgParams.height = (int) (103 * context.getResources().getDisplayMetrics().density);
            holder.icone.setScaleType(ImageView.ScaleType.CENTER_CROP);
        } else {
            imgParams.width = (int) (72 * context.getResources().getDisplayMetrics().density);
            imgParams.height = (int) (72 * context.getResources().getDisplayMetrics().density);
            holder.icone.setScaleType(ImageView.ScaleType.FIT_CENTER);
        }
        holder.icone.setLayoutParams(imgParams);

        Bitmap imagemSalva = cacheIcones.carregarImagem(pacote, isTV);
        if (imagemSalva != null) {
            holder.icone.setImageBitmap(imagemSalva);
        } else {
            if (isTV && app.activityInfo.applicationInfo.loadBanner(pm) != null) {
                holder.icone.setImageDrawable(app.activityInfo.applicationInfo.loadBanner(pm));
            } else {
                holder.icone.setImageDrawable(app.loadIcon(pm));
            }
        }

        holder.itemView.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                    return listener.onNavegacaoVertical(1, holder.getAbsoluteAdapterPosition(), indiceFileira);
                } else if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                    return listener.onNavegacaoVertical(-1, holder.getAbsoluteAdapterPosition(), indiceFileira);
                } else if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
                    if (holder.getAbsoluteAdapterPosition() == getItemCount() - 1) return true;
                } else if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                    if (holder.getAbsoluteAdapterPosition() == 0) return true;
                }
            }
            return false;
        });

        holder.itemView.setOnClickListener(v -> {
            try {
                Intent launchIntent = pm.getLaunchIntentForPackage(pacote);
                if (launchIntent != null) {
                    context.startActivity(launchIntent);
                } else {
                    Intent intent = new Intent(Intent.ACTION_MAIN);
                    intent.addCategory(Intent.CATEGORY_LAUNCHER);
                    intent.setComponent(new ComponentName(app.activityInfo.packageName, app.activityInfo.name));
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                    context.startActivity(intent);
                }
            } catch (Exception e) {
                try {
                    context.startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                } catch (Exception ignored) { }
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            MenuAppContexto.mostrar(context, pacote);
            return true; 
        });

        holder.itemView.setOnFocusChangeListener((v, temFoco) -> {
            if (temFoco) {
                v.setElevation(20f); 
                v.animate().scaleX(1.05f).scaleY(1.05f).setDuration(150).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
                holder.nome.setTextColor(Color.WHITE);
                holder.nome.setTypeface(null, android.graphics.Typeface.BOLD);
                
                iconeCategoria.setColorFilter(context.getResources().getColor(R.color.destaque), PorterDuff.Mode.SRC_IN);
                listener.onItemFocado(holder.getAbsoluteAdapterPosition(), indiceFileira, holder.itemView);
            } else {
                v.setElevation(0f); 
                v.animate().scaleX(1f).scaleY(1f).setDuration(150).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
                holder.nome.setTextColor(context.getResources().getColor(R.color.texto_usuario));
                holder.nome.setTypeface(null, android.graphics.Typeface.NORMAL);
                iconeCategoria.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
            }
        });

        holder.itemView.setScaleX(1f);
        holder.itemView.setScaleY(1f);
        holder.itemView.setElevation(0f);
        holder.nome.setTextColor(context.getResources().getColor(R.color.texto_usuario));
        holder.nome.setTypeface(null, android.graphics.Typeface.NORMAL);

        if (position == 0 && focarPrimeiroDaLista) {
            holder.itemView.post(holder.itemView::requestFocus);
        }
    }

    @Override
    public int getItemCount() { return appsList.size(); }

    static class AppViewHolder extends RecyclerView.ViewHolder {
        ImageView icone;
        TextView nome;
        AppViewHolder(View itemView) {
            super(itemView);
            this.icone = itemView.findViewById(R.id.img_icone);
            this.nome = itemView.findViewById(R.id.txt_nome_app);
        }
    }
}