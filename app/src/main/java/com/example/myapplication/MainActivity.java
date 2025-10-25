package com.example.myapplication;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // ✅ Ajoute cette ligne ici — avant tout :
        com.example.myapplication.util.LocaleHelper.applySavedLocale(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- Etape 1: Définir la Toolbar ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // --- Etape 2: Configurer la Navigation ---
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        NavController navController = navHostFragment.getNavController();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);

        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.homeFragment, R.id.reservationFragment, R.id.settingsFragment)
                .build();

        // On connecte la Toolbar et la Navigation
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(bottomNavigationView, navController);

        // --- Etape 3: Gérer la resélection d'un onglet ---
        bottomNavigationView.setOnItemReselectedListener(item -> {
            // Si l'onglet resélectionné est Home, on remonte en haut de la pile de cet onglet.
            if (item.getItemId() == R.id.homeFragment) {
                navController.popBackStack(R.id.homeFragment, false);
            }
            // On peut ajouter le même comportement pour les autres onglets si besoin
            // else if (item.getItemId() == R.id.reservationFragment) { ... }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        NavController navController = navHostFragment.getNavController();
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
