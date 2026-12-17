package com.example.freshdelivery;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "FreshDelivery.db", null, 3);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE Users (id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT, email TEXT, password_hash TEXT, role TEXT)");
        db.execSQL("CREATE TABLE Categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT)");
        db.execSQL("CREATE TABLE Products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, description TEXT, price REAL, image_url TEXT, category_id INTEGER)");
        db.execSQL("CREATE TABLE Orders (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, order_date TEXT, address TEXT, total_sum REAL, status TEXT)");
        db.execSQL("CREATE TABLE Order_Items (order_id INTEGER, product_id INTEGER, quantity INTEGER, PRIMARY KEY (order_id, product_id))");
        db.execSQL("CREATE TABLE Cart (id INTEGER PRIMARY KEY AUTOINCREMENT, product_name TEXT, price REAL, quantity INTEGER DEFAULT 1)");

        db.execSQL("INSERT INTO Users (full_name, email, password_hash, role) VALUES ('Тестовый Клиент', 'test@mail.ru', '1234', 'client')");
        db.execSQL("INSERT INTO Users (full_name, email, password_hash, role) VALUES ('Администратор', 'admin@mail.ru', 'admin123', 'admin')");

        db.execSQL("INSERT INTO Products (name, description, price) VALUES ('Молоко 2.5%', 'Пастеризованное', 80.0)");
        db.execSQL("INSERT INTO Products (name, description, price) VALUES ('Хлеб Бородинский', 'Свежий', 45.0)");
        db.execSQL("INSERT INTO Products (name, description, price) VALUES ('Яблоки красные', 'Сочные', 120.0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Users");
        db.execSQL("DROP TABLE IF EXISTS Categories");
        db.execSQL("DROP TABLE IF EXISTS Products");
        db.execSQL("DROP TABLE IF EXISTS Orders");
        db.execSQL("DROP TABLE IF EXISTS Order_Items");
        db.execSQL("DROP TABLE IF EXISTS Cart");
        onCreate(db);
    }

    public void addToCart(String name, double price) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT quantity FROM Cart WHERE product_name = ?", new String[]{name});
        if (cursor.moveToFirst()) {
            int qty = cursor.getInt(0) + 1;
            ContentValues values = new ContentValues();
            values.put("quantity", qty);
            db.update("Cart", values, "product_name = ?", new String[]{name});
        } else {
            ContentValues values = new ContentValues();
            values.put("product_name", name);
            values.put("price", price);
            values.put("quantity", 1);
            db.insert("Cart", null, values);
        }
        cursor.close();
        db.close();
    }

    public void removeFromCart(String name) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("Cart", "product_name = ?", new String[]{name});
        db.close();
    }

    public void clearCart() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("Cart", null, null);
        db.close();
    }

    public void addProduct(String name, double price) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("price", price);
        db.insert("Products", null, values);
        db.close();
    }

    public void deleteProduct(String name) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("Products", "name = ?", new String[]{name});
        db.close();
    }

    public void createOrder(String address, double total) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", 1);
        values.put("order_date", String.valueOf(System.currentTimeMillis()));
        values.put("address", address);
        values.put("total_sum", total);
        values.put("status", "В обработке");
        db.insert("Orders", null, values);
        db.close();
    }

    public void updateOrderStatus(int orderId, String status) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", status);
        db.update("Orders", values, "id = ?", new String[]{String.valueOf(orderId)});
        db.close();
    }

    public Cursor getOrders() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT id, address, total_sum, status FROM Orders", null);
    }
}