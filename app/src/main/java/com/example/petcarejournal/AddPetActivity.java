package com.example.petcarejournal;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddPetActivity extends AppCompatActivity {

    private EditText etPetName, etPetTask, etPetDate;
    private Button btnSavePet;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet);

        etPetName = findViewById(R.id.etPetName);
        etPetTask = findViewById(R.id.etPetTask);
        etPetDate = findViewById(R.id.etPetDate);
        btnSavePet = findViewById(R.id.btnSavePet);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnSavePet.setOnClickListener(v -> savePet());
    }

    private void savePet() {
        String name = etPetName.getText().toString().trim();
        String task = etPetTask.getText().toString().trim();
        String date = etPetDate.getText().toString().trim();

        if (name.isEmpty() || task.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Fill all fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        Map<String, Object> pet = new HashMap<>();
        pet.put("name", name);
        pet.put("task", task);
        pet.put("date", date);

        db.collection("users")
                .document(userId)
                .collection("pets")
                .add(pet)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Pet added successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
