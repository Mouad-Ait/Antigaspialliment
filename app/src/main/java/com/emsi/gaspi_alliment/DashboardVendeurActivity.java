package com.emsi.gaspi_alliment;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;

public class DashboardVendeurActivity extends AppCompatActivity {

    private CardView cardAddProduit, cardDeleteProduit, cardEditProduit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_vendeur);

        // Initialisation des CardViews
        cardAddProduit = findViewById(R.id.cardAddProduit);
        cardDeleteProduit = findViewById(R.id.cardDeleteProduit);
        cardEditProduit = findViewById(R.id.cardEditProduit);

        // Actions sur les CardViews
        cardAddProduit.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardVendeurActivity.this, AjouterProduitActivity.class);
            startActivity(intent);
        });

        cardDeleteProduit.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardVendeurActivity.this, SupprimerProduitActivity.class);
            startActivity(intent);
        });

        cardEditProduit.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardVendeurActivity.this, ModifierProduitActivity.class);
            startActivity(intent);
        });

        // Initialisation du BottomNavigationView
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_home); // page actuelle

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                // On reste sur cette page
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(DashboardVendeurActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void chargerDonneesAchats() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("achats")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalProduitsAchetes = 0;
                    for (var documentSnapshot : queryDocumentSnapshots) {
                        Long quantite = documentSnapshot.getLong("quantite");
                        if (quantite != null) {
                            totalProduitsAchetes += quantite;
                        }
                    }
                    Toast.makeText(this, "Total produits achetés : " + totalProduitsAchetes, Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erreur lors du chargement des données", Toast.LENGTH_SHORT).show();
                });
    }
}
