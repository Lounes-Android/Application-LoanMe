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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public class LectureFragment extends Fragment {

    private ItemsViewModel vm;
    private AssociationItemAdapter adapter;
    private final List<Item> cache = new ArrayList<>();

    // État du filtre
    private String selectedGenre = null; // null = Tous
    private String currentQuery = "";

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_association, container, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        vm = new ViewModelProvider(requireActivity()).get(ItemsViewModel.class);

        ((android.widget.TextView) v.findViewById(R.id.assocTitle)).setText("Lecture");
        ((android.widget.ImageView) v.findViewById(R.id.assocIcon)).setImageResource(R.drawable.ic_lecture);

        // Couleur du bandeau Lecture
        v.findViewById(R.id.bandeauLayout).setBackgroundColor(android.graphics.Color.parseColor("#F4D9A1"));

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
            applyFilters(); // applique filtre genre + recherche
        });

        // Recherche
        SearchView sv = v.findViewById(R.id.searchViewAssoc);
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { currentQuery = q; applyFilters(); return true; }
            @Override public boolean onQueryTextChange(String q) { currentQuery = q; applyFilters(); return true; }
        });

        // Bouton Filtre
        ImageButton btnFilter = v.findViewById(R.id.btnFilter);
        btnFilter.setVisibility(View.VISIBLE);
        btnFilter.setOnClickListener(view -> showGenrePicker());
    }

    private void showGenrePicker() {
        // Récupère la liste des genres disponibles (distincts, non vides), triés par insertion
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (Item it : cache) {
            if (!TextUtils.isEmpty(it.genre)) set.add(it.genre);
        }
        List<String> genres = new ArrayList<>(set);

        // Construit la liste pour le dialog : "Tous les genres" + genres
        List<String> options = new ArrayList<>();
        options.add("Tous les genres");
        options.addAll(genres);

        // Index sélectionné actuel
        int checked = 0; // Tous
        if (selectedGenre != null) {
            for (int i = 0; i < genres.size(); i++) {
                if (genres.get(i).equalsIgnoreCase(selectedGenre)) {
                    checked = i + 1; // +1 à cause de "Tous les genres"
                    break;
                }
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Filtrer par genre")
                .setSingleChoiceItems(options.toArray(new String[0]), checked, (dialog, which) -> {
                    if (which == 0) {
                        selectedGenre = null; // Tous
                    } else {
                        selectedGenre = genres.get(which - 1);
                    }
                    dialog.dismiss();
                    applyFilters();
                })
                .setNegativeButton("Annuler", (d, w) -> d.dismiss())
                .show();
    }

    private void applyFilters() {
        String q = TextUtils.isEmpty(currentQuery) ? "" : currentQuery.toLowerCase(Locale.ROOT).trim();
        String g = selectedGenre == null ? null : selectedGenre.toLowerCase(Locale.ROOT).trim();

        List<Item> out = new ArrayList<>();
        for (Item it : cache) {
            // filtre genre
            boolean okGenre = (g == null);
            if (!okGenre) {
                String itemGenre = it.genre == null ? "" : it.genre.toLowerCase(Locale.ROOT).trim();
                okGenre = itemGenre.equals(g);
            }

            if (!okGenre) continue;

            // filtre recherche (sur le titre)
            boolean okQuery = q.isEmpty();
            if (!okQuery) {
                String title = it.title == null ? "" : it.title.toLowerCase(Locale.ROOT);
                okQuery = title.contains(q);
            }

            if (okQuery) out.add(it);
        }
        adapter.submitList(out);
    }
}
