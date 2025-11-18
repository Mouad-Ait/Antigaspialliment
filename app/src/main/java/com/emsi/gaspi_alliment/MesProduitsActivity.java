package com.emsi.gaspi_alliment;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class MesProduitsActivity extends AppCompatActivity {

    private RecyclerView recyclerMesProduits;
    private ProduitsAdapter adapter;
    private List<Produit> produitsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_produits);

        recyclerMesProduits = findViewById(R.id.recyclerMesProduits);
        recyclerMesProduits.setLayoutManager(new LinearLayoutManager(this));

        produitsList = new ArrayList<>();
        adapter = new ProduitsAdapter(this, produitsList);
        recyclerMesProduits.setAdapter(adapter);

        chargerProduits();
    }

    private void chargerProduits() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("produits")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    produitsList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Produit p = doc.toObject(Produit.class);
                        if (p != null) {
                            produitsList.add(p);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(MesProduitsActivity.this, "Erreur lors du chargement : " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
