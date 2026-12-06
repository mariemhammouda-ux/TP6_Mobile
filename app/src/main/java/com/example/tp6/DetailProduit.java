package com.example.tp6;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.database.sqlite.SQLiteException;

import androidx.appcompat.app.AppCompatActivity;

public class DetailProduit extends AppCompatActivity {
    EditText etNom, etPrix;
    Button btnMod, btnSupp;
    Helper h;
    int id;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_produit);
        etNom = findViewById(R.id.etNom);
        etPrix = findViewById(R.id.etPrix);
        btnMod = findViewById(R.id.btnMod);
        btnSupp = findViewById(R.id.btnSupp);
        h = new Helper(this);
        id = getIntent().getIntExtra("id", -1);
        if (id < 0) {
            Toast.makeText(this, "Produit introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        Produit p = h.getOneProduct(id);
        if (p != null) {
            etNom.setText(p.getNom());
            etPrix.setText(String.valueOf(p.getPrix()));
        } else {
            Toast.makeText(this, "Produit introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        btnMod.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String productName = etNom.getText().toString().trim();
                String priceText = etPrix.getText().toString().trim().replace(',', '.');
                if (productName.isEmpty()) {
                    Toast.makeText(DetailProduit.this, "Le nom est obligatoire", Toast.LENGTH_SHORT).show();
                    return;
                }
                double productPrice;
                try {
                    if (priceText.isEmpty()) throw new NumberFormatException();
                    productPrice = Double.parseDouble(priceText);
                    if (!Double.isFinite(productPrice) || productPrice < 0) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    Toast.makeText(DetailProduit.this, "Saisissez un prix numérique positif ou nul", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    if (!h.updateProduct(new Produit(id, productName, productPrice))) {
                        Toast.makeText(DetailProduit.this, "Produit introuvable ou non modifié", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (SQLiteException e) {
                    Toast.makeText(DetailProduit.this, "Erreur lors de la modification", Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(DetailProduit.this, "Produit modifié", Toast.LENGTH_SHORT).show();
                finish(); // retour à la liste (rafraîchie dans onResume)
            }
        });
        btnSupp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    if (!h.deleteProduct(id)) {
                        Toast.makeText(DetailProduit.this, "Produit introuvable", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (SQLiteException e) {
                    Toast.makeText(DetailProduit.this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(DetailProduit.this, "Produit supprimé", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
    @Override
    protected void onDestroy() {
        if (h != null) h.close();
        super.onDestroy();
    }
}
