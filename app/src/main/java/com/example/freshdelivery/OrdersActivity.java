package com.example.freshdelivery;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class OrdersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        ListView listView = findViewById(R.id.ordersListView);
        ArrayList<String> orders = new ArrayList<>();

        Cursor cursor = dbHelper.getOrders();
        if (cursor.moveToFirst()) {
            do {
                orders.add("Заказ #" + cursor.getInt(0) + " — " + cursor.getString(1)
                        + " — " + cursor.getDouble(2) + " руб. — " + cursor.getString(3));
            } while (cursor.moveToNext());
        }
        cursor.close();

        listView.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, orders));
    }
}