package com.example.catasp;

import android.content.Intent;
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
            CollectionResponse data = (CollectionResponse) getIntent().getSerializableExtra("COLLECTION_DATA");
            if (data != null) {
                setupResultState(data);
            } else {
                setupEmptyState();
            }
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
        ((LinearLayout) findViewById(R.id.layout_dates_container)).removeAllViews();

        // Detalhes
        ((TextView) findViewById(R.id.tv_value_schedule)).setText(R.string.empty_info);
        ((TextView) findViewById(R.id.tv_value_shift)).setText(R.string.empty_info);
        ((TextView) findViewById(R.id.tv_value_frequency)).setText(R.string.empty_info);
    }

    private void setupResultState(CollectionResponse data) {
        if (data == null || data.endereco == null || data.cronograma == null) {
            setupEmptyState();
            return;
        }

        // Banner
        findViewById(R.id.banner_layout).setBackgroundTintList(null);
        ((TextView) findViewById(R.id.tv_banner_title)).setText(R.string.banner_title);
        ((TextView) findViewById(R.id.tv_banner_sub)).setText(data.endereco.logradouro + " · " + data.endereco.cep);
        ((ImageView) findViewById(R.id.banner_icon)).setImageResource(R.drawable.ic_check_circle);

        // Endereço
        ((TextView) findViewById(R.id.tv_street)).setText(data.endereco.logradouro);
        ((TextView) findViewById(R.id.tv_neighborhood)).setText(data.endereco.bairro + " · " + data.endereco.cidade);
        findViewById(R.id.layout_cep_badge).setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.tv_cep)).setText(data.endereco.cep);
        
        // Detalhes da Operação
        ((TextView) findViewById(R.id.tv_value_schedule)).setText(data.cronograma.horario);
        ((TextView) findViewById(R.id.tv_value_shift)).setText(data.cronograma.turno);
        ((TextView) findViewById(R.id.tv_value_frequency)).setText(data.cronograma.frequencia);

        // Configurar Cronograma de Datas
        findViewById(R.id.card_dates).setAlpha(1.0f);
        findViewById(R.id.tv_dates_badge).setVisibility(View.VISIBLE);

        LinearLayout container = findViewById(R.id.layout_dates_container);
        container.removeAllViews();

        // Tenta separar as datas caso a API mande "15/05, 20/05" ou usando ";"
        String rawDatas = data.cronograma.datas;
        android.util.Log.e("CATA_SP_DEBUG", "STRING RAW DA API: " + rawDatas);

        String separator = rawDatas.contains(";") ? ";" : ",";
        String[] todasDatasRaw = rawDatas.split(separator);

        // Lista para armazenar objetos Date reais para ordenação
        java.util.List<java.util.Date> datasObjetos = new java.util.ArrayList<>();
        
        // Data de hoje (zerando horas para comparação justa)
        java.util.Calendar calHoje = java.util.Calendar.getInstance();
        calHoje.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calHoje.set(java.util.Calendar.MINUTE, 0);
        calHoje.set(java.util.Calendar.SECOND, 0);
        calHoje.set(java.util.Calendar.MILLISECOND, 0);
        java.util.Date hojeDate = calHoje.getTime();
        
        android.util.Log.e("CATA_SP_DEBUG", "DATA DE HOJE CONSIDERADA: " + hojeDate.toString());

        java.text.SimpleDateFormat sdfCompleto = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());

        for (String dRaw : todasDatasRaw) {
            String dTrim = dRaw.trim();
            if (dTrim.isEmpty()) continue;
            
            try {
                if (dTrim.matches("\\d{2}/\\d{2}/\\d{4}")) {
                    java.util.Date dParsed = sdfCompleto.parse(dTrim);
                    if (dParsed != null) {
                        boolean isFutureOrToday = dParsed.after(hojeDate) || isSameDay(dParsed, hojeDate);
                        android.util.Log.e("CATA_SP_DEBUG", "DATA: " + dTrim + " | É FUTURA/HOJE? " + isFutureOrToday);
                        
                        if (isFutureOrToday) {
                            datasObjetos.add(dParsed);
                        }
                    }
                } else {
                    android.util.Log.e("CATA_SP_DEBUG", "FORMATO INVÁLIDO OU DATA NÃO RECONHECIDA: " + dTrim);
                }
            } catch (Exception e) {
                android.util.Log.e("CATA_SP_DEBUG", "ERRO NO PARSE DA DATA: " + dTrim, e);
            }
        }

        // Ordena as datas cronologicamente (da mais próxima para a mais distante)
        java.util.Collections.sort(datasObjetos);
        android.util.Log.e("CATA_SP_DEBUG", "TOTAL DE DATAS APÓS FILTRO E ORDENAÇÃO: " + datasObjetos.size());

        // Atualiza o badge com a quantidade filtrada
        ((TextView) findViewById(R.id.tv_dates_badge)).setText(datasObjetos.size() + " DATAS");

        // Atualiza o subtítulo com o mês e ano da próxima coleta (a primeira da lista ordenada)
        if (!datasObjetos.isEmpty()) {
            java.util.Date proximaData = datasObjetos.get(0);
            
            // LOG DE ERRO PARA FORÇAR VISIBILIDADE NO LOGCAT
            android.util.Log.e("CATA_SP_DATE", "PROXIMA DATA ENCONTRADA: " + proximaData.toString());
            
            java.text.SimpleDateFormat sdfMonthYear = new java.text.SimpleDateFormat("MMMM 'de' yyyy", new java.util.Locale("pt", "BR"));
            String formatted = sdfMonthYear.format(proximaData);
            String capitalized = formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
            ((TextView) findViewById(R.id.tv_dates_sub)).setText(capitalized);
            android.util.Log.e("CATA_SP_DATE", "TEXTO DEFINIDO NO SUBTITULO: " + capitalized);
        } else {
            android.util.Log.e("CATA_SP_DATE", "NENHUMA DATA FUTURA ENCONTRADA NA LISTA!");
        }
        
        android.view.LayoutInflater inflater = android.view.LayoutInflater.from(this);

        // Formatos para exibição nos cards
        java.text.SimpleDateFormat sdfDay = new java.text.SimpleDateFormat("dd", java.util.Locale.getDefault());
        java.text.SimpleDateFormat sdfMonthShort = new java.text.SimpleDateFormat("MMM", new java.util.Locale("pt", "BR"));

        for (int i = 0; i < datasObjetos.size(); i++) {
            java.util.Date dateObj = datasObjetos.get(i);
            String fullDateStr = sdfCompleto.format(dateObj);

            View itemView = inflater.inflate(R.layout.item_date, container, false);
            
            // Ajustar largura para ocupar quase toda a tela (efeito de paging)
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            
            // Adicionar margem entre os itens
            layoutParams.setMargins(0, 0, 32, 0);
            itemView.setLayoutParams(layoutParams);

            TextView tvDay = itemView.findViewById(R.id.tv_item_day);
            TextView tvMonth = itemView.findViewById(R.id.tv_item_month);
            TextView tvFullDate = itemView.findViewById(R.id.tv_item_full_date);
            TextView tvWeekday = itemView.findViewById(R.id.tv_item_weekday);
            ImageView ivArrow = itemView.findViewById(R.id.iv_item_arrow);
            View bubble = itemView.findViewById(R.id.date_bubble);

            // Define a data completa (ex: 15/05/2026)
            tvFullDate.setText(fullDateStr);
            
            // Extrai o DIA (ex: 15)
            tvDay.setText(sdfDay.format(dateObj));

            // Extrai o MÊS abreviado (ex: MAI) e coloca em maiúsculo
            String mesAbrev = sdfMonthShort.format(dateObj).toUpperCase().replace(".", "");
            tvMonth.setText(mesAbrev);

            // Configura o dia da semana ou status
            tvWeekday.setText(i == 0 ? "Próxima coleta" : "Agendado");

            // Se for o primeiro item, aplica estilo "Próxima" do print
            if (i == 0) {
                itemView.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(this, R.color.chip_background)));
                bubble.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(this, R.color.primary_medium)));
                tvDay.setTextColor(ContextCompat.getColor(this, R.color.white));
                tvMonth.setTextColor(ContextCompat.getColor(this, R.color.primary_light));
                ivArrow.setImageTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(this, R.color.primary_medium)));
            } else {
                // Garantir estilo neutro para os outros (importante na reciclagem manual)
                itemView.setBackgroundTintList(null);
                bubble.setBackgroundTintList(null);
                tvDay.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                tvMonth.setTextColor(ContextCompat.getColor(this, R.color.text_hint));
                ivArrow.setImageTintList(android.content.res.ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_hint)));
            }

            container.addView(itemView);
        }
    }

    private boolean isSameDay(java.util.Date d1, java.util.Date d2) {
        java.util.Calendar cal1 = java.util.Calendar.getInstance();
        java.util.Calendar cal2 = java.util.Calendar.getInstance();
        cal1.setTime(d1);
        cal2.setTime(d2);
        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
               cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR);
    }
}