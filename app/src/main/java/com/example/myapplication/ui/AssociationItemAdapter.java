package com.example.myapplication.ui;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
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
        void onMoreClick(Item item, View anchor);
        void onToggleAvailability(Item item); // si tu veux un toggle plus tard
    }

    private final Listener listener;
    private final List<Item> data = new ArrayList<>();
    // Palette pastel (cycle)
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
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_association_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Item it = data.get(pos);

        // Jaquette : si plus tard tu as des URLs, on mettra Glide/Picasso. Ici drawable par défaut.
        h.title.setText(it.title);

        // Pastille + texte selon disponibilité
        if (it.available) {
            h.dot.setImageResource(R.drawable.dot_green);
            h.status.setText("DISPONIBLE");
            h.status.setTextColor(Color.parseColor("#1DBA5B"));
        } else {
            h.dot.setImageResource(R.drawable.dot_red);
            h.status.setText("RÉSERVER");
            h.status.setTextColor(Color.parseColor("#E53935"));
        }

        // Couleur de fond pastel
        int color = Color.parseColor(pastel[pos % pastel.length]);
        ((CardView) h.itemView).setCardBackgroundColor(color);

        // Clicks
        h.itemView.setOnClickListener(v -> listener.onItemClick(it));
        h.more.setOnClickListener(v -> listener.onMoreClick(it, h.more));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView cover, dot;
        TextView title, status;
        ImageButton more;

        VH(@NonNull View itemView) {
            super(itemView);
            cover  = itemView.findViewById(R.id.imgCover);
            title  = itemView.findViewById(R.id.txtTitle);
            status = itemView.findViewById(R.id.txtStatus);
            dot    = itemView.findViewById(R.id.dotStatus);
            more   = itemView.findViewById(R.id.btnMore);
        }
    }
}
