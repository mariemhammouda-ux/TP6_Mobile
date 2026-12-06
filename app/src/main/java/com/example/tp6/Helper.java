package com.example.tp6;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class Helper extends SQLiteOpenHelper {
    public Helper(@Nullable Context context) {
        super(context, "productManager", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE produit (_id INTEGER PRIMARY KEY, nom TEXT, prix REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS produit");//execSQL pour les requêtes qui ne retournent pas de résultats
        onCreate(db);//appeler la méthode onCreate pour recréer la table
    }
    public boolean insertProduct(Produit p){
        SQLiteDatabase db=this.getWritableDatabase();
        ContentValues cv= new ContentValues();//contentValues(3ème paramétre de la methode insert,il doit avoir les occurences que nous allons inserer dans la table
        cv.put("nom",p.getNom());
        cv.put("prix",p.getPrix());
        long result = db.insert("produit",null,cv);
        db.close();
        return result != -1;

    }
    public boolean updateProduct(Produit p){
        SQLiteDatabase db=this.getWritableDatabase();
        ContentValues cv= new ContentValues();
        cv.put("nom",p.getNom());
        cv.put("prix",p.getPrix());
        //invocation de la méthode update
        int rows = db.update("produit",cv, "_id=?",new String[]{ String.valueOf(p.getId())});
        db.close();
        return rows > 0;

    }
    public boolean deleteProduct(int id){
        //Créer une instance de SQLiteDatabase
        SQLiteDatabase db=this.getWritableDatabase();
        int rows = db.delete("produit", "_id=?",new String[]{String.valueOf(id)} );
        db.close();
        return rows > 0;
    }
    // 1) Retourner tous les enregistrements (rawQuery)
    public Cursor getAllProducts() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM produit", null);
        // on ne ferme pas db ici : le Cursor en a encore besoin
    }

    // 2) Retourner un produit selon son id (query)
    public Produit getOneProduct(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor c = db.query("produit", new String[]{"_id", "nom", "prix"},
                "_id=?", new String[]{String.valueOf(id)}, null, null, null)) {
            if (c.moveToFirst()) {
                return new Produit(c.getInt(0), c.getString(1), c.getDouble(2));
            }
        } finally {
            db.close();
        }
        return null;
    }


}
