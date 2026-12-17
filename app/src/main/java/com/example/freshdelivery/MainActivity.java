package com.example.freshdelivery;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<String> productList;
    private ArrayList<String> allProducts;
    private ArrayAdapter<String> adapter;
    private DatabaseHelper dbHelper;
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        productList = new ArrayList<>();
        allProducts = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, productList);

        ListView listView = findViewById(R.id.productsListView);
        listView.setAdapter(adapter);

        searchInput = findViewById(R.id.searchInput);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadProducts();

        Button cartButton = findViewById(R.id.cartButton);
        cartButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CartActivity.class));
        });

        Button ordersButton = findViewById(R.id.ordersButton);
        ordersButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, OrdersActivity.class));
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            String item = productList.get(position);
            String name = item.substring(0, item.indexOf(" — "));
            String priceStr = item.substring(item.indexOf(" — ") + 3, item.indexOf(" руб."));
            double price = Double.parseDouble(priceStr);

            dbHelper.addToCart(name, price);
            Toast.makeText(this, "Добавлено в корзину: " + name, Toast.LENGTH_SHORT).show();
        });
    }

    private void loadProducts() {
        allProducts.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name, price FROM Products", null);

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                double price = cursor.getDouble(1);
                allProducts.add(name + " — " + price + " руб.");
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        filterProducts(searchInput.getText().toString());
    }

    private void filterProducts(String query) {
        productList.clear();
        if (query.trim().isEmpty()) {
            productList.addAll(allProducts);
        } else {
            String q = query.toLowerCase();
            for (String item : allProducts) {
                if (item.toLowerCase().contains(q)) {
                    productList.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }
}