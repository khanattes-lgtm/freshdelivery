package com.example.freshdelivery;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class CartActivity extends AppCompatActivity {

    private ArrayList<String> cartItems = new ArrayList<>();
    private ArrayList<String> cartNames = new ArrayList<>();
    private CartAdapter adapter;
    private DatabaseHelper dbHelper;
    private TextView totalText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        dbHelper = new DatabaseHelper(this);
        ListView listView = findViewById(R.id.cartListView);
        totalText = findViewById(R.id.totalText);
        Button checkoutButton = findViewById(R.id.checkoutButton);

        adapter = new CartAdapter();
        listView.setAdapter(adapter);

        checkoutButton.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Корзина пуста", Toast.LENGTH_SHORT).show();
                return;
            }

            double total = 0;
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT price, quantity FROM Cart", null);
            if (cursor.moveToFirst()) {
                do {
                    total += cursor.getDouble(0) * cursor.getInt(1);
                } while (cursor.moveToNext());
            }
            cursor.close();
            db.close();

            final double finalTotal = total;

            Toast.makeText(this, "Заказ в обработке...", Toast.LENGTH_SHORT).show();
            checkoutButton.postDelayed(() -> {
                dbHelper.createOrder("г. Краснодар, ул. Ленина, 10", finalTotal);
                Toast.makeText(this, "Заказ оформлен!", Toast.LENGTH_SHORT).show();
                dbHelper.clearCart();
                loadCart();
            }, 2000);
        });

        loadCart();
    }

    private void loadCart() {
        cartItems.clear();
        cartNames.clear();
        double total = 0;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT product_name, price, quantity FROM Cart", null);

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                double price = cursor.getDouble(1);
                int qty = cursor.getInt(2);
                cartNames.add(name);
                cartItems.add(name + " x" + qty + " — " + (price * qty) + " руб.");
                total += price * qty;
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        totalText.setText("Итого: " + total + " руб.");
        adapter.notifyDataSetChanged();
    }

    private class CartAdapter extends ArrayAdapter<String> {
        CartAdapter() {
            super(CartActivity.this, android.R.layout.simple_list_item_1, cartItems);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            android.widget.LinearLayout row = new android.widget.LinearLayout(CartActivity.this);
            row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            row.setPadding(16, 16, 16, 16);

            TextView text = new TextView(CartActivity.this);
            text.setText(cartItems.get(position));
            text.setTextSize(16);
            text.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

            Button deleteBtn = new Button(CartActivity.this);
            deleteBtn.setText("X");
            deleteBtn.setTextColor(Color.WHITE);
            deleteBtn.setBackgroundColor(Color.RED);
            deleteBtn.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            deleteBtn.setOnClickListener(v -> {
                String name = cartNames.get(position);
                dbHelper.removeFromCart(name);
                loadCart();
                Toast.makeText(CartActivity.this, "Удалено: " + name, Toast.LENGTH_SHORT).show();
            });

            row.addView(text);
            row.addView(deleteBtn);
            return row;
        }
    }
}