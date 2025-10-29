package com.example.myapplication.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.Item;

import java.util.ArrayList;
import java.util.List;

public class AssociationItemAdapter extends RecyclerView.Adapter<AssociationItemAdapter.VH> {

    public interface Listener {
        void onItemClick(Item item);
        void onToggleAvailability(Item item);
    }

    private final Listener listener;
    private final List<Item> data = new ArrayList<>();

    public AssociationItemAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Item> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_association_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Item it = data.get(pos);
        Context context = h.itemView.getContext();

        h.title.setText(it.title);

        // Statut
        if (it.available) {
            h.dot.setImageResource(R.drawable.dot_green);
            h.status.setText(context.getString(R.string.item_available).toUpperCase());
            h.status.setTextColor(Color.parseColor("#1DBA5B"));
        } else {
            h.dot.setImageResource(R.drawable.dot_red);
            h.status.setText(context.getString(R.string.item_reserved).toUpperCase());
            h.status.setTextColor(Color.parseColor("#E53935"));
        }

        // --- Image (depuis Item.imageResName) ---
        int resId = 0;
        if (it.imageResName != null && !it.imageResName.isEmpty()) {
            resId = h.itemView.getContext().getResources()
                    .getIdentifier(it.imageResName, "drawable",
                            h.itemView.getContext().getPackageName());
        }
        if (resId != 0) {
            h.cover.setImageResource(resId);
        } else {
            h.cover.setImageResource(R.drawable.ic_launcher_foreground);
        }

        // --- Couleur du fond selon le genre ---
        int color = getColorForGenre(it.genre);
        ((CardView) h.itemView).setCardBackgroundColor(color);

        // Clique sur la carte
        h.itemView.setOnClickListener(v -> listener.onItemClick(it));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    private int getColorForGenre(String genre) {
        if (genre == null) return Color.parseColor("#FFFFFF");
        switch (genre.toLowerCase()) {
            case "policier": return Color.parseColor("#FFE0B2");
            case "théâtre": return Color.parseColor("#E1BEE7");
            case "philosophie": return Color.parseColor("#B2DFDB");
            case "jeunesse": return Color.parseColor("#FFF9C4");
            case "science-fiction": return Color.parseColor("#BBDEFB");
            case "romance": return Color.parseColor("#F8BBD0");
            case "fantasy": return Color.parseColor("#D1C4E9");
            default: return Color.parseColor("#F5F5F5");
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView cover, dot;
        TextView title, status;

        VH(@NonNull View itemView) {
            super(itemView);
            cover = itemView.findViewById(R.id.imgCover);
            title = itemView.findViewById(R.id.txtTitle);
            status = itemView.findViewById(R.id.txtStatus);
            dot = itemView.findViewById(R.id.dotStatus);
        }
    }
}
