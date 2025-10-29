package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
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

public class JeuxVideoFragment extends Fragment {

    private ItemsViewModel vm;
    private AssociationItemAdapter adapter;
    private final List<Item> cache = new ArrayList<>();

    // État recherche + filtres
    private String currentQuery = "";
    private String selectedPlatform = null;   // PS5 / Xbox / Switch / PS1 | null = toutes
    private String selectedMode = null;       // Solo / Multi / Solo / Multi | null = tous

    // UI
    private ChipGroup chipGroup;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_association, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        vm = new ViewModelProvider(requireActivity()).get(ItemsViewModel.class);

        // --- Personnalisation du bandeau ---
        LinearLayout bandeau = v.findViewById(R.id.bandeauLayout);
        bandeau.setBackgroundColor(Color.parseColor("#A9D9FF"));

        ((android.widget.TextView) v.findViewById(R.id.assocTitle)).setText(R.string.assoc_jeux_video);
        ((android.widget.ImageView) v.findViewById(R.id.assocIcon)).setImageResource(R.drawable.ic_jeux_video);

        chipGroup = v.findViewById(R.id.filterChips);

        // Bouton filtre
        ImageButton btnFilter = v.findViewById(R.id.btnFilter);
        if (btnFilter != null) {
            btnFilter.setVisibility(View.VISIBLE);
            btnFilter.setOnClickListener(view -> showFilterMenu());
        }

        // Liste
        RecyclerView rv = v.findViewById(R.id.recyclerAssoc);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new AssociationItemAdapter(new AssociationItemAdapter.Listener() {
            @Override
            public void onItemClick(Item item) {
                Bundle b = new Bundle();
                b.putLong("itemId", item.id);
                NavHostFragment.findNavController(JeuxVideoFragment.this)
                        .navigate(R.id.itemDetailFragment, b);
            }

            @Override
            public void onToggleAvailability(Item item) {
                item.available = !item.available;
                vm.update(item);
            }
        });
        rv.setAdapter(adapter);

        // Données
        vm.itemsFor(AssociationType.JEUX_VIDEO).observe(getViewLifecycleOwner(), items -> {
            cache.clear();
            if (items != null) cache.addAll(items);
            applyFilters(); // applique recherche + filtres actifs
        });

        // Recherche
        SearchView sv = v.findViewById(R.id.searchViewAssoc);
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { currentQuery = q; applyFilters(); return true; }
            @Override public boolean onQueryTextChange(String q) { currentQuery = q; applyFilters(); return true; }
        });
    }

    // ---- Filtres ----

    private void showFilterMenu() {
        String[] menu = new String[] { getString(R.string.filter_console), getString(R.string.filter_mode), getString(R.string.filter_reset_filters) };
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.filters_title)
                .setItems(menu, (d, which) -> {
                    if (which == 0)      showPlatformPicker();
                    else if (which == 1) showModePicker();
                    else { // reset
                        selectedPlatform = null;
                        selectedMode = null;
                        applyFilters();
                    }
                })
                .show();
    }

    private void showPlatformPicker() {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (Item it : cache) if (!TextUtils.isEmpty(it.info)) set.add(it.info);
        List<String> platforms = new ArrayList<>(set);

        List<String> options = new ArrayList<>();
        options.add(getString(R.string.filter_all_consoles));
        options.addAll(platforms);

        int checked = 0; // "Toutes"
        if (selectedPlatform != null) {
            for (int i = 0; i < platforms.size(); i++) {
                if (platforms.get(i).equalsIgnoreCase(selectedPlatform)) { checked = i + 1; break; }
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.console_title)
                .setSingleChoiceItems(options.toArray(new String[0]), checked, (dialog, which) -> {
                    if (which == 0) selectedPlatform = null;
                    else selectedPlatform = platforms.get(which - 1);
                    dialog.dismiss();
                    applyFilters();
                })
                .setNegativeButton(R.string.cancel, (dd, w) -> dd.dismiss())
                .show();
    }

    private void showModePicker() {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (Item it : cache) if (!TextUtils.isEmpty(it.genre)) set.add(it.genre);
        List<String> modes = new ArrayList<>(set);

        List<String> options = new ArrayList<>();
        options.add(getString(R.string.filter_all_modes));
        options.addAll(modes);

        int checked = 0; // "Tous"
        if (selectedMode != null) {
            for (int i = 0; i < modes.size(); i++) {
                if (modes.get(i).equalsIgnoreCase(selectedMode)) { checked = i + 1; break; }
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.game_mode_title)
                .setSingleChoiceItems(options.toArray(new String[0]), checked, (dialog, which) -> {
                    if (which == 0) selectedMode = null;
                    else selectedMode = modes.get(which - 1);
                    dialog.dismiss();
                    applyFilters();
                })
                .setNegativeButton(R.string.cancel, (dd, w) -> dd.dismiss())
                .show();
    }

    private void applyFilters() {
        String q = TextUtils.isEmpty(currentQuery) ? "" : currentQuery.toLowerCase(Locale.ROOT).trim();
        String p = selectedPlatform == null ? null : selectedPlatform.toLowerCase(Locale.ROOT).trim();
        String m = selectedMode == null ? null : selectedMode.toLowerCase(Locale.ROOT).trim();

        List<Item> out = new ArrayList<>();
        for (Item it : cache) {
            // Filtre console (info)
            boolean okPlatform = (p == null);
            if (!okPlatform) {
                String info = it.info == null ? "" : it.info.toLowerCase(Locale.ROOT).trim();
                okPlatform = info.equals(p);
            }
            if (!okPlatform) continue;

            // Filtre mode (genre = "Solo" / "Multi" / "Solo / Multi")
            boolean okMode = (m == null);
            if (!okMode) {
                String mode = it.genre == null ? "" : it.genre.toLowerCase(Locale.ROOT).trim();
                okMode = mode.equals(m);
            }
            if (!okMode) continue;

            // Filtre recherche sur le titre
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

    // ---- Chips "filtres actifs" ----

    private void updateFilterChips() {
        chipGroup.removeAllViews();

        List<String> chips = new ArrayList<>();
        if (!TextUtils.isEmpty(selectedPlatform)) chips.add(selectedPlatform);
        if (!TextUtils.isEmpty(selectedMode)) chips.add(selectedMode);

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
                // Retire le filtre correspondant
                if (label.equalsIgnoreCase(selectedPlatform)) selectedPlatform = null;
                else if (label.equalsIgnoreCase(selectedMode)) selectedMode = null;
                applyFilters();
            });
            chipGroup.addView(chip);
        }

        // Chip "Tout effacer"
        Chip clear = new Chip(requireContext(), null, com.google.android.material.R.style.Widget_Material3_Chip_Assist_Elevated);
        clear.setText(R.string.filter_reset);
        clear.setCloseIconVisible(false);
        clear.setOnClickListener(v -> {
            selectedPlatform = null;
            selectedMode = null;
            applyFilters();
        });
        chipGroup.addView(clear);
    }
}
