package com.emsi.gaspi_alliment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ModifierProduitActivity extends AppCompatActivity {

    private ListView listViewProduits;
    private ArrayList<String> nomsProduits;
    private ArrayList<String> idsProduits;
    private ArrayAdapter<String> adapter;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modifier_produit);

        listViewProduits = findViewById(R.id.listViewProduits);
        nomsProduits = new ArrayList<>();
        idsProduits = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, nomsProduits);
        listViewProduits.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        chargerProduits();

        listViewProduits.setOnItemClickListener((parent, view, position, id) -> {
            String produitId = idsProduits.get(position);
            afficherBoiteDeDialogueModification(produitId, nomsProduits.get(position));
        });
    }

    private void chargerProduits() {
        String userId = auth.getCurrentUser().getUid();

        db.collection("produits")
                .whereEqualTo("vendeurId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    nomsProduits.clear();
                    idsProduits.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String nom = doc.getString("nom");
                        nomsProduits.add(nom);
                        idsProduits.add(doc.getId());
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
                });
    }

    private void afficherBoiteDeDialogueModification(String produitId, String ancienNom) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifier le nom du produit");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(ancienNom);
        builder.setView(input);

        builder.setPositiveButton("Enregistrer", (dialog, which) -> {
            String nouveauNom = input.getText().toString();
            modifierNomProduit(produitId, nouveauNom);
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void modifierNomProduit(String produitId, String nouveauNom) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("nom", nouveauNom);

        db.collection("produits").document(produitId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Produit modifié", Toast.LENGTH_SHORT).show();
                    chargerProduits();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erreur de modification", Toast.LENGTH_SHORT).show();
                });
    }
}
