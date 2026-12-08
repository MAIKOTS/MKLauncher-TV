package app.tela.launcher;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.TextView;
import android.util.Log;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

import reutilskit.util.thread.Assincrono;

public class GerenciadorRelogio {

    private final Context contexto;
    private final TextView txtRelogio;
    private final Handler handlerRelogio;
    private Runnable runnableRelogio;
    
    private boolean isSincronizado = false;
    private long horaServidorMs = 0;
    private long tempoSincronizacaoElapsed = 0;
    private long timeOffsetLocal = 0; // Offset caso a gente precise usar a hora da TV

    private static final int OFFSET_FUSO_HORAS = -3; 

    public GerenciadorRelogio(Context contexto, TextView txtRelogio) {
        this.contexto = contexto;
        this.txtRelogio = txtRelogio;
        this.handlerRelogio = new Handler(Looper.getMainLooper());
    }

    public void iniciar() {
        sincronizarComInternet();
        runnableRelogio = new Runnable() {
            @Override
            public void run() {
                long baseTimeMs;

                if (isSincronizado) {
                    // Se sincronizou com a internet, usa o relógio de precisão
                    long tempoDecorrido = SystemClock.elapsedRealtime() - tempoSincronizacaoElapsed;
                    baseTimeMs = horaServidorMs + tempoDecorrido;
                } else {
                    // Se ainda não sincronizou, usa a hora da TV local como fallback
                    baseTimeMs = System.currentTimeMillis();
                }
                
                // Aplica o fuso horário (Brasília = -3)
                long horaBrasiliaMs = baseTimeMs + (OFFSET_FUSO_HORAS * 60 * 60 * 1000L);
                
                // Extração matemática pura, livre do SimpleDateFormat da TV
                long totalSegundos = horaBrasiliaMs / 1000;
                long minutos = (totalSegundos / 60) % 60;
                long horas = (totalSegundos / 3600) % 24;
                
                String horaFormatada = String.format(Locale.getDefault(), "%02d:%02d", horas, minutos);
                txtRelogio.setText(horaFormatada);
                
                handlerRelogio.postDelayed(this, 1000);
            }
        };
        handlerRelogio.post(runnableRelogio);
    }

    public void parar() {
        if (runnableRelogio != null) {
            handlerRelogio.removeCallbacks(runnableRelogio);
        }
    }

    public void sincronizarComInternet() {
        Assincrono.executar(
            () -> {
                long serverTime = 0;
                try {
                    // Tenta HTTPS primeiro
                    URL url = new URL("https://www.google.com");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("HEAD");
                    conn.setConnectTimeout(4000);
                    conn.setReadTimeout(4000);
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                    conn.connect();
                    
                    serverTime = conn.getHeaderFieldDate("Date", 0);
                    conn.disconnect();
                } catch (Exception e) {
                    Log.e("Relogio", "HTTPS falhou, tentando HTTP...");
                    try {
                        // Se HTTPS falhar (por causa do ano errado da TV), tenta HTTP
                        URL url = new URL("http://www.google.com");
                        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                        conn.setRequestMethod("HEAD");
                        conn.setConnectTimeout(4000);
                        conn.setReadTimeout(4000);
                        conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                        conn.connect();
                        
                        serverTime = conn.getHeaderFieldDate("Date", 0);
                        conn.disconnect();
                    } catch (Exception ex) {
                        Log.e("Relogio", "Falha total na sincronização: " + ex.getMessage());
                    }
                }
                return serverTime;
            },
            new Assincrono.Resultado<Long>() {
                @Override
                public void sucesso(Long serverTime) {
                    if (serverTime > 0) {
                        horaServidorMs = serverTime;
                        tempoSincronizacaoElapsed = SystemClock.elapsedRealtime();
                        isSincronizado = true;
                    }
                }

                @Override
                public void erro(String mensagem) { }
            }
        );
    }
}