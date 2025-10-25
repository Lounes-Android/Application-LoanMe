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

import com.example.myapplication.data.Item;
import com.example.myapplication.ui.ItemsViewModel;
import com.example.myapplication.ui.ReservationAdapter;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class ReservationFragment extends Fragment {

    private ItemsViewModel vm;
    private ReservationAdapter adapter;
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
        adapter = new ReservationAdapter(new ReservationAdapter.Listener() {
            @Override public void onItemClick(Item item) {
                // Ouvrir la page détail
                Bundle b = new Bundle();
                b.putLong("itemId", item.id);
                NavHostFragment.findNavController(ReservationFragment.this)
                        .navigate(R.id.itemDetailFragment, b);
            }
            @Override public void onCancelReservation(Item item) {
                vm.cancelReservation(item);
                Snackbar.make(v, "Réservation annulée", Snackbar.LENGTH_SHORT).show();
            }
        });
        rv.setAdapter(adapter);

        vm.reservedItems().observe(getViewLifecycleOwner(), list -> {
            updateEmpty(list);
            adapter.submitList(list);
        });
    }

    private void updateEmpty(List<Item> list) {
        emptyView.setVisibility((list == null || list.isEmpty()) ? View.VISIBLE : View.GONE);
    }
}
