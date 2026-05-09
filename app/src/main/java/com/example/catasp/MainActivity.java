package com.example.catasp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import androidx.core.content.ContextCompat;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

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
                
                Intent intent = new Intent(MainActivity.this, ViewActivity.class);
                intent.putExtra("SEARCH_PERFORMED", true);
                intent.putExtra("REGION", region);
                intent.putExtra("CEP", cep);
                startActivity(intent);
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

//