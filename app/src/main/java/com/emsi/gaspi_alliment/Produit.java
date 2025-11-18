package com.emsi.gaspi_alliment;

public class Produit {
    private String nom;
    private String prix;
    private String quantite;
    private String dateExpiration;
    private String imageUrl;

    public Produit() {
        // Constructeur vide requis par Firebase
    }

    public Produit(String nom, String prix, String quantite, String dateExpiration, String imageUrl) {
        this.nom = nom;
        this.prix = prix;
        this.quantite = quantite;
        this.dateExpiration = dateExpiration;
        this.imageUrl = imageUrl;
    }

    public String getNom() { return nom; }
    public String getPrix() { return prix; }
    public String getQuantite() { return quantite; }
    public String getDateExpiration() { return dateExpiration; }
    public String getImageUrl() { return imageUrl; }
}
