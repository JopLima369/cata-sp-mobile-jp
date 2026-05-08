package com.example.catasp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ViewActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view);

        BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        bottomNavigation.setSelectedItemId(R.id.nav_calendar);

        // Lógica de Estado Vazio ou Resultado
        boolean searchPerformed = getIntent().getBooleanExtra("SEARCH_PERFORMED", false);
        if (!searchPerformed) {
            setupEmptyState();
        } else {
            String region = getIntent().getStringExtra("REGION");
            String cep = getIntent().getStringExtra("CEP");
            setupResultState(region, cep);
        }

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(getApplicationContext(), MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_calendar) {
                return true;
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(getApplicationContext(), AboutActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
        
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Configuração do botão "Fazer nova consulta"
        findViewById(R.id.btn_new_search).setOnClickListener(v -> {
            Intent intent = new Intent(ViewActivity.this, MainActivity.class);
            // FLAG_ACTIVITY_CLEAR_TOP faz com que, se a MainActivity já estiver aberta, 
            // ela apenas volte para o topo, fechando a tela de resultado.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void setupEmptyState() {
        // Banner
        findViewById(R.id.banner_layout).setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_hint)));
        ((TextView) findViewById(R.id.tv_banner_title)).setText(R.string.banner_waiting);
        ((TextView) findViewById(R.id.tv_banner_sub)).setText(R.string.banner_waiting_sub);
        ((ImageView) findViewById(R.id.banner_icon)).setImageResource(R.drawable.ic_info);

        // Endereço
        ((TextView) findViewById(R.id.tv_street)).setText(R.string.empty_address);
        ((TextView) findViewById(R.id.tv_neighborhood)).setText(R.string.empty_info);
        findViewById(R.id.layout_cep_badge).setVisibility(View.GONE);

        // Datas
        findViewById(R.id.card_dates).setAlpha(0.5f);
        ((TextView) findViewById(R.id.tv_dates_sub)).setText(R.string.empty_date);
        findViewById(R.id.tv_dates_badge).setVisibility(View.GONE);
        findViewById(R.id.layout_date_item_1).setVisibility(View.GONE);
        findViewById(R.id.layout_date_item_2).setVisibility(View.GONE);

        // Detalhes
        ((TextView) findViewById(R.id.tv_value_schedule)).setText(R.string.empty_info);
        ((TextView) findViewById(R.id.tv_value_shift)).setText(R.string.empty_info);
        ((TextView) findViewById(R.id.tv_value_frequency)).setText(R.string.empty_info);
    }

    private void setupResultState(String region, String cep) {
        ((TextView) findViewById(R.id.tv_banner_sub)).setText(region + " · CEP " + cep);
        ((TextView) findViewById(R.id.tv_neighborhood)).setText("Bairro Encontrado · " + region);
        ((TextView) findViewById(R.id.tv_cep)).setText("CEP " + cep);
    }
}