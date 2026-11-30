package com.example.receptbongeszo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.menu.R;
import com.example.menu.Recipe;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.VH> {

    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
    }

    private List<Recipe> items;
    private final OnRecipeClickListener clickListener;

    public RecipeAdapter(List<Recipe> items, OnRecipeClickListener clickListener) {
        this.items = items;
        this.clickListener = clickListener;
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView name;
        TextView meta;

        VH(View v) {
            super(v);
            img = v.findViewById(R.id.imgRecipe);
            name = v.findViewById(R.id.tvName);
            meta = v.findViewById(R.id.tvMeta);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Recipe r = items.get(position);
        h.name.setText(r.getName());
        h.meta.setText(r.getPrepTimeMinutes() + " perc | " + r.getCategory());
        Glide.with(h.img)
                .load(r.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(h.img);

        h.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onRecipeClick(r);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public void update(List<Recipe> newItems) {
        items = newItems;
        notifyDataSetChanged();
    }
}
