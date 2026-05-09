package com.example.catasp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import okhttp3.OkHttpClient;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    // TESTE: Se 10.0.2.2 não funcionar, troque pelo seu IP do ipconfig (ex: "http://192.168.1.15:8000/")
    private static final String API_URL = "http://10.0.2.2:8000/";
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // Configurar OkHttpClient com timeout estendido para o Scraper
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();
        
        // Inicializar Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(API_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        
        apiService = retrofit.create(ApiService.class);

        // Configuração do Spinner (AutoCompleteTextView)
        String[] regions = getResources().getStringArray(R.array.regions);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, regions);
        AutoCompleteTextView autoCompleteTextView = findViewById(R.id.spinner_region);
        autoCompleteTextView.setAdapter(adapter);

        EditText editCep = findViewById(R.id.edit_cep);
        TextView tvValidationMsg = findViewById(R.id.tv_validation_msg);

        // Configuração do botão de consulta
        MaterialButton btnConsult = findViewById(R.id.btn_consult);
        btnConsult.setOnClickListener(v -> {
            String region = autoCompleteTextView.getText().toString();
            String cep = editCep.getText().toString();

            boolean isRegionValid = !region.isEmpty();
            boolean isCepValid = !cep.isEmpty() && cep.length() >= 8;

            if (isRegionValid && isCepValid) {
                tvValidationMsg.setTextColor(ContextCompat.getColor(this, R.color.text_hint));
                tvValidationMsg.setText(R.string.validation_error);
                
                // Mapear região para o formato da API (ex: "Zona Norte" -> "zona-norte")
                String apiRegion = region.toLowerCase().replace(" ", "-");

                // Chamar API
                btnConsult.setEnabled(false);
                btnConsult.setText("Consultando...");

                apiService.getCollectionSchedule(apiRegion, cep).enqueue(new Callback<CollectionResponse>() {
                    @Override
                    public void onResponse(Call<CollectionResponse> call, Response<CollectionResponse> response) {
                        btnConsult.setEnabled(true);
                        btnConsult.setText(R.string.btn_consult);

                        if (response.isSuccessful() && response.body() != null) {
                            android.util.Log.d("API_SUCCESS", "Dados recebidos: " + response.body().endereco.logradouro);
                            Intent intent = new Intent(MainActivity.this, ViewActivity.class);
                            intent.putExtra("SEARCH_PERFORMED", true);
                            intent.putExtra("COLLECTION_DATA", response.body());
                            startActivity(intent);
                        } else {
                            String errorMsg = "Erro na API: " + response.code();
                            if (response.code() == 404) {
                                errorMsg = "Cronograma não encontrado para este CEP";
                            }
                            android.util.Log.e("API_ERROR", "Código: " + response.code());
                            Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<CollectionResponse> call, Throwable t) {
                        btnConsult.setEnabled(true);
                        btnConsult.setText(R.string.btn_consult);
                        android.util.Log.e("API_FAILURE", "Erro: " + t.getMessage());
                        
                        // Mostra o erro real para sabermos o que está bloqueando
                        String mensagemErro = "Falha na conexão: " + t.getLocalizedMessage();
                        if (t.getMessage().contains("CLEARTEXT")) {
                            mensagemErro = "Erro de segurança HTTP. Verifique o Manifest.";
                        }
                        Toast.makeText(MainActivity.this, mensagemErro, Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                // Destaca a mensagem em vermelho caso falte algo
                tvValidationMsg.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
                tvValidationMsg.setText(R.string.validation_error_alert);
            }
        });

        // Configuração da navegação inferior
        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        bottomNavigation.setSelectedItemId(R.id.nav_home);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_calendar) {
                startActivity(new Intent(getApplicationContext(), ViewActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(getApplicationContext(), AboutActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }
}