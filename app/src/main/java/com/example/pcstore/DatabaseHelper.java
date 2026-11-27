package com.example.pcstore;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "pcstore.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE products (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "price INTEGER NOT NULL, " +
                "quantity INTEGER NOT NULL)");

        insertProduct(db, "RTX 4060", "Видеокарта", 185000, 8);
        insertProduct(db, "RTX 4070", "Видеокарта", 320000, 5);
        insertProduct(db, "Intel Core i5-12400F", "Процессор", 65000, 12);
        insertProduct(db, "AMD Ryzen 5 5600", "Процессор", 59000, 10);
        insertProduct(db, "Kingston 16GB DDR4", "Жедел жад", 18000, 20);
        insertProduct(db, "Samsung SSD 1TB", "SSD", 42000, 15);
        insertProduct(db, "ASUS TUF Gaming F16", "Ноутбук", 520000, 4);
        insertProduct(db, "MSI B550", "Аналық тақша", 75000, 7);
        insertProduct(db, "Corsair 650W", "Қуат көзі", 38000, 9);
        insertProduct(db, "AOC 144Hz", "Монитор", 95000, 6);
    }

    private void insertProduct(SQLiteDatabase db,
                               String name,
                               String category,
                               int price,
                               int quantity) {

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("category", category);
        values.put("price", price);
        values.put("quantity", quantity);

        db.insert("products", null, values);
    }

    public boolean addProduct(String name,
                              String category,
                              int price,
                              int quantity) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("category", category);
        values.put("price", price);
        values.put("quantity", quantity);

        return db.insert("products", null, values) != -1;
    }

    public Cursor getAllProducts() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM products ORDER BY _id DESC",
                null
        );
    }

    public Cursor searchProducts(String text) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM products WHERE name LIKE ? OR category LIKE ?",
                new String[]{"%" + text + "%", "%" + text + "%"}
        );
    }

    public boolean updateProduct(int id,
                                 String name,
                                 String category,
                                 int price,
                                 int quantity) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("category", category);
        values.put("price", price);
        values.put("quantity", quantity);

        return db.update(
                "products",
                values,
                "_id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    public boolean deleteProduct(int id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                "products",
                "_id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS products");
        onCreate(db);
    }
}