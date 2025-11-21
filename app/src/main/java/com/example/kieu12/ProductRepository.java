package com.example.kieu12;

import androidx.annotation.NonNull;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ProductRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void addProduct(Product product, Consumer<Boolean> callback) {
        String id = db.collection("products").document().getId();
        product.setId(id);
        db.collection("products").document(id)
                .set(product)
                .addOnSuccessListener(unused -> callback.accept(true))
                .addOnFailureListener(e -> callback.accept(false));
    }

    public void getAllProducts(Consumer<List<Product>> callback) {
        db.collection("products")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Product p = doc.toObject(Product.class);
                        list.add(p);
                    }
                    callback.accept(list);
                });
    }

    public void updateProduct(Product product, Consumer<Boolean> callback) {
        if (product.getId() == null) {
            callback.accept(false);
            return;
        }
        db.collection("products").document(product.getId())
                .set(product)
                .addOnSuccessListener(unused -> callback.accept(true))
                .addOnFailureListener(e -> callback.accept(false));
    }

    public void deleteProduct(String id, Consumer<Boolean> callback) {
        db.collection("products").document(id)
                .delete()
                .addOnSuccessListener(unused -> callback.accept(true))
                .addOnFailureListener(e -> callback.accept(false));
    }
}