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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JeuxVideoFragment extends Fragment {

    private ItemsViewModel vm;
    private AssociationItemAdapter adapter;
    private final List<Item> cache = new ArrayList<>();
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_association, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        vm = new ViewModelProvider(requireActivity()).get(ItemsViewModel.class);

        ((android.widget.TextView) v.findViewById(R.id.assocTitle)).setText("Jeux Vidéo");
        ((android.widget.ImageView) v.findViewById(R.id.assocIcon)).setImageResource(R.drawable.ic_jeux_video);

        // Cache le bouton filtre pour Jeux Vidéo
        ImageButton btnFilter = v.findViewById(R.id.btnFilter);
        if (btnFilter != null) btnFilter.setVisibility(View.GONE);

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

        vm.itemsFor(AssociationType.JEUX_VIDEO).observe(getViewLifecycleOwner(), items -> {
            cache.clear();
            if (items != null) cache.addAll(items);
            applySearch();
        });

        SearchView sv = v.findViewById(R.id.searchViewAssoc);
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { currentQuery = q; applySearch(); return true; }
            @Override public boolean onQueryTextChange(String q) { currentQuery = q; applySearch(); return true; }
        });
    }

    private void applySearch() {
        String q = TextUtils.isEmpty(currentQuery) ? "" : currentQuery.toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty()) {
            adapter.submitList(new ArrayList<>(cache));
            return;
        }
        List<Item> out = new ArrayList<>();
        for (Item it : cache) {
            String t = it.title == null ? "" : it.title.toLowerCase(Locale.ROOT);
            if (t.contains(q)) out.add(it);
        }
        adapter.submitList(out);
    }
}
