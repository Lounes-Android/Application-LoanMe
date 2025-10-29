package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.data.AssociationType;
import com.example.myapplication.data.Item;
import com.example.myapplication.ui.ItemsViewModel;
import com.google.android.material.button.MaterialButton;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

public class ItemDetailFragment extends Fragment {

    private ItemsViewModel vm;
    private long itemId;

    private ImageView imgCover, dotStatus;
    private TextView txtTitle, txtStatus, txtInfoLabel, txtInfo, txtDescription, txtReservationDate;
    private MaterialButton btnReserve;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_item_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        itemId = requireArguments().getLong("itemId", -1L);

        imgCover = v.findViewById(R.id.imgCover);
        dotStatus = v.findViewById(R.id.dotStatus);
        txtTitle = v.findViewById(R.id.txtTitle);
        txtStatus = v.findViewById(R.id.txtStatus);
        txtInfoLabel = v.findViewById(R.id.txtInfoLabel);
        txtInfo = v.findViewById(R.id.txtInfo);
        txtDescription = v.findViewById(R.id.txtDescription);
        txtReservationDate = v.findViewById(R.id.txtReservationDate);
        btnReserve = v.findViewById(R.id.btnReserve);

        vm = new ViewModelProvider(requireActivity()).get(ItemsViewModel.class);
        vm.item(itemId).observe(getViewLifecycleOwner(), item -> {
            if (item == null) return;

            bind(requireContext(), item);

            btnReserve.setOnClickListener(b -> {
                if (item.available) {
                    showDatePicker(item);
                } else {
                    vm.release(item);
                }
            });
        });
    }

    private void showDatePicker(Item item) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, dayOfMonth);
            vm.reserve(item, selected.getTimeInMillis());
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void bind(Context ctx, Item it) {
        txtTitle.setText(it.title);

        // Statut (texte + pastille + couleur du texte)
        if (it.available) {
            dotStatus.setImageResource(R.drawable.dot_green);
            txtStatus.setText(R.string.item_available);
            txtStatus.setTextColor(0xFF1DBA5B); // vert
            txtReservationDate.setVisibility(View.GONE);
            btnReserve.setText(R.string.item_reservation_button);
        } else {
            dotStatus.setImageResource(R.drawable.dot_red);
            txtStatus.setText(R.string.item_reserved);
            txtStatus.setTextColor(0xFFE53935); // rouge
            txtReservationDate.setVisibility(View.VISIBLE);
            if (it.reservationEndDate != null) {
                Date date = new Date(it.reservationEndDate);
                txtReservationDate.setText(DateFormat.getDateInstance().format(date));
            } else {
                txtReservationDate.setText("--");
            }
            btnReserve.setText(R.string.cancel_reservation);
        }

        // Image: si un drawable portant le nom existe, on l’utilise, sinon placeholder
        if (!TextUtils.isEmpty(it.imageResName)) {
            int resId = ctx.getResources().getIdentifier(it.imageResName, "drawable", ctx.getPackageName());
            if (resId != 0) {
                imgCover.setImageResource(resId);
            } else {
                imgCover.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } else {
            imgCover.setImageResource(R.drawable.ic_launcher_foreground);
        }

        // Label dynamique: plateforme (jeux) ou éditeur (livres)
        if (it.association == AssociationType.JEUX_VIDEO) {
            txtInfoLabel.setText(R.string.item_platform);
        } else {
            txtInfoLabel.setText(R.string.item_editor);
        }
        txtInfo.setText(TextUtils.isEmpty(it.info) ? "-" : it.info);

        // Description
        if (!TextUtils.isEmpty(it.descriptionResName)) {
            int resId = ctx.getResources().getIdentifier(it.descriptionResName, "string", ctx.getPackageName());
            if (resId != 0) {
                txtDescription.setText(resId);
            } else {
                txtDescription.setText("—");
            }
        } else {
            txtDescription.setText("—");
        }
    }
}
