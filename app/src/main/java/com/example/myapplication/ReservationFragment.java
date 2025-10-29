package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.data.AssociationType;
import com.example.myapplication.data.Item;
import com.example.myapplication.ui.ItemsViewModel;
import com.example.myapplication.ui.ReservationGroupedAdapter;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ReservationFragment extends Fragment {

    private ItemsViewModel vm;
    private ReservationGroupedAdapter adapter;
    private View emptyView;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reservation, container, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        vm = new ViewModelProvider(requireActivity()).get(ItemsViewModel.class);
        emptyView = v.findViewById(R.id.emptyView);

        RecyclerView rv = v.findViewById(R.id.recyclerReserved);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ReservationGroupedAdapter(new ReservationGroupedAdapter.Listener() {
            @Override public void onItemClick(Item item) {
                Bundle b = new Bundle();
                b.putLong("itemId", item.id);
                NavHostFragment.findNavController(ReservationFragment.this)
                        .navigate(R.id.itemDetailFragment, b);
            }
            @Override public void onCancelReservation(Item item) {
                vm.cancelReservation(item);
                Snackbar.make(v, getString(R.string.reservation_cancelled), Snackbar.LENGTH_SHORT).show();
            }
        });
        rv.setAdapter(adapter);

        vm.reservedItems().observe(getViewLifecycleOwner(), list -> {
            updateEmpty(list);
            adapter.submitRows(buildGroupedRows(list));
        });
    }

    /** Construit la liste [HEADER, ITEM*, HEADER, ITEM*] */
    private List<ReservationGroupedAdapter.Row> buildGroupedRows(List<Item> all) {
        List<ReservationGroupedAdapter.Row> rows = new ArrayList<>();
        if (all == null || all.isEmpty()) return rows;

        // Séparer par association
        List<Item> jeux = new ArrayList<>();
        List<Item> livres = new ArrayList<>();
        for (Item it : all) {
            if (it.association == AssociationType.JEUX_VIDEO) jeux.add(it);
            else if (it.association == AssociationType.LECTURE) livres.add(it);
        }

        // Trier chaque groupe par date décroissante (plus récents en premier)
        Comparator<Item> byDateDesc = (a,b) -> Long.compare(b.dateAddedEpochMs, a.dateAddedEpochMs);
        Collections.sort(jeux, byDateDesc);
        Collections.sort(livres, byDateDesc);

        // Concaténer avec headers si non vides
        if (!jeux.isEmpty()) {
            rows.add(ReservationGroupedAdapter.Row.header(getString(R.string.assoc_jeux_video)));
            for (Item it : jeux) rows.add(ReservationGroupedAdapter.Row.item(it));
        }
        if (!livres.isEmpty()) {
            rows.add(ReservationGroupedAdapter.Row.header(getString(R.string.assoc_lecture)));
            for (Item it : livres) rows.add(ReservationGroupedAdapter.Row.item(it));
        }
        return rows;
    }

    private void updateEmpty(List<Item> list) {
        emptyView.setVisibility((list == null || list.isEmpty()) ? View.VISIBLE : View.GONE);
    }
}
