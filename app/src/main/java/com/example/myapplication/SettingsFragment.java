package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsFragment extends Fragment {

    private static final String PREFS = "settings";
    private static final String KEY_THEME_DARK = "theme_dark"; // true=sombre, false=clair
    private static final String KEY_LANG = "lang";             // "fr" ou "en"

    private SwitchMaterial switchTheme;
    private SwitchMaterial switchLang;
    private MaterialButton btnSupport;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);

        switchTheme = v.findViewById(R.id.switchTheme);
        switchLang  = v.findViewById(R.id.switchLang);
        btnSupport  = v.findViewById(R.id.btnSupport);

        SharedPreferences sp = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        // ===== Thème (switch sombre/clair) =====
        boolean isDark = sp.getBoolean(KEY_THEME_DARK, false);
        switchTheme.setChecked(isDark);
        switchTheme.setOnCheckedChangeListener((buttonView, checked) -> {
            sp.edit().putBoolean(KEY_THEME_DARK, checked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        // ===== Langue (switch FR/EN) =====
        String lang = sp.getString(KEY_LANG, "fr");
        switchLang.setChecked("en".equalsIgnoreCase(lang));

        switchLang.setOnCheckedChangeListener((buttonView, checked) -> {
            String newLang = checked ? "en" : "fr";
            if (!newLang.equalsIgnoreCase(sp.getString(KEY_LANG, "fr"))) {
                sp.edit().putString(KEY_LANG, newLang).apply();

                // Méthode moderne pour changer la langue
                LocaleListCompat appLocale = LocaleListCompat.forLanguageTags(newLang);
                AppCompatDelegate.setApplicationLocales(appLocale);
            }
        });

        // ===== Support =====
        btnSupport.setOnClickListener(view ->
                Snackbar.make(view,
                        "Veuillez contacter kenan.kaplan@edu.esiee.fr",
                        Snackbar.LENGTH_LONG).show()
        );
    }
}
