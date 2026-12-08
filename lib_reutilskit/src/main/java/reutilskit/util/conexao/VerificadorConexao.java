package reutilskit.util.conexao;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

/**
 * Utilitário para verificar o estado da conexão de rede.
 */
public class VerificadorConexao {

    /** Retorna true se o celular estiver conectado à internet. */
    public static boolean temInternet(Context contexto) {
        ConnectivityManager gerenciador = (ConnectivityManager) contexto.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (gerenciador == null) return false;
        
        Network redeAtiva = gerenciador.getActiveNetwork();
        if (redeAtiva == null) return false;
        
        NetworkCapabilities capacidades = gerenciador.getNetworkCapabilities(redeAtiva);
        return capacidades != null && 
               (capacidades.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capacidades.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capacidades.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    /** Retorna o tipo de conexão atual: "Wi-Fi", "Dados Móveis", "Ethernet" ou "Desconectado". */
    public static String obterTipoConexao(Context contexto) {
        ConnectivityManager gerenciador = (ConnectivityManager) contexto.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (gerenciador == null) return "Desconectado";

        Network redeAtiva = gerenciador.getActiveNetwork();
        if (redeAtiva == null) return "Desconectado";

        NetworkCapabilities capacidades = gerenciador.getNetworkCapabilities(redeAtiva);
        if (capacidades != null) {
            if (capacidades.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return "Wi-Fi";
            if (capacidades.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) return "Dados Móveis";
            if (capacidades.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) return "Ethernet";
        }
        return "Desconectado";
    }
}