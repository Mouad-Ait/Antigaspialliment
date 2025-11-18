package com.emsi.gaspi_alliment;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;

import java.time.Instant;
import java.util.List;

public class ProduitsAdapter extends RecyclerView.Adapter<ProduitsAdapter.ProduitViewHolder> {

    private Context context;
    private List<Produit> produits;

    public ProduitsAdapter(Context context, List<Produit> produits) {
        this.context = context;
        this.produits = produits;
    }

    @NonNull
    @Override
    public ProduitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_produit, parent, false);
        return new ProduitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProduitViewHolder holder, int position) {
        Produit produit = produits.get(position);
        holder.txtNom.setText(produit.getNom());
        holder.txtPrix.setText("Prix: " + produit.getPrix() + " DH");
        holder.txtQuantite.setText("Quantité: " + produit.getQuantite());
        holder.txtExpiration.setText("Expire le: " + produit.getDateExpiration());


        Glide.with(context).load(produit.getImageUrl()).into(holder.imgProduit);
    }

    @Override
    public int getItemCount() {
        return produits.size();
    }

    static class ProduitViewHolder extends RecyclerView.ViewHolder {
        TextView txtNom, txtPrix, txtQuantite, txtExpiration;
        ImageView imgProduit;

        public ProduitViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNom = itemView.findViewById(R.id.txtNom);
            txtPrix = itemView.findViewById(R.id.txtPrix);
            txtQuantite = itemView.findViewById(R.id.txtQuantite);
            txtExpiration = itemView.findViewById(R.id.txtExpiration);
            imgProduit = itemView.findViewById(R.id.imgProduit);
        }
    }
}
