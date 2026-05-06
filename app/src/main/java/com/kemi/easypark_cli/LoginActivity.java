package com.kemi.easypark_cli;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private EditText etNome, etPlaca;
    private AppCompatButton btnEntrar;
    private String URL_LOGIN = "http://10.0.0.3/easypark_api/listar_veiculos.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etNome = findViewById(R.id.etNome);
        etPlaca = findViewById(R.id.etPlaca);
        btnEntrar = findViewById(R.id.btnEntrar);

        btnEntrar.setOnClickListener(v -> {
            String nome = etNome.getText().toString().trim();
            String placa = etPlaca.getText().toString().trim();

            if (nome.isEmpty() || placa.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            } else {
                validarLogin(nome, placa);
            }
        });
    }

    private void validarLogin(String nome, String placaDigitada) {
        StringRequest req = new StringRequest(Request.Method.GET, URL_LOGIN,
                response -> {
                    try {

                        JSONArray veiculos = new JSONArray(response);
                        boolean encontrado = false;

                        for (int i = 0; i < veiculos.length(); i++) {
                            JSONObject obj = veiculos.getJSONObject(i);

                            // Compara a placa do banco com a digitada
                            if (obj.getString("placa").equalsIgnoreCase(placaDigitada)) {
                                encontrado = true;

                                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                intent.putExtra("NOME_USER", nome);
                                intent.putExtra("PLACA", obj.getString("placa"));
                                intent.putExtra("ID_VEICULO", obj.getInt("id"));
                                intent.putExtra("MODELO", obj.optString("modelo", "Veículo"));
                                // Usa exatamente o nome do seu PHP: horaEntrada
                                intent.putExtra("HORA_ENT_BANCO", obj.getString("horaEntrada"));

                                startActivity(intent);
                                finish();
                                break;
                            }
                        }

                        if (!encontrado) {
                            Toast.makeText(this, "Veículo não encontrado ou não estacionado", Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        Log.e("API_ERROR", "Erro no JSON: " + response);
                        Toast.makeText(this, "Erro ao processar dados do servidor", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Erro de conexão", Toast.LENGTH_SHORT).show()
        );
        Volley.newRequestQueue(this).add(req);
    }
}