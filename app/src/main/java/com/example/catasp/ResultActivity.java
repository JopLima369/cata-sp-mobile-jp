package com.example.catasp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class ResultActivity extends AppCompatActivity {

    private TextView resultText;
    private TextView resultMessage;
    private TextView correctAnswersText;
    private TextView percentageText;
    private MaterialButton retakeButton;
    private MaterialButton homeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        resultText = findViewById(R.id.resultText);
        resultMessage = findViewById(R.id.resultMessage);
        correctAnswersText = findViewById(R.id.correctAnswers);
        percentageText = findViewById(R.id.percentage);
        retakeButton = findViewById(R.id.button);
        homeButton = findViewById(R.id.button2);

        // Get data from intent
        Intent intent = getIntent();
        int correctAnswers = intent.getIntExtra("correctAnswers", 0);
        int totalQuestions = 5;
        int percentage = (correctAnswers * 100) / totalQuestions;

        // Display results
        resultText.setText(correctAnswers + "/" + totalQuestions + " - " + percentage + "%");
        correctAnswersText.setText(String.valueOf(correctAnswers));
        percentageText.setText(percentage + "%");

        // Set message based on performance
        if (percentage == 100) {
            resultMessage.setText("Perfeito! Você é um especialista em sustentabilidade!");
        } else if (percentage >= 80) {
            resultMessage.setText("Excelente! Você conhece bem o tema!");
        } else if (percentage >= 60) {
            resultMessage.setText("Bom trabalho! Continue aprendendo sobre sustentabilidade.");
        } else if (percentage >= 40) {
            resultMessage.setText("Legal! Você pode melhorar seus conhecimentos.");
        } else {
            resultMessage.setText("Não desista! Tente novamente e aprenda mais!");
        }

        // Set button click listeners
        retakeButton.setOnClickListener(v -> retakeQuiz());
        homeButton.setOnClickListener(v -> goHome());
    }

    private void retakeQuiz() {
        Intent intent = new Intent(this, StartQuizActivity.class);
        startActivity(intent);
        finish();
    }

    private void goHome() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
