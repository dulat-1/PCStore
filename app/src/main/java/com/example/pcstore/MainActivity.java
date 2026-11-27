package com.example.pcstore;

import android.os.Bundle;
import android.database.Cursor;
import android.app.AlertDialog;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private GridView productGrid;
    private EditText searchInput;
    private TextView productCount;

    private final ArrayList<Product> products = new ArrayList<>();
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    androidx.core.graphics.Insets bars =
                            insets.getInsets(
                                    WindowInsetsCompat.Type.systemBars());

                    int p = (int) (16 * getResources()
                            .getDisplayMetrics().density);

                    v.setPadding(
                            p + bars.left,
                            p + bars.top,
                            p + bars.right,
                            p + bars.bottom
                    );

                    return insets;
                });

        db = new DatabaseHelper(this);

        productGrid = findViewById(R.id.productGrid);
        searchInput = findViewById(R.id.searchInput);
        productCount = findViewById(R.id.productCount);

        Button addButton = findViewById(R.id.addButton);

        adapter = new ProductAdapter(this, products);
        productGrid.setAdapter(adapter);

        loadProducts("");

        addButton.setOnClickListener(v ->
                showProductDialog(null));

        productGrid.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Product product = products.get(position);
                    showOptions(product);
                });

        searchInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start,
                    int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start,
                    int before, int count) {

                loadProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadProducts(String search) {

        products.clear();

        Cursor cursor;

        if (search.trim().isEmpty()) {
            cursor = db.getAllProducts();
        } else {
            cursor = db.searchProducts(search);
        }

        while (cursor.moveToNext()) {

            products.add(new Product(
                    cursor.getInt(cursor.getColumnIndexOrThrow("_id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("category")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("price")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("quantity"))
            ));
        }

        cursor.close();

        adapter.notifyDataSetChanged();

        productCount.setText(
                "Тауарлар каталогы • " + products.size()
        );
    }

    private void showOptions(Product product) {

        String[] options = {
                "Өзгерту",
                "Өшіру"
        };

        new AlertDialog.Builder(this)
                .setTitle(product.name)
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        showProductDialog(product);
                    } else {
                        deleteProduct(product);
                    }
                })
                .setNegativeButton("Жабу", null)
                .show();
    }

    private void showProductDialog(Product product) {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        EditText name = new EditText(this);
        name.setHint("Тауар атауы");

        EditText category = new EditText(this);
        category.setHint("Категория");

        EditText price = new EditText(this);
        price.setHint("Бағасы");
        price.setInputType(2);

        EditText quantity = new EditText(this);
        quantity.setHint("Саны");
        quantity.setInputType(2);

        layout.addView(name);
        layout.addView(category);
        layout.addView(price);
        layout.addView(quantity);

        if (product != null) {

            name.setText(product.name);
            category.setText(product.category);
            price.setText(String.valueOf(product.price));
            quantity.setText(String.valueOf(product.quantity));
        }

        AlertDialog dialog = new AlertDialog.Builder(this)

                .setTitle(product == null
                        ? "Жаңа тауар қосу"
                        : "Тауарды өзгерту")

                .setView(layout)
                .setPositiveButton("Сақтау", null)
                .setNegativeButton("Бас тарту", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String n = name.getText().toString().trim();
                    String c = category.getText().toString().trim();

                    if (n.isEmpty() || c.isEmpty()
                            || price.getText().toString().isEmpty()
                            || quantity.getText().toString().isEmpty()) {

                        Toast.makeText(this,
                                "Барлық өрісті толтырыңыз!",
                                Toast.LENGTH_SHORT).show();

                        return;
                    }

                    try {

                        int p = Integer.parseInt(
                                price.getText().toString());

                        int q = Integer.parseInt(
                                quantity.getText().toString());

                        if (p < 0 || q < 0) {
                            throw new NumberFormatException();
                        }

                        boolean success;

                        if (product == null) {

                            success = db.addProduct(n, c, p, q);

                        } else {

                            success = db.updateProduct(
                                    product.id, n, c, p, q);
                        }

                        if (success) {

                            Toast.makeText(this,
                                    "Сәтті сақталды!",
                                    Toast.LENGTH_SHORT).show();

                            loadProducts(
                                    searchInput.getText().toString());

                            dialog.dismiss();

                        } else {

                            Toast.makeText(this,
                                    "Сақтау кезінде қате шықты",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (NumberFormatException e) {

                        Toast.makeText(this,
                                "Баға мен санды дұрыс енгізіңіз!",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteProduct(Product product) {

        new AlertDialog.Builder(this)

                .setTitle("Тауарды өшіру")

                .setMessage(product.name
                        + " тауарын өшіргіңіз келе ме?")

                .setPositiveButton("Өшіру", (dialog, which) -> {

                    if (db.deleteProduct(product.id)) {

                        loadProducts(
                                searchInput.getText().toString());

                        Toast.makeText(this,
                                "Тауар өшірілді!",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this,
                                "Өшіру кезінде қате шықты",
                                Toast.LENGTH_SHORT).show();
                    }
                })

                .setNegativeButton("Бас тарту", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (db != null) {
            db.close();
        }
    }
}