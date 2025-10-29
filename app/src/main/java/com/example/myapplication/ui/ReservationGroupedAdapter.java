package com.example.myapplication.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.Item;

import java.util.ArrayList;
import java.util.List;

/** Adapter avec 2 types de lignes : HEADER et ITEM */
public class ReservationGroupedAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Listener {
        void onItemClick(Item item);
        void onCancelReservation(Item item);
    }

    public enum Type { HEADER, ITEM }

    /** Élément de liste générique (header ou item) */
    public static class Row {
        public final Type type;
        public final String headerTitle; // si HEADER
        public final Item item;          // si ITEM

        private Row(Type type, String headerTitle, Item item) {
            this.type = type; this.headerTitle = headerTitle; this.item = item;
        }
        public static Row header(String title) { return new Row(Type.HEADER, title, null); }
        public static Row item(Item it) { return new Row(Type.ITEM, null, it); }
    }

    private final Listener listener;
    private final List<Row> rows = new ArrayList<>();

    public ReservationGroupedAdapter(Listener l) { this.listener = l; }

    public void submitRows(List<Row> newRows) {
        rows.clear();
        if (newRows != null) rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @Override public int getItemViewType(int position) {
        return rows.get(position).type == Type.HEADER ? 0 : 1;
    }

    @NonNull @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == 0) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.row_reservation_header, parent, false);
            return new HeaderVH(v);
        } else {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.row_reservation_item, parent, false);
            return new ItemVH(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos) {
        Row r = rows.get(pos);
        if (holder instanceof HeaderVH) {
            ((HeaderVH) holder).title.setText(r.headerTitle);
        } else if (holder instanceof ItemVH) {
            ItemVH h = (ItemVH) holder;
            Item it = r.item;
            Context context = h.itemView.getContext();

            h.title.setText(it.title);
            h.status.setText(context.getString(R.string.item_reserved).toUpperCase());
            h.status.setTextColor(Color.parseColor("#E53935"));
            h.dot.setImageResource(R.drawable.dot_red);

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

            h.itemView.setOnClickListener(v -> listener.onItemClick(it));
            h.cancel.setOnClickListener(v -> listener.onCancelReservation(it));
        }
    }

    @Override public int getItemCount() { return rows.size(); }

    static class HeaderVH extends RecyclerView.ViewHolder {
        TextView title;
        HeaderVH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtHeader);
        }
    }

    static class ItemVH extends RecyclerView.ViewHolder {
        ImageView cover, dot;
        TextView title, status;
        ImageButton cancel;
        ItemVH(@NonNull View itemView) {
            super(itemView);
            cover  = itemView.findViewById(R.id.imgCover);
            dot    = itemView.findViewById(R.id.dotStatus);
            title  = itemView.findViewById(R.id.txtTitle);
            status = itemView.findViewById(R.id.txtStatus);
            cancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}
