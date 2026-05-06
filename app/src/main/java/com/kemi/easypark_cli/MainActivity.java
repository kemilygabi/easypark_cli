package com.kemi.easypark_cli;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private String URL_BASE = "http://10.0.0.3/easypark_api/";
    private int idVeiculo;
    private TextView crono;
    private Handler timerHandler = new Handler();
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Recuperando dados passados pela LoginActivity
        idVeiculo = getIntent().getIntExtra("ID_VEICULO", -1);
        String nome = getIntent().getStringExtra("NOME_USER");
        String placa = getIntent().getStringExtra("PLACA");
        String modelo = getIntent().getStringExtra("MODELO");
        String horaBanco = getIntent().getStringExtra("HORA_ENT_BANCO");

        // Referenciando componentes do layout
        TextView tvBoasVindas = findViewById(R.id.tvBoasVindas);
        TextView txtResultado = findViewById(R.id.txtResultado);
        TextView btnVoltar = findViewById(R.id.btnVoltar);
        crono = findViewById(R.id.tvTempoReal);
        AppCompatButton btnPagar = findViewById(R.id.btnPagar);

        // Configurando textos iniciais
        tvBoasVindas.setText("Olá, " + (nome != null ? nome : "Maria"));
        txtResultado.setText((modelo != null ? modelo : "Veículo") + " (" + placa + ")");

        // Inicia o cronômetro
        iniciarCronometro(horaBanco);

        // Ação do botão voltar para login
        btnVoltar.setOnClickListener(v -> {
            pararCronometro();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Ação do botão Finalizar e Pagar
        btnPagar.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Finalizar")
                    .setMessage("Deseja encerrar a estadia?")
                    .setPositiveButton("SIM", (d, w) -> registrarSaida())
                    .setNegativeButton("NÃO", null).show();
        });
    }

    private void pararCronometro() {
    }

    private void iniciarCronometro(String horaStr) {
        try {
            String[] partes = horaStr.split(":");
            final long entradaSegundos = (Integer.parseInt(partes[0]) * 3600) +
                    (Integer.parseInt(partes[1]) * 60) +
                    Integer.parseInt(partes[2]);

            timerRunnable = new Runnable() {
                @Override
                public void run() {
                    Calendar agora = Calendar.getInstance();
                    long agoraSegundos = (agora.get(Calendar.HOUR_OF_DAY) * 3600) +
                            (agora.get(Calendar.MINUTE) * 60) +
                            (agora.get(Calendar.SECOND));

                    long diff = agoraSegundos - entradaSegundos;
                    if (diff < 0) diff += 86400;

                    long h = diff / 3600;
                    long m = (diff % 3600) / 60;
                    long s = diff % 60;

                    crono.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s));
                    timerHandler.postDelayed(this, 1000);
                }
            };
            timerHandler.post(timerRunnable);
        } catch (Exception e) {
            crono.setText("00:00:00");
        }
    }
    private void registrarSaida() {
        final String tempoFinal = crono.getText().toString();
        timerHandler.removeCallbacks(timerRunnable);

        StringRequest req = new StringRequest(Request.Method.POST, URL_BASE + "registrar_saida.php",
                response -> {

                    String valorApenas = response.substring(response.indexOf("R$"));


                    String mensagemFinal = "Saída Registrada\n" +
                            "Tempo: " + tempoFinal + "\n" +
                            "Valor Total: " + valorApenas;

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Pagamento Efetuado")
                            .setMessage(mensagemFinal)
                            .setPositiveButton("OK", (dialog, which) -> {
                                // Não fecha mais o app ao clicar em OK
                                dialog.dismiss();
                            })
                            .setCancelable(false)
                            .show();
                },
                error -> {
                    timerHandler.post(timerRunnable);
                    Toast.makeText(MainActivity.this, "Erro ao registrar saída", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("id", String.valueOf(idVeiculo));
                p.put("tempo_total", tempoFinal);
                return p;
            }
        };
        Volley.newRequestQueue(this).add(req);
    }
}