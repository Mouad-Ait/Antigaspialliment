package com.emsi.gaspi_alliment;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Trouver l'ImageView pour le logo
        ImageView logo = findViewById(R.id.splash_logo);

        // Charger l'animation fade_out depuis le dossier res/anim
        Animation fadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out);

        // Appliquer l'animation sur le logo
        logo.startAnimation(fadeOut);

        // Utilisation d'un Handler pour afficher le splash screen pendant 2 secondes
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Une fois le délai écoulé, on redirige vers la page d'accueil (MainActivity)
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                finish(); // Ferme l'écran Splash une fois l'activité principale lancée
            }
        }, 2000); // 2000 millisecondes = 2 secondes
    }
}
