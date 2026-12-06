package com.example.tp6;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    EditText nom,prix;
    Button b;
    Helper h;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        h = new Helper(this);
        nom= findViewById(R.id.nom);
        prix= findViewById(R.id.prix);
        b= findViewById(R.id.add);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String productName = nom.getText().toString().trim();
                String priceText = prix.getText().toString().trim().replace(',', '.');
                if (productName.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Le nom est obligatoire", Toast.LENGTH_SHORT).show();
                    return;
                }
                double productPrice;
                try {
                    if (priceText.isEmpty()) throw new NumberFormatException();
                    productPrice = Double.parseDouble(priceText);
                    if (!Double.isFinite(productPrice) || productPrice < 0) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    Toast.makeText(MainActivity.this, "Saisissez un prix numérique positif ou nul", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    if (!h.insertProduct(new Produit(productName, productPrice))) {
                        Toast.makeText(MainActivity.this, "Impossible d'enregistrer le produit", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } catch (android.database.sqlite.SQLiteException e) {
                    Toast.makeText(MainActivity.this, "Erreur lors de l'enregistrement du produit", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent i=new Intent(MainActivity.this, ListeProduit.class);
                startActivity(i);
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (h != null) h.close();
        super.onDestroy();
    }
}
