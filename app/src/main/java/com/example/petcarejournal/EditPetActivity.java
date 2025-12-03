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

public class EditPetActivity extends AppCompatActivity {

    private EditText etPetName, etPetTask, etPetDate;
    private Button btnUpdate, btnDelete;

    private FirebaseFirestore db;
    private String petId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pet);

        etPetName = findViewById(R.id.etEditPetName);
        etPetTask = findViewById(R.id.etEditPetTask);
        etPetDate = findViewById(R.id.etEditPetDate);
        btnUpdate = findViewById(R.id.btnUpdatePet);
        btnDelete = findViewById(R.id.btnDeletePet);

        db = FirebaseFirestore.getInstance();

        // get data from intent
        petId = getIntent().getStringExtra("petId");
        etPetName.setText(getIntent().getStringExtra("petName"));
        etPetTask.setText(getIntent().getStringExtra("petTask"));
        etPetDate.setText(getIntent().getStringExtra("petDate"));

        btnUpdate.setOnClickListener(v -> updatePet());
        btnDelete.setOnClickListener(v -> deletePet());
    }

    private void updatePet() {
        String name = etPetName.getText().toString().trim();
        String task = etPetTask.getText().toString().trim();
        String date = etPetDate.getText().toString().trim();

        if (name.isEmpty() || task.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Fill all fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("task", task);
        updates.put("date", date);

        db.collection("users")
                .document(userId)
                .collection("pets")
                .document(petId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Pet updated!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void deletePet() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("pets")
                .document(petId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Pet deleted!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
