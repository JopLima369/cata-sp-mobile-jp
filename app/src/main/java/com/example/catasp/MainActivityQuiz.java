package com.example.catasp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.catasp.databinding.ActivityQuestionBinding;

import java.util.ArrayList;
import java.util.List;

public class MainActivityQuiz extends AppCompatActivity {

    private ActivityQuestionBinding binding;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityQuestionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadQuestions();
        displayQuestion();

        binding.nextButton.setOnClickListener(v -> {
            int selectedId = binding.optionsGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Por favor, selecione uma opção.", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton selectedRadioButton = findViewById(selectedId);
            int selectedIndex = binding.optionsGroup.indexOfChild(selectedRadioButton);

            if (selectedIndex == questions.get(currentQuestionIndex).getCorrectAnswerIndex()) {
                score++;
            }

            currentQuestionIndex++;
            if (currentQuestionIndex < questions.size()) {
                displayQuestion();
            } else {
                Intent intent = new Intent(this, ResultActivity.class);
                intent.putExtra("correctAnswers", score);
                startActivity(intent);
                finish();
            }
        });
    }

    private void loadQuestions() {
        questions = new ArrayList<>();
        questions.add(new Question("O que é o Protocolo de Kyoto?", new String[]{
            "Um tratado internacional para reduzir emissões de gases de efeito estufa",
            "Um protocolo para reciclagem de plásticos",
            "Um acordo sobre energia nuclear",
            "Um plano para reflorestamento global"
        }, 0));

        questions.add(new Question("Qual é a principal fonte de energia renovável no Brasil?", new String[]{
            "Solar",
            "Eólica",
            "Hidrelétrica",
            "Geotérmica"
        }, 2));

        questions.add(new Question("O que significa 'reciclagem'?", new String[]{
            "Queimar lixo",
            "Reutilizar materiais",
            "Enterrar lixo",
            "Transformar lixo em energia"
        }, 1));

        questions.add(new Question("Qual gás é o principal responsável pelo efeito estufa?", new String[]{
            "Oxigênio",
            "Dióxido de carbono",
            "Nitrogênio",
            "Hélio"
        }, 1));

        questions.add(new Question("O que é sustentabilidade?", new String[]{
            "Crescimento econômico sem limites",
            "Atender necessidades atuais sem comprometer gerações futuras",
            "Exploração máxima de recursos naturais",
            "Foco apenas em tecnologias verdes"
        }, 1));
    }

    private void displayQuestion() {
        Question currentQuestion = questions.get(currentQuestionIndex);
        binding.questionNumber.setText("Pergunta " + (currentQuestionIndex + 1) + " de 5");
        binding.questionText.setText(currentQuestion.getQuestionText());

        String[] options = currentQuestion.getOptions();
        binding.option1.setText(options[0]);
        binding.option2.setText(options[1]);
        binding.option3.setText(options[2]);
        binding.option4.setText(options[3]);

        binding.optionsGroup.clearCheck();

        if (currentQuestionIndex == questions.size() - 1) {
            binding.nextButton.setText("Finalizar");
        }
    }
}

