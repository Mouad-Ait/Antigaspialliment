package com.emsi.gaspi_alliment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseUser currentUser;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private StorageReference storageReference;

    private ImageView imageViewProfile;
    private TextView textViewName, textViewEmail, textViewUserType;
    private EditText editTextName, editTextEmail;
    private Button buttonChangePhoto, buttonEditProfile, buttonLogout;

    private boolean isEditing = false;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Rediriger si aucun utilisateur connecté
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // Initialisation Firebase
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();

        // Initialisation des vues
        imageViewProfile = findViewById(R.id.imageViewProfile);
        textViewName = findViewById(R.id.textViewName);
        textViewEmail = findViewById(R.id.textViewEmail);
        textViewUserType = findViewById(R.id.textViewUserType);
        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        buttonChangePhoto = findViewById(R.id.buttonChangePhoto);
        buttonEditProfile = findViewById(R.id.buttonEditProfile);
        buttonLogout = findViewById(R.id.buttonLogout);

        // Charger les données de l'utilisateur
        loadUserProfile();

        // Actions
        buttonChangePhoto.setOnClickListener(v -> openFileChooser());
        buttonEditProfile.setOnClickListener(v -> toggleEditProfile());
        buttonLogout.setOnClickListener(v -> logout());
    }

    private void loadUserProfile() {
        DocumentReference userRef = db.collection("users").document(currentUser.getUid());
        userRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    String name = document.getString("name");
                    String email = document.getString("email");
                    String userType = document.getString("userType");
                    String profileImageUrl = document.getString("profileImageUrl");

                    textViewName.setText(name);
                    textViewEmail.setText(email);
                    textViewUserType.setText(userType);

                    editTextName.setText(name);
                    editTextEmail.setText(email);

                    if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                        Picasso.get().load(profileImageUrl).into(imageViewProfile);
                    }
                }
            }
        });
    }

    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            imageViewProfile.setImageURI(imageUri);
            uploadProfileImage();
        }
    }

    private void uploadProfileImage() {
        if (imageUri != null) {
            StorageReference fileReference = storageReference.child("profile_images/" + currentUser.getUid() + ".jpg");

            fileReference.putFile(imageUri).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    fileReference.getDownloadUrl().addOnCompleteListener(urlTask -> {
                        if (urlTask.isSuccessful()) {
                            String imageUrl = urlTask.getResult().toString();
                            updateProfileImageUrl(imageUrl);
                        }
                    });
                } else {
                    Toast.makeText(ProfileActivity.this, "Erreur lors du téléchargement de l'image", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateProfileImageUrl(String imageUrl) {
        DocumentReference userRef = db.collection("users").document(currentUser.getUid());
        Map<String, Object> updates = new HashMap<>();
        updates.put("profileImageUrl", imageUrl);
        userRef.update(updates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(ProfileActivity.this, "Photo de profil mise à jour", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(ProfileActivity.this, "Erreur lors de la mise à jour", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleEditProfile() {
        if (isEditing) {
            saveProfileChanges();
        } else {
            enableEditing();
        }
    }

    private void enableEditing() {
        isEditing = true;
        editTextName.setVisibility(View.VISIBLE);
        editTextEmail.setVisibility(View.VISIBLE);
        buttonEditProfile.setText("Sauvegarder les modifications");
    }

    private void disableEditing() {
        isEditing = false;
        editTextName.setVisibility(View.GONE);
        editTextEmail.setVisibility(View.GONE);
        buttonEditProfile.setText("Modifier le profil");
    }

    private void saveProfileChanges() {
        String newName = editTextName.getText().toString().trim();
        String newEmail = editTextEmail.getText().toString().trim();

        if (newName.isEmpty() || newEmail.isEmpty()) {
            Toast.makeText(this, "Tous les champs doivent être remplis", Toast.LENGTH_SHORT).show();
            return;
        }

        DocumentReference userRef = db.collection("users").document(currentUser.getUid());
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", newName);

        currentUser.updateEmail(newEmail).addOnCompleteListener(authTask -> {
            if (authTask.isSuccessful()) {
                updates.put("email", newEmail);
                userRef.update(updates).addOnCompleteListener(firestoreTask -> {
                    if (firestoreTask.isSuccessful()) {
                        textViewName.setText(newName);
                        textViewEmail.setText(newEmail);
                        Toast.makeText(ProfileActivity.this, "Profil mis à jour", Toast.LENGTH_SHORT).show();
                        disableEditing();
                    } else {
                        Toast.makeText(ProfileActivity.this, "Erreur Firestore", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(ProfileActivity.this, "Erreur Auth: " + authTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
        finish();
    }
}
