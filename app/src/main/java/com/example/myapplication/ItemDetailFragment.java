package com.example.myapplication;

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

public class ItemDetailFragment extends Fragment {

    private ItemsViewModel vm;
    private long itemId;

    private ImageView imgCover, dotStatus;
    private TextView txtTitle, txtStatus, txtInfoLabel, txtInfo, txtDescription;
    private MaterialButton btnReserve;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_item_detail, container, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        itemId = requireArguments().getLong("itemId");

        imgCover = v.findViewById(R.id.imgCover);
        dotStatus = v.findViewById(R.id.dotStatus);
        txtTitle = v.findViewById(R.id.txtTitle);
        txtStatus = v.findViewById(R.id.txtStatus);
        txtInfoLabel = v.findViewById(R.id.txtInfoLabel);
        txtInfo = v.findViewById(R.id.txtInfo);
        txtDescription = v.findViewById(R.id.txtDescription);
        btnReserve = v.findViewById(R.id.btnReserve);

        vm = new ViewModelProvider(requireActivity()).get(ItemsViewModel.class);
        vm.item(itemId).observe(getViewLifecycleOwner(), item -> {
            if (item == null) return;
            bind(requireContext(), item);
            btnReserve.setOnClickListener(b -> vm.toggleReservation(item));
        });
    }

    private void bind(Context ctx, Item it) {
        txtTitle.setText(it.title);

        if (it.available) {
            dotStatus.setImageResource(R.drawable.dot_green);
            txtStatus.setText("DISPONIBLE");
        } else {
            dotStatus.setImageResource(R.drawable.dot_red);
            txtStatus.setText("RÉSERVER");
        }

        if (!TextUtils.isEmpty(it.imageResName)) {
            int resId = ctx.getResources().getIdentifier(it.imageResName, "drawable", ctx.getPackageName());
            if (resId != 0) imgCover.setImageResource(resId);
        }

        if (it.association == AssociationType.JEUX_VIDEO) {
            txtInfoLabel.setText("Plateforme:");
        } else {
            txtInfoLabel.setText("Éditeur:");
        }
        txtInfo.setText(TextUtils.isEmpty(it.info) ? "-" : it.info);

        txtDescription.setText(TextUtils.isEmpty(it.description) ? "—" : it.description);
    }
}
