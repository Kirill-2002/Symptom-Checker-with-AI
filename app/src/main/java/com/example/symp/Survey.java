package com.example.symp;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Survey extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_survey);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String email = getIntent().getStringExtra("email");
        EditText age = findViewById(R.id.ageEditText);
        EditText height = findViewById(R.id.heightEditText);
        EditText weight = findViewById(R.id.weightEditText);
        RadioButton habits = findViewById(R.id.rb_no);
        RadioButton alcohol = findViewById(R.id.rb_alcohol);
        RadioButton nicotine = findViewById(R.id.rb_nicotine);
        RadioGroup gender = findViewById(R.id.radioGroupGender);
        RadioButton low = findViewById(R.id.low);
        RadioButton medium = findViewById(R.id.medium);
        RadioButton high = findViewById(R.id.high);


        FirebaseFirestore db = FirebaseFirestore.getInstance();




        Button nextbutton = findViewById(R.id.nextButton);
        nextbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String Age = age.getText().toString();
                String Height = height.getText().toString();
                String Weight = weight.getText().toString();
                String Habits = " ";
                String Alcohol= " ";
                String Nicotine= " ";
                String Low= " ";
                String Medium= " ";
                String High= " ";

                int selectedGenderId = gender.getCheckedRadioButtonId();
                RadioButton selectedGenderButton = findViewById(selectedGenderId);
                String Gender = selectedGenderButton.getText().toString();

                if(habits.isChecked()){
                    Habits = "No";
                    Alcohol ="No";
                    Nicotine = "No";
                } else if (alcohol.isChecked()) {
                    if(nicotine.isChecked()){
                        Habits = "Yes";
                        Alcohol ="Yes";
                        Nicotine = "Yes";
                    }
                    else {
                        Habits = "Yes";
                        Alcohol ="Yes";
                        Nicotine = "No";
                    }
                } else if (nicotine.isChecked()) {
                    if(alcohol.isChecked()){
                        Habits = "Yes";
                        Alcohol ="Yes";
                        Nicotine = "Yes";
                    }
                    else {
                        Habits = "Yes";
                        Alcohol ="No";
                        Nicotine = "Yes";
                    }

                }
                else {
                    Toast.makeText(Survey.this, "Пожалуйста, заполните все поля корректно", Toast.LENGTH_SHORT).show();
                }


                if(low.isChecked()){
                    Low="Yes";
                    Medium="No";
                    High = "No";
                } else if (medium.isChecked()) {
                    Low="No";
                    Medium="Yes";
                    High = "No";
                } else if (high.isChecked()) {
                    Low="No";
                    Medium="No";
                    High = "Yes";
                }
                else{
                    Toast.makeText(Survey.this, "Пожалуйста, заполните все поля корректно", Toast.LENGTH_SHORT).show();
                }

                Map<String, Object> userdata = new HashMap<>();
                userdata.put("Age", Age);
                userdata.put("Alcohol", Alcohol);
                userdata.put("Gender", Gender);
                userdata.put("Habits", Habits);
                userdata.put("Height", Height);
                userdata.put("High", High);
                userdata.put("Low", Low);
                userdata.put("Medium", Medium);
                userdata.put("Nicotine", Nicotine);
                userdata.put("Weight", Weight);
                userdata.put("email", email);

                db.collection("userdata")
                        .add(userdata)
                        .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                            @Override
                            public void onSuccess(DocumentReference documentReference) {
                                Log.d(TAG, "DocumentSnapshot added with ID: " + documentReference.getId());
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Log.w(TAG, "Error adding document", e);
                            }
                        });
                Intent intent = new Intent(Survey.this, Mainscreen.class);
                intent.putExtra("email", email);
                startActivity(intent);





            }
        });
    }
}