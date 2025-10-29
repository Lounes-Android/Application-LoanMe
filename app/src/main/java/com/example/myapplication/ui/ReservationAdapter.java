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

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.VH> {

    public interface Listener {
        void onItemClick(Item item);
        void onCancelReservation(Item item);
    }

    private final Listener listener;
    private final List<Item> data = new ArrayList<>();

    public ReservationAdapter(Listener listener) {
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
                .inflate(R.layout.row_reservation_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Item it = data.get(position);
        Context context = h.itemView.getContext();

        h.title.setText(it.title);
        h.status.setText(context.getString(R.string.item_reserved).toUpperCase());
        h.status.setTextColor(Color.parseColor("#E53935"));
        h.dot.setImageResource(R.drawable.dot_red);

        if (it.reservationEndDate != null) {
            Date date = new Date(it.reservationEndDate);
            h.reservationDate.setText(DateFormat.getDateInstance().format(date));
            h.reservationDate.setVisibility(View.VISIBLE);
        } else {
            h.reservationDate.setVisibility(View.GONE);
        }

        h.itemView.setOnClickListener(v -> listener.onItemClick(it));
        h.cancel.setOnClickListener(v -> listener.onCancelReservation(it));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView cover, dot;
        TextView title, status, reservationDate;
        ImageButton cancel;

        VH(@NonNull View itemView) {
            super(itemView);
            cover  = itemView.findViewById(R.id.imgCover);
            dot    = itemView.findViewById(R.id.dotStatus);
            title  = itemView.findViewById(R.id.txtTitle);
            status = itemView.findViewById(R.id.txtStatus);
            reservationDate = itemView.findViewById(R.id.txtReservationDate);
            cancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}
