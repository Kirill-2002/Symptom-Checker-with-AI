package com.example.symp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

public class Diagnos extends AppCompatActivity {
    private String email;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_diagnos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView backtext = findViewById(R.id.backText);
        backtext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Diagnos.this, Mainscreen.class);
                intent.putExtra("email", email);
                startActivity(intent);
            }
        });

        email = getIntent().getStringExtra("email");
        FirebaseFirestore db = FirebaseFirestore.getInstance();


        TextView textViewResult = findViewById(R.id.textViewResult);

        db.collection("userdiagnos").document(email)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String diagnos = documentSnapshot.getString("diagnos");
                        if (diagnos != null) {
                            textViewResult.setText(diagnos);
                        } else {
                            textViewResult.setText("Вы пока не выбрали симптомов");
                        }
                    } else {
                        textViewResult.setText("Нет диагноза для текущего пользователя\n Для начала выберите симптомы");
                    }
                });






    }
}