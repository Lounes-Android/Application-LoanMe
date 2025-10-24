package com.example.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private SearchView searchView;
    private CardView cardJeuxVideo, cardLecture;
    private TextView emptyView;

    private static String normalizeQuery(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return n.toLowerCase().trim();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        final NavController nav = NavHostFragment.findNavController(this);

        // Bind UI
        searchView    = view.findViewById(R.id.searchView);
        cardJeuxVideo = view.findViewById(R.id.cardJeuxVideo);
        cardLecture   = view.findViewById(R.id.cardLecture);
        emptyView     = view.findViewById(R.id.emptyView); // Initialisation corrigée

        // Clics cartes -> navigation
        cardJeuxVideo.setOnClickListener(v ->
                nav.navigate(R.id.action_homeFragment_to_jeuxVideoFragment));
        cardLecture.setOnClickListener(v ->
                nav.navigate(R.id.action_homeFragment_to_lectureFragment));

        // Recherche sur les assos
        final List<CardView> cards = new ArrayList<>();
        cards.add(cardJeuxVideo);
        cards.add(cardLecture);

        // Important: Utiliser les tags des CardViews pour la recherche
        cardJeuxVideo.setTag("Jeux Vidéo");
        cardLecture.setTag("Lecture");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) {
                applyFilter(cards, query);
                return true;
            }
            @Override public boolean onQueryTextChange(String newText) {
                applyFilter(cards, newText);
                return true;
            }
        });
        // Appliquer le filtre initial (tout afficher)
        applyFilter(cards, "");
    }

    private void applyFilter(List<CardView> cards, String query) {
        String q = normalizeQuery(query);
        int visibleCount = 0;

        for (CardView c : cards) {
            // Le tag doit être une chaîne de caractères non nulle
            String name = c.getTag() != null ? c.getTag().toString() : "";
            boolean match = TextUtils.isEmpty(q) || normalizeQuery(name).contains(q);
            c.setVisibility(match ? View.VISIBLE : View.GONE);
            if (match) visibleCount++;
        }
        
        // S'assurer que emptyView n'est pas null avant de l'utiliser
        if (emptyView != null) {
            emptyView.setVisibility(visibleCount == 0 ? View.VISIBLE : View.GONE);
        }
    }
}
