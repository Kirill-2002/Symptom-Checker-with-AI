package com.example.symp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class MainActivity extends AppCompatActivity {
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button registerButton;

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

        /*var sp = getSharedPreferences("PC", Context.MODE_PRIVATE);
        if (sp.getString("TY", "-9") != "-9") {
            Intent intent = new Intent(MainActivity.this, welcome.class);
            startActivity(intent);
        } else {
            registerButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, SignUp.class);
                    startActivity(intent);
                }
            });*/
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            emailEditText = findViewById(R.id.emailEditText);
            passwordEditText = findViewById(R.id.passwordEditText);
            loginButton = findViewById(R.id.loginButton);
            registerButton = findViewById(R.id.registerButton);

            /*loginButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    db.collection("users")
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                    if (task.isSuccessful()) {
                                        for (QueryDocumentSnapshot document : task.getResult()) {
                                            if(document.getString("email")==emailEditText.getText().toString()){
                                                if(document.getString("password")==passwordEditText.getText().toString()){
                                                    Intent intent = new Intent(MainActivity.this, welcome.class);
                                                    startActivity(intent);
                                                }
                                            }

                                        }
                                    } else {
                                        Toast.makeText(MainActivity.this, "Данные не совпадают", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                }
            });*/

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inputEmail = emailEditText.getText().toString().trim();
                String inputPassword = passwordEditText.getText().toString().trim();

                if (inputEmail.isEmpty() || inputPassword.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Пожалуйста, введите email и пароль", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Ищем пользователя по email
                db.collection("users")
                        .whereEqualTo("email", inputEmail)
                        .get()
                        .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                            @Override
                            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                if (task.isSuccessful()) {
                                    if (!task.getResult().isEmpty()) {
                                        // Предполагается, что email уникален
                                        DocumentSnapshot document = task.getResult().getDocuments().get(0);
                                        String storedPassword = document.getString("password");

                                        if (storedPassword != null && storedPassword.equals(inputPassword)) {
                                            // Пароли совпали — переходим на другую активити
                                            Intent intent = new Intent(MainActivity.this, Mainscreen.class);
                                            intent.putExtra("email", inputEmail);
                                            startActivity(intent);
                                        } else {
                                            Toast.makeText(MainActivity.this, "Неверный пароль", Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        Toast.makeText(MainActivity.this, "Пользователь не найден", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    Toast.makeText(MainActivity.this, "Ошибка при получении данных", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });





            registerButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, SignUp.class);
                    startActivity(intent);
                }
            });

        }
    }
