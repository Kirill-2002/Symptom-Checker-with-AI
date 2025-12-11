package com.example.symp;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class Recomends extends AppCompatActivity {

    private ProgressBar imtProgressBar;

    private void updateProgressBar(double imt) {
        // Определите диапазоны нормы ИМТ
        double lowerBound = 18.5;
        double upperBound = 24.9;

        if (imt >= lowerBound && imt <= upperBound) {
            // ИМТ в норме
            imtProgressBar.setProgress(25);
            setProgressBarColor(R.color.green);
        } else {
            // ИМТ отклонен от нормы
            int progressPercent;
            int colorResId;

            if (imt < lowerBound) {
                // Недостаточный вес или низкий ИМТ
                progressPercent = 50; // например, 50%
                colorResId = R.color.orange;
            } else {
                // Избыточный вес или высокий ИМТ
                progressPercent = 75; // например, 75%
                colorResId = R.color.red;
            }

            imtProgressBar.setProgress(progressPercent);
            setProgressBarColor(colorResId);
        }
    }

    private void setProgressBarColor(int colorResId) {
        Drawable progressDrawable = imtProgressBar.getProgressDrawable().mutate();
        progressDrawable.setTint(ContextCompat.getColor(this, colorResId));
        imtProgressBar.setProgressDrawable(progressDrawable);
    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_recomends);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });






        imtProgressBar = findViewById(R.id.imtProgressBar);







        String email = getIntent().getStringExtra("email");
        TextView resultTextView = findViewById(R.id.resultTextView);
        TextView calorieResultTextView = findViewById(R.id.resultText);
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        TextView backbutton = findViewById(R.id.backText);
        backbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Recomends.this, Mainscreen.class);
                intent.putExtra("email", email);
                startActivity(intent);

            }
        });

        db.collection("userdata")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<DocumentSnapshot> documents = task.getResult().getDocuments();
                        if (!documents.isEmpty()) {
                            DocumentSnapshot document = documents.get(0);

                            String gender = document.getString("Gender");
                            String ageStr = document.getString("Age");
                            String weightStr = document.getString("Weight");
                            String heightStr = document.getString("Height");
                            String lowStr = document.getString("Low");
                            String mediumStr = document.getString("Medium");
                            String highStr = document.getString("High");

                            if (gender != null && ageStr != null && weightStr != null && heightStr != null) {
                                try {
                                    int age = Integer.parseInt(ageStr);
                                    double weightKg = Double.parseDouble(weightStr);
                                    double heightCm = Double.parseDouble(heightStr);
                                    double heightM = heightCm / 100;

                                    // Расчет базовой метаболической скорости (BMR) по формуле Миффлина-Сан Жеора
                                    double bmr;
                                    if (gender.equalsIgnoreCase("Мужской")) {
                                        bmr = 10 * weightKg + 6.25 * heightCm - 5 * age + 5;
                                    } else if (gender.equalsIgnoreCase("Женский")) {
                                        bmr = 10 * weightKg + 6.25 * heightCm - 5 * age - 161;
                                    } else {
                                        // Неизвестный пол
                                        calorieResultTextView.setText("Некорректное значение пола.");
                                        return;
                                    }

                                    // Определение коэффициента активности
                                    double activityMultiplier = 1.2; // минимум, если ничего не выбрано

                                    boolean isLowActive = "Yes".equalsIgnoreCase(lowStr);
                                    boolean isMediumActive = "Yes".equalsIgnoreCase(mediumStr);
                                    boolean isHighActive = "Yes".equalsIgnoreCase(highStr);

                                    // Предположим, что только один уровень активности выбран
                                    if (isHighActive) {
                                        activityMultiplier = 1.55; // активный образ жизни
                                    } else if (isMediumActive) {
                                        activityMultiplier = 1.375; // умеренная активность
                                    } else if (isLowActive) {
                                        activityMultiplier = 1.2; // малоподвижный образ жизни
                                    }

                                    double dailyCalories = bmr * activityMultiplier;

                                    // Вывод результата
                                    String resultText = String.format(
                                            "Ваш базовый обмен веществ (BMR): %.0f ккал\n" +
                                                    "Уровень активности: %s\n" +
                                                    "Общая суточная норма калорий: %.0f ккал",
                                            bmr,
                                            isHighActive ? "Высокий" : isMediumActive ? "Средний" : isLowActive ? "Низкий" : "Не выбран",
                                            dailyCalories);

                                    calorieResultTextView.setText(resultText);

                                } catch (NumberFormatException e) {
                                    calorieResultTextView.setText("Некорректные данные о возрасте, весе или росте.");
                                }
                            } else {
                                calorieResultTextView.setText("Данные о возрасте, весе или росте отсутствуют.");
                            }
                        } else {
                            calorieResultTextView.setText("Пользователь не найден.");
                        }
                    } else {
                        calorieResultTextView.setText("Ошибка при получении данных: " + task.getException());
                    }
                });

        db.collection("userdata")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Получаем список документов, соответствующих запросу
                        List<DocumentSnapshot> documents = task.getResult().getDocuments();
                        if (!documents.isEmpty()) {
                            // Предположим, что email уникален, берем первый документ
                            DocumentSnapshot document = documents.get(0);

                            // Получение данных из документа
                            String age = document.getString("Age");
                            String weight = document.getString("Weight");
                            String height = document.getString("Height");
                            String gender = document.getString("Gender");
                            String low = document.getString("Low");
                            String medium = document.getString("Medium");
                            String high = document.getString("High");
                            String habits = document.getString("Habits");
                            String alcohol = document.getString("Alcohol");
                            String nicotine = document.getString("Nicotine");





                            if (weight != null && height != null) {
                                try {
                                    double weightKg = Double.parseDouble(weight);
                                    double heightCm = Double.parseDouble(height);
                                    double heightM = heightCm / 100;


                                    // Расчет ИМТ
                                    double bmi = weightKg / (heightM * heightM);

                                    // Определение категории ИМТ
                                    String category;
                                    String healthRisks;
                                    String recommendations;

                                    if (bmi < 16) {
                                        category = "Выраженный дефицит массы тела";
                                        healthRisks = "Риск ухудшения здоровья.";
                                        recommendations = "Обратитесь к врачу для консультации.";
                                        updateProgressBar(bmi);
                                    } else if (bmi >= 16 && bmi < 16.9) {
                                        category = "Недостаточная масса тела";
                                        healthRisks = "Риск недоразвития организма.";
                                        recommendations = "Улучшайте питание.";
                                        updateProgressBar(bmi);
                                    } else if (bmi >= 17 && bmi < 18.4) {
                                        category = "Недостаточная масса тела";
                                        healthRisks = "Обратите внимание на питание.";
                                        recommendations = "Добавьте калорий в рацион.";
                                        updateProgressBar(bmi);
                                    } else if (bmi >= 18.5 && bmi < 24.9) {
                                        category = "Норма";
                                        healthRisks = "Отсутствуют значительные риски.";
                                        recommendations = "Поддерживайте здоровый образ жизни.";
                                        updateProgressBar(bmi);
                                    } else if (bmi >= 25 && bmi < 29.9) {
                                        category = "Избыточная масса тела";
                                        healthRisks = "Риск сердечно-сосудистых заболеваний.";
                                        recommendations = "Следите за питанием и физической активностью.";
                                        updateProgressBar(bmi);
                                    } else if (bmi >= 30 && bmi < 34.9) {
                                        category = "Ожирение I степени";
                                        healthRisks = "Высокий риск заболеваний.";
                                        recommendations = "Обратитесь к врачу, займитесь спортом.";
                                        updateProgressBar(bmi);
                                    } else if (bmi >= 35 && bmi < 39.9) {
                                        category = "Ожирение II степени";
                                        healthRisks = "Очень высокий риск заболеваний.";
                                        recommendations = "Необходима консультация специалиста.";
                                        updateProgressBar(bmi);
                                    } else { // bmi >= 40
                                        category = "Ожирение III степени";
                                        healthRisks = "Критический риск для здоровья.";
                                        recommendations = "Обязательно обратитесь к врачу.";
                                        updateProgressBar(bmi);
                                    }
                                    String resultText =
                                            String.format("Ваш ИМТ (Индекс массы тела): %.1f\nКатегория: %s\nРиски: %s\nРекомендации: %s",
                                                    bmi, category, healthRisks, recommendations);

                                    resultTextView.setText(resultText);

                                } catch (NumberFormatException e) {
                                    resultTextView.setText("Некорректные данные о весе или росте.");
                                }
                            } else {
                                resultTextView.setText("Данные о весе или росте отсутствуют.");
                            }
                        } else {
                            resultTextView.setText("Пользователь не найден.");
                        }
                    } else {
                        resultTextView.setText("Ошибка при получении данных: " + task.getException());
                    }
                });


    }


}




