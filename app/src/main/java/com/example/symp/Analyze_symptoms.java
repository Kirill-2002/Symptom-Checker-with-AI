package com.example.symp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Analyze_symptoms extends AppCompatActivity {


    private String email;
    private TextView back;

    private TextView resultTextView;






    private void addOrUpdateDiagnos(String email, String diagnos) {
        // Use email as document ID for easy update
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference docRef = db.collection("userdiagnos").document(email);

        Map<String, Object> data = new HashMap<>();
        data.put("email", email);
        data.put("diagnos", diagnos);

        // SetOptions.merge() will update existing fields or create new document if not exists
        docRef.set(data, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(Analyze_symptoms.this, "Diagnos saved successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Analyze_symptoms.this, "Error saving diagnos: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_analyze_symptoms);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String resultText = getIntent().getStringExtra("result_text");
        email = getIntent().getStringExtra("email");
        String cleanedText = resultText.replace("#", "").replace("*", "");

        if (!resultText.isEmpty()) {
            addOrUpdateDiagnos(email, cleanedText);
        }
        Button nextbutton = findViewById(R.id.nextButton);
        nextbutton.setOnClickListener(v -> {

            Intent intent = new Intent(Analyze_symptoms.this, Maps.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });


        resultTextView=findViewById(R.id.textViewResult);

        if (resultText != null) {
            resultTextView.setText(cleanedText);
        } else {
            resultTextView.setText("Нет данных для отображения");
        }










        back = findViewById(R.id.backText);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Analyze_symptoms.this, Mainscreen.class);
                intent.putExtra("email", email);
                startActivity(intent);
            }
        });


    }
}