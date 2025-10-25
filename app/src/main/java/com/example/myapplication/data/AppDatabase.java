package com.example.myapplication.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.Executors;

@Database(entities = {Item.class}, version = 8, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract ItemDao itemDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase get(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "assos.db"
                            )
                            .fallbackToDestructiveMigration()
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                                    super.onOpen(db);
                                    Executors.newSingleThreadExecutor().execute(() -> {
                                        SharedPreferences sp = context.getSharedPreferences("db_seed_prefs", Context.MODE_PRIVATE);
                                        boolean seeded = sp.getBoolean("seeded_v8", false);

                                        ItemDao dao = AppDatabase.get(context).itemDao();
                                        int count = dao.count();

                                        if (!seeded && count == 0) {
                                            seed(context);
                                            sp.edit().putBoolean("seeded_v8", true).apply();
                                        }
                                    });
                                }

                                private void seed(Context ctx) {
                                    ItemDao dao = AppDatabase.get(ctx).itemDao();
                                    long now = System.currentTimeMillis();

                                    // =========================
                                    // 🎮 JEUX VIDÉO
                                    // =========================
                                    dao.insert(new Item("ELDEN RING PS5", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_elden_ring", "PS5",
                                            "Action-RPG épique dans l’univers de FromSoftware.",
                                            "Solo"));
                                    dao.insert(new Item("GTA V PS5", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_gta_v", "PS5",
                                            "Jeu d’action en monde ouvert développé par Rockstar Games.",
                                            "Solo / Multi"));
                                    dao.insert(new Item("FF VII PS1", false, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_ff7", "PS1",
                                            "JRPG culte de Square (1997).",
                                            "Solo"));

                                    // Nouvelles consoles
                                    dao.insert(new Item("Xbox Series X", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_xbox_console", "Xbox",
                                            "Console de jeu Microsoft Xbox Series X.",
                                            null));
                                    dao.insert(new Item("PlayStation 5", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_ps5_console", "PS5",
                                            "Console de jeu Sony PlayStation 5.",
                                            null));

                                    dao.insert(new Item("Halo Infinite", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_halo", "Xbox",
                                            "FPS iconique de la licence Halo, mode solo et multi.",
                                            "Solo / Multi"));
                                    dao.insert(new Item("Call of Duty: Black Ops 7", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_bo7", "PS5",
                                            "FPS nerveux avec campagnes et modes multijoueurs.",
                                            "Solo / Multi"));
                                    dao.insert(new Item("Battlefield 6", false, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_bf6", "PS5",
                                            "FPS grand spectacle orienté bataille à grande échelle.",
                                            "Multi"));

                                    dao.insert(new Item("The Legend of Zelda: Tears of the Kingdom", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_zelda_totk", "Switch",
                                            "Aventure monde ouvert sur Switch, focalisée exploration & énigmes.",
                                            "Solo"));
                                    dao.insert(new Item("Mario Kart 8 Deluxe", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_mk8", "Switch",
                                            "Course arcade fun, multijoueur local/online.",
                                            "Multi"));
                                    dao.insert(new Item("Super Smash Bros. Ultimate", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_smash", "Switch",
                                            "Combat crossover emblématique sur Switch.",
                                            "Multi"));
                                    dao.insert(new Item("Animal Crossing: New Horizons", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_animal_crossing", "Switch",
                                            "Simulation de vie relax sur île paradisiaque.",
                                            "Solo"));

                                    // =========================
                                    // 📚 LECTURE
                                    // =========================
                                    dao.insert(new Item("Le Seigneur des Anneaux - Les Deux Tours", true, now,
                                            AssociationType.LECTURE,
                                            "cover_sda", "Pocket",
                                            "Deuxième tome de la trilogie de J.R.R. Tolkien.",
                                            "Fantasy"));
                                    dao.insert(new Item("1984 - George Orwell", false, now,
                                            AssociationType.LECTURE,
                                            "cover_1984", "Gallimard",
                                            "Roman dystopique sur la surveillance et le totalitarisme.",
                                            "Science-fiction"));
                                    dao.insert(new Item("L’Étranger - Albert Camus", true, now,
                                            AssociationType.LECTURE,
                                            "cover_etranger", "Folio",
                                            "Roman philosophique emblématique de l’absurde.",
                                            "Philosophie"));
                                    dao.insert(new Item("Le Crime de l’Orient-Express", true, now,
                                            AssociationType.LECTURE,
                                            "cover_orient_express", "Le Livre de Poche",
                                            "Hercule Poirot mène l’enquête dans le train mythique d’Agatha Christie.",
                                            "Policier"));
                                    dao.insert(new Item("Cyrano de Bergerac", true, now,
                                            AssociationType.LECTURE,
                                            "cover_cyrano", "Larousse",
                                            "Pièce emblématique d’Edmond Rostand.",
                                            "Théâtre"));
                                    dao.insert(new Item("Ainsi parlait Zarathoustra", false, now,
                                            AssociationType.LECTURE,
                                            "cover_zarathoustra", "Folio Essais",
                                            "Œuvre majeure de Nietzsche sur le dépassement de soi.",
                                            "Philosophie"));
                                    dao.insert(new Item("Harry Potter à l’École des Sorciers", true, now,
                                            AssociationType.LECTURE,
                                            "cover_hp1", "Gallimard Jeunesse",
                                            "Premier tome de la saga magique de J.K. Rowling.",
                                            "Jeunesse"));
                                    dao.insert(new Item("Dune - Tome 1", false, now,
                                            AssociationType.LECTURE,
                                            "cover_dune", "Robert Laffont",
                                            "Épopée SF culte de Frank Herbert sur Arrakis.",
                                            "Science-fiction"));
                                    dao.insert(new Item("Orgueil et Préjugés", true, now,
                                            AssociationType.LECTURE,
                                            "cover_orgueil_prejuges", "Folio Classique",
                                            "Chef-d’œuvre romantique de Jane Austen.",
                                            "Romance"));
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
