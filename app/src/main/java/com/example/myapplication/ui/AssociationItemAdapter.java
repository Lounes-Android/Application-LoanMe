package com.example.myapplication.ui;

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
    private final String[] pastel = new String[] { "#D8CCFF", "#F7DEB5", "#AEEFD1", "#FFD6E7", "#CDEBFF" };

    public AssociationItemAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Item> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_association_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Item it = data.get(pos);

        h.title.setText(it.title);

        // Statut
        if (it.available) {
            h.dot.setImageResource(R.drawable.dot_green);
            h.status.setText("DISPONIBLE");
            h.status.setTextColor(Color.parseColor("#1DBA5B"));
        } else {
            h.dot.setImageResource(R.drawable.dot_red);
            h.status.setText("RÉSERVER");
            h.status.setTextColor(Color.parseColor("#E53935"));
        }

        // Couleur carte
        int color = Color.parseColor(pastel[pos % pastel.length]);
        ((CardView) h.itemView).setCardBackgroundColor(color);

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
            // fallback si nom introuvable ou non défini
            h.cover.setImageResource(R.drawable.ic_launcher_foreground);
        }

        // 👉 Toute la carte est cliquable (ripple via android:foreground dans le XML)
        h.itemView.setOnClickListener(v -> listener.onItemClick(it));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView cover, dot;
        TextView title, status;

        VH(@NonNull View itemView) {
            super(itemView);
            cover  = itemView.findViewById(R.id.imgCover);
            title  = itemView.findViewById(R.id.txtTitle);
            status = itemView.findViewById(R.id.txtStatus);
            dot    = itemView.findViewById(R.id.dotStatus);
        }
    }
}
