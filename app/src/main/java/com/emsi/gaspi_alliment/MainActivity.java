package com.emsi.gaspi_alliment;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Mets ici ton layout (par ex. splash ou autre)

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {
            String uid = user.getUid();

            db.collection("utilisateurs").document(uid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String type = documentSnapshot.getString("typeUtilisateur");

                            if ("vendeur".equals(type)) {
                                // Redirection vers dashboard vendeur
                                Intent intent = new Intent(MainActivity.this, DashboardVendeurActivity.class);
                                startActivity(intent);
                                finish();
                            } else if ("client".equals(type)) {
                                // Redirection vers dashboard client
                                //Intent intent = new Intent(MainActivity.this, DashboardClientActivity.class);
                                //startActivity(intent);
                                //finish();
                            } else {
                                Toast.makeText(this, "Type d'utilisateur non reconnu", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Profil utilisateur introuvable", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Erreur Firestore : " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });

        } else {
            // Utilisateur non connecté, redirection vers login
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }
}
