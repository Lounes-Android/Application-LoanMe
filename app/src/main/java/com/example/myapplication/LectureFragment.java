package com.example.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.data.AssociationType;
import com.example.myapplication.data.Item;
import com.example.myapplication.ui.AssociationItemAdapter;
import com.example.myapplication.ui.ItemsViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public class LectureFragment extends Fragment {

    private ItemsViewModel vm;
    private AssociationItemAdapter adapter;
    private final List<Item> cache = new ArrayList<>();

    // État recherche + filtre
    private String currentQuery = "";
    private String selectedGenre = null; // null = tous

    // UI
    private ChipGroup chipGroup;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_association, container, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        vm = new ViewModelProvider(requireActivity()).get(ItemsViewModel.class);

        ((android.widget.TextView) v.findViewById(R.id.assocTitle)).setText(R.string.assoc_lecture);
        ((android.widget.ImageView) v.findViewById(R.id.assocIcon)).setImageResource(R.drawable.ic_lecture);

        // Couleur du bandeau Lecture
        v.findViewById(R.id.bandeauLayout).setBackgroundColor(android.graphics.Color.parseColor("#F4D9A1"));

        chipGroup = v.findViewById(R.id.filterChips);

        // Bouton Filtre (visibile en Lecture)
        ImageButton btnFilter = v.findViewById(R.id.btnFilter);
        btnFilter.setVisibility(View.VISIBLE);
        btnFilter.setOnClickListener(view -> showGenrePicker());

        // Recycler
        RecyclerView rv = v.findViewById(R.id.recyclerAssoc);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new AssociationItemAdapter(new AssociationItemAdapter.Listener() {
            @Override public void onItemClick(Item item) {
                Bundle b = new Bundle();
                b.putLong("itemId", item.id);
                NavHostFragment.findNavController(LectureFragment.this)
                        .navigate(R.id.itemDetailFragment, b);
            }

            @Override public void onToggleAvailability(Item item) {
                item.available = !item.available;
                vm.update(item);
            }
        });
        rv.setAdapter(adapter);

        // Données
        vm.itemsFor(AssociationType.LECTURE).observe(getViewLifecycleOwner(), items -> {
            cache.clear();
            if (items != null) cache.addAll(items);
            applyFilters(); // applique recherche + genre
        });

        // Recherche
        SearchView sv = v.findViewById(R.id.searchViewAssoc);
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { currentQuery = q; applyFilters(); return true; }
            @Override public boolean onQueryTextChange(String q) { currentQuery = q; applyFilters(); return true; }
        });
    }

    // ----- Filtre par genre -----

    private void showGenrePicker() {
        // Genres distincts disponibles (dans l'ordre d'apparition)
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (Item it : cache) if (!TextUtils.isEmpty(it.genre)) set.add(it.genre);
        List<String> genres = new ArrayList<>(set);

        // Options du dialogue
        List<String> options = new ArrayList<>();
        options.add(getString(R.string.filter_all_genres));
        options.addAll(genres);

        // Index coché
        int checked = 0; // "Tous"
        if (selectedGenre != null) {
            for (int i = 0; i < genres.size(); i++) {
                if (genres.get(i).equalsIgnoreCase(selectedGenre)) { checked = i + 1; break; }
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.filter_genre)
                .setSingleChoiceItems(options.toArray(new String[0]), checked, (dialog, which) -> {
                    if (which == 0) selectedGenre = null;
                    else selectedGenre = genres.get(which - 1);
                    dialog.dismiss();
                    applyFilters();
                })
                .setNegativeButton(R.string.cancel, (d, w) -> d.dismiss())
                .show();
    }

    private void applyFilters() {
        String q = TextUtils.isEmpty(currentQuery) ? "" : currentQuery.toLowerCase(Locale.ROOT).trim();
        String g = selectedGenre == null ? null : selectedGenre.toLowerCase(Locale.ROOT).trim();

        List<Item> out = new ArrayList<>();
        for (Item it : cache) {
            // Filtre genre
            boolean okGenre = (g == null);
            if (!okGenre) {
                String itemGenre = it.genre == null ? "" : it.genre.toLowerCase(Locale.ROOT).trim();
                okGenre = itemGenre.equals(g);
            }
            if (!okGenre) continue;

            // Filtre recherche (titre)
            boolean okQuery = q.isEmpty();
            if (!okQuery) {
                String title = it.title == null ? "" : it.title.toLowerCase(Locale.ROOT);
                okQuery = title.contains(q);
            }
            if (okQuery) out.add(it);
        }

        adapter.submitList(out);
        updateFilterChips();
    }

    // ----- Chips (résumé des filtres) -----

    private void updateFilterChips() {
        chipGroup.removeAllViews();

        List<String> chips = new ArrayList<>();
        if (!TextUtils.isEmpty(selectedGenre)) chips.add(selectedGenre);

        if (chips.isEmpty()) {
            chipGroup.setVisibility(View.GONE);
            return;
        }
        chipGroup.setVisibility(View.VISIBLE);

        for (String label : chips) {
            Chip chip = new Chip(requireContext(), null, com.google.android.material.R.style.Widget_Material3_Chip_Assist_Elevated);
            chip.setText(label);
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(v -> {
                selectedGenre = null;
                applyFilters();
            });
            chipGroup.addView(chip);
        }

        // Chip "Tout effacer"
        Chip clear = new Chip(requireContext(), null, com.google.android.material.R.style.Widget_Material3_Chip_Assist_Elevated);
        clear.setText(R.string.filter_reset);
        clear.setCloseIconVisible(false);
        clear.setOnClickListener(v -> {
            selectedGenre = null;
            currentQuery = "";
            applyFilters();
        });
        chipGroup.addView(clear);
    }
}
