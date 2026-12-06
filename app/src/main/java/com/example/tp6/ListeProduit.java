package com.example.tp6;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;

import androidx.appcompat.app.AppCompatActivity;

public class ListeProduit extends AppCompatActivity {
    ListView listView;
    Helper h;
    SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_produit);

        listView = findViewById(R.id.listView);
        h = new Helper(this);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // avec un CursorAdapter, "id" = valeur de la colonne _id
                Intent i = new Intent(ListeProduit.this, DetailProduit.class);
                i.putExtra("id", (int) id);
                startActivity(i);
            }
        });
    }

    // onResume : la liste est rafraîchie au retour de DetailProduit
    @Override
    protected void onResume() {
        super.onResume();
        Cursor c = h.getAllProducts();
        String[] from = {"_id", "nom", "prix"};
        int[] to = {R.id.tvId, R.id.tvNom, R.id.tvPrix};
        if (adapter == null) {
            adapter = new SimpleCursorAdapter(this, R.layout.item_produit, c, from, to, 0);
            listView.setAdapter(adapter);
        } else {
            adapter.changeCursor(c);
        }
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) adapter.changeCursor(null);
        if (h != null) h.close();
        super.onDestroy();
    }
}
