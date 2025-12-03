package com.example.petcarejournal;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class DashboardActivity extends AppCompatActivity {

    private TextView txtGreeting;
    private Button btnAddPet;
    private ImageView btnLogout;
    private ListView listViewPets;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private ArrayList<PetModel> petList;
    private PetAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        txtGreeting = findViewById(R.id.txtGreeting);
        btnAddPet = findViewById(R.id.btnAddPet);
        btnLogout = findViewById(R.id.btnLogout);
        listViewPets = findViewById(R.id.listViewPets);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        petList = new ArrayList<>();
        adapter = new PetAdapter(this, petList);
        listViewPets.setAdapter(adapter);


        if (auth.getCurrentUser() != null) {
            txtGreeting.setText("Welcome, " + auth.getCurrentUser().getEmail());
        }


        btnAddPet.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, AddPetActivity.class))
        );


        btnLogout.setOnClickListener(v -> logoutUser());


        listViewPets.setOnItemClickListener((parent, view, position, id) -> {
            PetModel pet = petList.get(position);
            Intent editIntent = new Intent(DashboardActivity.this, EditPetActivity.class);
            editIntent.putExtra("petId", pet.getId());
            editIntent.putExtra("petName", pet.getName());
            editIntent.putExtra("petTask", pet.getTask());
            editIntent.putExtra("petDate", pet.getDate());
            startActivity(editIntent);
        });

        loadPets();
    }

    private void logoutUser() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();

        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPets();
    }

    private void loadPets() {
        petList.clear();

        String userId = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(userId)
                .collection("pets")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            PetModel pet = doc.toObject(PetModel.class);
                            pet.setId(doc.getId());
                            petList.add(pet);
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(DashboardActivity.this, "Failed to load pets", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
