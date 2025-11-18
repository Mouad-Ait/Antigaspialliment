package com.emsi.gaspi_alliment;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AjouterProduitActivity extends AppCompatActivity {

    private EditText editNom, editPrix, editQuantite, editDateExpiration;
    private ImageView imageProduit;
    private Button btnPublier;
    private Uri imageUri;
    private DatePickerDialog datePickerDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajouter_produit);

        editNom = findViewById(R.id.editNom);
        editPrix = findViewById(R.id.editPrix);
        editQuantite = findViewById(R.id.editQuantite);
        editDateExpiration = findViewById(R.id.editDateExpiration);
        imageProduit = findViewById(R.id.imageProduit);
        btnPublier = findViewById(R.id.btnPublier);

        editDateExpiration.setOnClickListener(v -> showDatePicker());
        imageProduit.setOnClickListener(v -> openGallery());
        btnPublier.setOnClickListener(v -> publierProduit());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String date = dayOfMonth + "/" + (month + 1) + "/" + year;
                    editDateExpiration.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, 1001);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == Activity.RESULT_OK && data != null) {
            imageUri = data.getData();
            imageProduit.setImageURI(imageUri);
        }
    }

    private void publierProduit() {
        String nom = editNom.getText().toString().trim();
        String prix = editPrix.getText().toString().trim();
        String quantite = editQuantite.getText().toString().trim();
        String expiration = editDateExpiration.getText().toString().trim();

        if (nom.isEmpty() || prix.isEmpty() || quantite.isEmpty() || expiration.isEmpty() || imageUri == null) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔥 Ici tu pourras ajouter l’envoi vers Firestore + Firebase Storage
        Toast.makeText(this, "Produit publié avec succès (à implémenter avec Firebase)", Toast.LENGTH_SHORT).show();
    }
}
