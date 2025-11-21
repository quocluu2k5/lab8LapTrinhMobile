package com.example.kieu12;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import java.util.function.Consumer;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private List<Product> list;
    private final Consumer<Product> onEdit;
    private final Consumer<Product> onDelete;

    public ProductAdapter(List<Product> list, Consumer<Product> onEdit, Consumer<Product> onDelete) {
        this.list = list;
        this.onEdit = onEdit;
        this.onDelete = onDelete;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice;
        ImageView imgProduct;
        Button btnEdit, btnDelete;

        public ViewHolder(View view) {
            super(view);
            tvName = view.findViewById(R.id.tvName);
            tvPrice = view.findViewById(R.id.tvPrice);
            imgProduct = view.findViewById(R.id.imgProduct);
            btnEdit = view.findViewById(R.id.btnEdit);
            btnDelete = view.findViewById(R.id.btnDelete);
        }
    }

    @NonNull
    @Override
    public ProductAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product p = list.get(position);
        holder.tvName.setText(p.getName());
        holder.tvPrice.setText(p.getPrice() + " $");

        // ✅ Load ảnh bằng Glide
        Glide.with(holder.itemView.getContext())
                .load(p.getImageUrl()) // p.getImageUrl() trả về link ảnh
                .into(holder.imgProduct);

        holder.btnEdit.setOnClickListener(v -> onEdit.accept(p));
        holder.btnDelete.setOnClickListener(v -> onDelete.accept(p));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void updateData(List<Product> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }
}
