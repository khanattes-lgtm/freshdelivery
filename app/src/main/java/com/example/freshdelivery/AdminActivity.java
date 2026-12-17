package com.example.freshdelivery;

import android.app.AlertDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class AdminActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ArrayList<String> productList = new ArrayList<>();
    private ArrayList<String> orderList = new ArrayList<>();
    private ArrayList<String> userList = new ArrayList<>();
    private ArrayList<Integer> orderIds = new ArrayList<>();
    private ArrayAdapter<String> productAdapter;
    private ArrayAdapter<String> orderAdapter;
    private ArrayAdapter<String> userAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        dbHelper = new DatabaseHelper(this);

        EditText productName = findViewById(R.id.adminProductName);
        EditText productPrice = findViewById(R.id.adminProductPrice);
        Button addProductBtn = findViewById(R.id.adminAddProductBtn);
        ListView productListView = findViewById(R.id.adminProductsListView);

        productAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, productList);
        productListView.setAdapter(productAdapter);

        addProductBtn.setOnClickListener(v -> {
            String name = productName.getText().toString().trim();
            String priceStr = productPrice.getText().toString().trim();
            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Заполните поля", Toast.LENGTH_SHORT).show();
                return;
            }
            dbHelper.addProduct(name, Double.parseDouble(priceStr));
            productName.setText("");
            productPrice.setText("");
            loadProducts();
            Toast.makeText(this, "Товар добавлен", Toast.LENGTH_SHORT).show();
        });

        productListView.setOnItemLongClickListener((parent, view, position, id) -> {
            String item = productList.get(position);
            String name = item.substring(0, item.indexOf(" — "));
            dbHelper.deleteProduct(name);
            loadProducts();
            Toast.makeText(this, "Удалено: " + name, Toast.LENGTH_SHORT).show();
            return true;
        });


        ListView orderListView = findViewById(R.id.adminOrdersListView);
        orderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, orderList);
        orderListView.setAdapter(orderAdapter);

        orderListView.setOnItemClickListener((parent, view, position, id) -> {
            int orderId = orderIds.get(position);
            showStatusDialog(orderId);
        });

        ListView userListView = findViewById(R.id.adminUsersListView);
        userAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, userList);
        userListView.setAdapter(userAdapter);

        loadProducts();
        loadOrders();
        loadUsers();
    }

    private void showStatusDialog(int orderId) {
        final String[] statuses = {"В обработке", "Собирается", "В пути", "Доставлен"};
        new AlertDialog.Builder(this)
                .setTitle("Выберите статус заказа #" + orderId)
                .setItems(statuses, (dialog, which) -> {
                    dbHelper.updateOrderStatus(orderId, statuses[which]);
                    loadOrders();
                    Toast.makeText(this, "Статус: " + statuses[which], Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void loadProducts() {
        productList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name, price FROM Products", null);
        if (cursor.moveToFirst()) {
            do {
                productList.add(cursor.getString(0) + " — " + cursor.getDouble(1) + " руб.");
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        productAdapter.notifyDataSetChanged();
    }

    private void loadOrders() {
        orderList.clear();
        orderIds.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, address, total_sum, status FROM Orders", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                orderIds.add(id);
                orderList.add("Заказ #" + id + " — " + cursor.getString(1)
                        + " — " + cursor.getDouble(2) + " руб. — " + cursor.getString(3));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        orderAdapter.notifyDataSetChanged();
    }

    private void loadUsers() {
        userList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT full_name, email, role FROM Users", null);
        if (cursor.moveToFirst()) {
            do {
                userList.add(cursor.getString(0) + " — " + cursor.getString(1) + " (" + cursor.getString(2) + ")");
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        userAdapter.notifyDataSetChanged();
    }
}