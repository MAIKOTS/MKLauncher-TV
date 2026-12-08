package app.tela.launcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.ImageView;

public class GerenciadorRede {

    public interface CallbackRede {
        void aoMudarRede(boolean conectado);
    }

    private final Context contexto;
    private final ImageView imgWifi;
    private BroadcastReceiver receptorRede;
    private boolean registrado = false;
    private final CallbackRede callbackRede;

    public GerenciadorRede(Context contexto, ImageView imgWifi, CallbackRede callbackRede) {
        this.contexto = contexto;
        this.imgWifi = imgWifi;
        this.callbackRede = callbackRede;
    }

    public void iniciar() {
        atualizarStatus();
        if (!registrado) {
            receptorRede = new BroadcastReceiver() {
                @Override
                public void onReceive(Context c, Intent i) {
                    boolean conectado = atualizarStatus();
                    if (callbackRede != null) {
                        callbackRede.aoMudarRede(conectado);
                    }
                }
            };
            contexto.registerReceiver(receptorRede, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
            registrado = true;
        }
    }

    public void parar() {
        if (receptorRede != null && registrado) {
            try {
                contexto.unregisterReceiver(receptorRede);
                registrado = false;
            } catch (IllegalArgumentException ignored) { }
        }
    }

    private boolean atualizarStatus() {
        try {
            ConnectivityManager cm = (ConnectivityManager) contexto.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            boolean conectado = activeNetwork != null && activeNetwork.isConnectedOrConnecting();
            imgWifi.setAlpha(conectado ? 1f : 0.3f);
            return conectado;
        } catch (Exception e) {
            return false;
        }
    }
}