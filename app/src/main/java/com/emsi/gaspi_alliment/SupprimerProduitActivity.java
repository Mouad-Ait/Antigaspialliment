package com.emsi.gaspi_alliment;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class SupprimerProduitActivity extends AppCompatActivity {

    private ListView listViewProduits;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> listeNomsProduits = new ArrayList<>();
    private ArrayList<String> idsProduits = new ArrayList<>();

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_supprimer_produit);

        listViewProduits = findViewById(R.id.listViewProduits);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        chargerProduits();

        listViewProduits.setOnItemClickListener((parent, view, position, id) -> {
            String idProduit = idsProduits.get(position);
            String nomProduit = listeNomsProduits.get(position);

            // Confirmation de suppression
            new AlertDialog.Builder(SupprimerProduitActivity.this)
                    .setTitle("Supprimer produit")
                    .setMessage("Voulez-vous vraiment supprimer \"" + nomProduit + "\" ?")
                    .setPositiveButton("Oui", (dialog, which) -> supprimerProduit(idProduit))
                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }

    private void chargerProduits() {
        String userId = mAuth.getCurrentUser().getUid();
        CollectionReference produitsRef = db.collection("produits");

        produitsRef.whereEqualTo("vendeurId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    listeNomsProduits.clear();
                    idsProduits.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String nomProduit = doc.getString("nom");
                        listeNomsProduits.add(nomProduit);
                        idsProduits.add(doc.getId());
                    }

                    adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listeNomsProduits);
                    listViewProduits.setAdapter(adapter);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Erreur lors du chargement", Toast.LENGTH_SHORT).show());
    }

    private void supprimerProduit(String idProduit) {
        db.collection("produits").document(idProduit)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Produit supprimé", Toast.LENGTH_SHORT).show();
                    chargerProduits(); // Recharger la liste après suppression
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Échec de suppression", Toast.LENGTH_SHORT).show());
    }
}
