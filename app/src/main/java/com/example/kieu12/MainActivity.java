package com.example.kieu12;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etPrice, etImageUrl;
    private Button btnAdd, btnLogout;
    private RecyclerView rvProducts;
    private FirebaseAuth auth;

    private final ProductRepository repo = new ProductRepository();
    private ProductAdapter adapter;
    private Product selectedProduct = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();



        etName = findViewById(R.id.etName);
        etPrice = findViewById(R.id.etPrice);
        etImageUrl = findViewById(R.id.etImageUrl);
        btnAdd = findViewById(R.id.btnAdd);
        btnLogout = findViewById(R.id.btnLogout);
        rvProducts = findViewById(R.id.rvProducts);

        adapter = new ProductAdapter(new ArrayList<>(), this::onEdit, this::onDelete);
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        rvProducts.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String imgUrl = etImageUrl.getText().toString();
            double price;

            try {
                price = Double.parseDouble(etPrice.getText().toString());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedProduct != null) {
                selectedProduct.setName(name);
                selectedProduct.setPrice(price);
                selectedProduct.setImageUrl(imgUrl);
                repo.updateProduct(selectedProduct, success -> {
                    if (success) {
                        Toast.makeText(this, "Updated!", Toast.LENGTH_SHORT).show();
                        resetForm();
                        loadData();
                    }
                });
            } else {
                Product product = new Product(name, price, imgUrl);
                repo.addProduct(product, success -> {
                    if (success) {
                        Toast.makeText(this, "Added!", Toast.LENGTH_SHORT).show();
                        resetForm();
                        loadData();
                    }
                });
            }
        });

        btnLogout.setOnClickListener(v -> logout());

        loadData();
    }

    private void logout() {
        auth.signOut();
        Toast.makeText(this, "Đã đăng xuất", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }

    private void onEdit(Product product) {
        selectedProduct = product;
        etName.setText(product.getName());
        etPrice.setText(String.valueOf(product.getPrice()));
        etImageUrl.setText(product.getImageUrl());
        btnAdd.setText("Update");
    }

    private void onDelete(Product product) {
        repo.deleteProduct(product.getId(), success -> {
            if (success) {
                Toast.makeText(this, "Deleted!", Toast.LENGTH_SHORT).show();
                loadData();
            }
        });
    }

    private void loadData() {
        repo.getAllProducts(products -> runOnUiThread(() -> adapter.updateData(products)));
    }

    private void resetForm() {
        etName.setText("");
        etPrice.setText("");
        etImageUrl.setText("");
        selectedProduct = null;
        btnAdd.setText("Add Product");
    }
}