package com.example.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class LectureFragment extends Fragment {

    private ItemsViewModel vm;
    private AssociationItemAdapter adapter;
    private final List<Item> cache = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_association, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        vm = new ViewModelProvider(requireActivity()).get(ItemsViewModel.class);

        ((android.widget.TextView) v.findViewById(R.id.assocTitle)).setText("Lecture");
        ((android.widget.ImageView) v.findViewById(R.id.assocIcon)).setImageResource(R.drawable.ic_lecture);

        // Couleur du bandeau Lecture (assure-toi que fragment_association.xml a android:id="@+id/bandeauLayout")
        v.findViewById(R.id.bandeauLayout)
                .setBackgroundColor(android.graphics.Color.parseColor("#F4D9A1"));

        RecyclerView rv = v.findViewById(R.id.recyclerAssoc);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new AssociationItemAdapter(new AssociationItemAdapter.Listener() {
            @Override
            public void onItemClick(Item item) {
                // 👉 Navigation vers la page détail avec l'id de l'item
                Bundle b = new Bundle();
                b.putLong("itemId", item.id);
                NavHostFragment.findNavController(LectureFragment.this)
                        .navigate(R.id.itemDetailFragment, b);
            }

            @Override
            public void onToggleAvailability(Item item) {
                item.available = !item.available;
                vm.update(item);
            }
        });
        rv.setAdapter(adapter);

        vm.itemsFor(AssociationType.LECTURE).observe(getViewLifecycleOwner(), items -> {
            cache.clear();
            if (items != null) cache.addAll(items);
            adapter.submitList(cache);
        });

        SearchView sv = v.findViewById(R.id.searchViewAssoc);
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { filter(q); return true; }
            @Override public boolean onQueryTextChange(String q) { filter(q); return true; }
            void filter(String q) {
                if (TextUtils.isEmpty(q)) { adapter.submitList(new ArrayList<>(cache)); return; }
                String p = q.toLowerCase().trim();
                List<Item> out = new ArrayList<>();
                for (Item it : cache) {
                    if (it.title != null && it.title.toLowerCase().contains(p)) out.add(it);
                }
                adapter.submitList(out);
            }
        });
    }
}
