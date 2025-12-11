package com.example.symp;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;


import com.google.android.material.bottomsheet.BottomSheetDialog;


public class Symptoms extends AppCompatActivity {


    private String email;
    private ImageView bodyImage;


    private String symptoms = "";

    private Button analyzebutton;


    private static final String API_KEY = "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";
    private static final String API_URL = "https://openrouter.ai/api/v1/chat/completions";

    private final OkHttpClient client = new OkHttpClient();






    RectF headArea = new RectF(240, 0, 440, 260);
    RectF neckArea = new RectF(190, 261, 450, 340);
    RectF bodyArea = new RectF(190, 341, 450, 741);
    RectF rightarmArea = new RectF(30, 341, 189, 941);
    RectF leftarmArea = new RectF(451, 341, 610, 941);
    RectF legsArea = new RectF(190, 742, 600, 1700);

    private void handleTouch(float x, float y) {
        // Получите матрицу преобразования изображения
        Matrix inverse = new Matrix();
        bodyImage.getImageMatrix().invert(inverse);

        float[] touchPoint = new float[] { x, y };
        inverse.mapPoints(touchPoint);

        float imgX = touchPoint[0];
        float imgY = touchPoint[1];


        processPart(imgX, imgY);
    }

    private void processPart(float x, float y) {
        if (headArea.contains(x, y)) {
            showHeadSymptoms();
        } else if (neckArea.contains(x, y)) {
            showNeckSymptoms();
        } else if (bodyArea.contains(x,y)) {
            showBodySymptoms();
        }
        else if (rightarmArea.contains(x,y)) {
            showArmSymptoms();
        }
        else if (leftarmArea.contains(x,y)) {
            showArmSymptoms();
        }
        else if (legsArea.contains(x,y)) {
            showLegsSymptoms();
        }


    }
    private void showLegsSymptoms() {
        // Создаем диалог снизу
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);

        // Загружаем макет для окна
        View view = LayoutInflater.from(this).inflate(R.layout.legs_symptoms, null);

        bottomSheetDialog.setContentView(view);

        bottomSheetDialog.show();

        CheckBox checkbox_tortuosityofveins = view.findViewById(R.id.checkbox_tortuosityofveins);
        CheckBox checkbox_legspain = view.findViewById(R.id.checkbox_legspain);
        CheckBox checkbox_coldfeet = view.findViewById(R.id.checkbox_coldfeet);
        CheckBox checkbox_paininthebuttocks = view.findViewById(R.id.checkbox_paininthebuttocks);
        CheckBox checkbox_jointpain = view.findViewById(R.id.checkbox_jointpain);
        CheckBox checkbox_legsnumbness = view.findViewById(R.id.checkbox_legsnumbness);
        CheckBox checkbox_kneecrunch = view.findViewById(R.id.checkbox_kneecrunch);
        Button addbasesymptoms =view.findViewById(R.id.addbasesymptoms);


        addbasesymptoms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(checkbox_tortuosityofveins.isChecked()){
                    symptoms += "Извилистость вен ";
                }
                if(checkbox_legspain.isChecked()){
                    symptoms += "Боль в ногах ";
                }
                if(checkbox_coldfeet.isChecked()){
                    symptoms += "Холодные ноги ";
                }
                if(checkbox_paininthebuttocks.isChecked()){
                    symptoms += "Боль в бедрах и ягодицах ";
                }
                if(checkbox_jointpain.isChecked()){
                    symptoms += "Боль в суставах ног ";
                }
                if(checkbox_legsnumbness.isChecked()){
                    symptoms += "Онемение ног ";
                }
                if(checkbox_kneecrunch.isChecked()){
                    symptoms += "Хруст в коленном суставе ";
                }


                bottomSheetDialog.dismiss();
            }
        });


    }
    private void showHeadSymptoms() {
        // Создаем диалог снизу
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);

        // Загружаем макет для окна
        View view = LayoutInflater.from(this).inflate(R.layout.head_symptoms, null);

        bottomSheetDialog.setContentView(view);

        bottomSheetDialog.show();

        CheckBox checkbox_memoryloss = view.findViewById(R.id.checkbox_memoryloss);
        CheckBox checkbox_dizziness = view.findViewById(R.id.checkbox_dizziness);
        CheckBox checkbox_throbbingpain = view.findViewById(R.id.checkbox_throbbingpain);
        CheckBox checkbox_naggingpain = view.findViewById(R.id.checkbox_naggingpain);
        CheckBox checkbox_facialdistortion = view.findViewById(R.id.checkbox_facialdistortion);
        CheckBox checkbox_visualfunctions = view.findViewById(R.id.checkbox_visualfunctions);
        Button addbasesymptoms =view.findViewById(R.id.addbasesymptoms);


        addbasesymptoms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(checkbox_memoryloss.isChecked()){
                    symptoms += "Потеря памяти и внимания ";
                }
                if(checkbox_dizziness.isChecked()){
                    symptoms += "Головокружение ";
                }
                if(checkbox_throbbingpain.isChecked()){
                    symptoms += "Пульсирующая головная боль ";
                }
                if(checkbox_naggingpain.isChecked()){
                    symptoms += "Ноющая головная боль ";
                }
                if(checkbox_facialdistortion.isChecked()){
                    symptoms += "Искажение лица ";
                }
                if(checkbox_visualfunctions.isChecked()){
                    symptoms += "Нарушение зрительных функций ";
                }




                bottomSheetDialog.dismiss();
            }
        });


    }
    private void showNeckSymptoms() {
        // Создаем диалог снизу
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);

        // Загружаем макет для окна
        View view = LayoutInflater.from(this).inflate(R.layout.neck_symptoms, null);

        bottomSheetDialog.setContentView(view);

        bottomSheetDialog.show();

        CheckBox checkbox_flexibility = view.findViewById(R.id.checkbox_flexibility);
        CheckBox checkbox_neckpain = view.findViewById(R.id.checkbox_neckpain);
        CheckBox checkbox_neckswelling = view.findViewById(R.id.checkbox_neckswelling);
        CheckBox checkbox_necktension = view.findViewById(R.id.checkbox_necktension);
        CheckBox checkbox_sharppain = view.findViewById(R.id.checkbox_sharppain);
        CheckBox checkbox_necknumbness = view.findViewById(R.id.checkbox_necknumbness);
        Button addbasesymptoms =view.findViewById(R.id.addbasesymptoms);


        addbasesymptoms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(checkbox_flexibility.isChecked()){
                    symptoms += "Малоподвижность шеи ";
                }
                if(checkbox_neckpain.isChecked()){
                    symptoms += "Боль в шее ";
                }
                if(checkbox_neckswelling.isChecked()){
                    symptoms += "Отек шеи ";
                }
                if(checkbox_necktension.isChecked()){
                    symptoms += "Напряжение шеи ";
                }
                if(checkbox_sharppain.isChecked()){
                    symptoms += "Острая боль в шее ";
                }
                if(checkbox_necknumbness.isChecked()){
                    symptoms += "Онемение шеи ";
                }




                bottomSheetDialog.dismiss();
            }
        });


    }
    private void showBodySymptoms() {
        // Создаем диалог снизу
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);

        // Загружаем макет для окна
        View view = LayoutInflater.from(this).inflate(R.layout.body_symptoms, null);

        bottomSheetDialog.setContentView(view);

        bottomSheetDialog.show();

        CheckBox checkbox_spinepain = view.findViewById(R.id.checkbox_spinepain);
        CheckBox checkbox_bloating = view.findViewById(R.id.checkbox_bloating);
        CheckBox checkbox_fatigue = view.findViewById(R.id.checkbox_fatigue);
        CheckBox checkbox_skinrashes = view.findViewById(R.id.checkbox_skinrashes);
        CheckBox checkbox_dyspnea = view.findViewById(R.id.checkbox_dyspnea);
        CheckBox checkbox_diarrhea = view.findViewById(R.id.checkbox_diarrhea);
        Button addbasesymptoms =view.findViewById(R.id.addbasesymptoms);


        addbasesymptoms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(checkbox_spinepain.isChecked()){
                    symptoms += "Боль в спине";
                }
                if(checkbox_bloating.isChecked()){
                    symptoms += "Вздутие живота";
                }
                if(checkbox_fatigue.isChecked()){
                    symptoms += "Утомляемость";
                }
                if(checkbox_skinrashes.isChecked()){
                    symptoms += "Высыпания на коже ";
                }
                if(checkbox_dyspnea.isChecked()){
                    symptoms += "Одышка ";
                }
                if(checkbox_diarrhea.isChecked()){
                    symptoms += "Диарея ";
                }




                bottomSheetDialog.dismiss();
            }
        });


    }

    private void showArmSymptoms() {
        // Создаем диалог снизу
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);

        // Загружаем макет для окна
        View view = LayoutInflater.from(this).inflate(R.layout.arm_symptoms, null);

        bottomSheetDialog.setContentView(view);

        bottomSheetDialog.show();

        CheckBox checkbox_numbness = view.findViewById(R.id.checkbox_numbness);
        CheckBox checkbox_edema = view.findViewById(R.id.checkbox_edema);
        CheckBox checkbox_stiffness = view.findViewById(R.id.checkbox_stiffness);
        CheckBox checkbox_hematoma = view.findViewById(R.id.checkbox_hematoma);
        CheckBox checkbox_deformation = view.findViewById(R.id.checkbox_deformation);
        Button addbasesymptoms =view.findViewById(R.id.addbasesymptoms);


        addbasesymptoms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(checkbox_numbness.isChecked()){
                    symptoms += "Онемение рук ";
                }
                if(checkbox_edema.isChecked()){
                    symptoms += "Отек на руке ";
                }
                if(checkbox_stiffness.isChecked()){
                    symptoms += "Скованность в суставах руки ";
                }
                if(checkbox_hematoma.isChecked()){
                    symptoms += "Гематома на руке ";
                }
                if(checkbox_deformation.isChecked()){
                    symptoms += "Деформация пальцев ";
                }





                bottomSheetDialog.dismiss();
            }
        });


    }

    private void sendRequestToQwen(String symptoms) {
        try {
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", "Пользователь описывает симптомы: " + symptoms + ". Какие возможные заболевания (укажи не больше 3)? К какому врачу обратиться?");

            JSONArray messages = new JSONArray();
            messages.put(message);

            JSONObject jsonBody = new JSONObject();
            jsonBody.put("model", "qwen/qwen3-14b:free");
            jsonBody.put("messages", messages);

            MediaType JSON = MediaType.get("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(jsonBody.toString(), JSON);

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> Toast.makeText(Symptoms.this, "Ошибка запроса: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        runOnUiThread(() -> Toast.makeText(Symptoms.this, "Ошибка сервера: " + response.code(), Toast.LENGTH_LONG).show());
                        return;
                    }

                    String responseBody = response.body().string();
                    try {
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        // Извлекаем текст ответа из поля choices[0].message.content
                        String resultText = jsonResponse
                                .getJSONArray("choices")
                                .getJSONObject(0)
                                .getJSONObject("message")
                                .getString("content");

                        // Переходим на следующую активити с результатом
                        Intent intent = new Intent(Symptoms.this, Analyze_symptoms.class);
                        intent.putExtra("result_text", resultText);
                        intent.putExtra("email", email);
                        runOnUiThread(() -> startActivity(intent));

                    } catch (JSONException e) {
                        runOnUiThread(() -> Toast.makeText(Symptoms.this, "Ошибка парсинга ответа", Toast.LENGTH_LONG).show());
                    }
                }
            });

        } catch (JSONException e) {
            Toast.makeText(this, "Ошибка формирования запроса", Toast.LENGTH_LONG).show();
        }
    }








    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_symptoms);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        email = getIntent().getStringExtra("email");








        analyzebutton = findViewById(R.id.analyzebutton);
        analyzebutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                EditText editText = findViewById(R.id.symptomsedittext);

                if (symptoms.isEmpty()) {

                    symptoms = editText.getText().toString().trim();
                    sendRequestToQwen(symptoms);
                }
                else if(symptoms.isEmpty()==false){
                    sendRequestToQwen(symptoms);
                }
                else {
                    Toast.makeText(Symptoms.this, "Введите симптомы", Toast.LENGTH_SHORT).show();
                    return;
                }


            }
        });











        TextView backbutton = findViewById(R.id.backText);
        backbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Symptoms.this, Mainscreen.class);
                intent.putExtra("email", email);
                startActivity(intent);
            }
        });

        bodyImage = findViewById(R.id.human_front);

        bodyImage.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    float touchX = event.getX();
                    float touchY = event.getY();

                    // Обработка координат
                    handleTouch(touchX, touchY);
                }
                return true;
            }
        });






   }
}