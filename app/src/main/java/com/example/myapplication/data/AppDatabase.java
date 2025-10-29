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

@Database(entities = {Item.class}, version = 10, exportSchema = false)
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
                                        boolean seeded = sp.getBoolean("seeded_v10", false);

                                        ItemDao dao = AppDatabase.get(context).itemDao();
                                        int count = dao.count();

                                        if (!seeded && count == 0) {
                                            seed(context);
                                            sp.edit().putBoolean("seeded_v10", true).apply();
                                        }
                                    });
                                }

                                private void seed(Context ctx) {
                                    ItemDao dao = AppDatabase.get(ctx).itemDao();
                                    long now = System.currentTimeMillis();

                                    // =========================
                                    // 🎮 JEUX VIDÉO
                                    // =========================
                                    dao.insert(new Item("ELDEN RING", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_elden_ring", "PS5",
                                            "item_desc_elden_ring",
                                            "Solo", null));
                                    dao.insert(new Item("GTA V", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_gta_v", "PS5",
                                            "item_desc_gta_v",
                                            "Solo / Multi", null));
                                    dao.insert(new Item("FF VII", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_ff7", "PS1",
                                            "item_desc_ff_vii",
                                            "Solo", null));

                                    // Nouvelles consoles
                                    dao.insert(new Item("Xbox Series X", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_xbox_console", "Xbox",
                                            "item_desc_xbox_series_x",
                                            null, null));
                                    dao.insert(new Item("PlayStation 5", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_ps5_console", "PS5",
                                            "item_desc_ps5",
                                            null, null));

                                    dao.insert(new Item("Halo Infinite", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_halo", "Xbox",
                                            "item_desc_halo_infinite",
                                            "Solo / Multi", null));
                                    dao.insert(new Item("Call of Duty: Black Ops 7", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_bo7", "PS5",
                                            "item_desc_cod_bo7",
                                            "Solo / Multi", null));
                                    dao.insert(new Item("Battlefield 6", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_bf6", "PS5",
                                            "item_desc_bf6",
                                            "Multi", null));

                                    dao.insert(new Item("The Legend of Zelda: Tears of the Kingdom", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_zelda_totk", "Switch",
                                            "item_desc_zelda_totk",
                                            "Solo", null));
                                    dao.insert(new Item("Mario Kart 8 Deluxe", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_mk8", "Switch",
                                            "item_desc_mario_kart_8",
                                            "Multi", null));
                                    dao.insert(new Item("Super Smash Bros. Ultimate", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_smash", "Switch",
                                            "item_desc_smash_bros",
                                            "Multi", null));
                                    dao.insert(new Item("Animal Crossing: New Horizons", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_animal_crossing", "Switch",
                                            "item_desc_animal_crossing",
                                            "Solo", null));

                                    // =========================
                                    // 📚 LECTURE
                                    // =========================
                                    dao.insert(new Item("Le Seigneur des Anneaux - Les Deux Tours", true, now,
                                            AssociationType.LECTURE,
                                            "cover_sda", "Pocket",
                                            "item_desc_lotr_two_towers",
                                            "Fantasy", null));
                                    dao.insert(new Item("1984 - George Orwell", true, now,
                                            AssociationType.LECTURE,
                                            "cover_1984", "Gallimard",
                                            "item_desc_1984",
                                            "Science-fiction", null));
                                    dao.insert(new Item("L’Étranger - Albert Camus", true, now,
                                            AssociationType.LECTURE,
                                            "cover_etranger", "Folio",
                                            "item_desc_letranger",
                                            "Philosophie", null));
                                    dao.insert(new Item("Le Crime de l’Orient-Express", true, now,
                                            AssociationType.LECTURE,
                                            "cover_orient_express", "Le Livre de Poche",
                                            "item_desc_orient_express",
                                            "Policier", null));
                                    dao.insert(new Item("Cyrano de Bergerac", true, now,
                                            AssociationType.LECTURE,
                                            "cover_cyrano", "Larousse",
                                            "item_desc_cyrano",
                                            "Théâtre", null));
                                    dao.insert(new Item("Ainsi parlait Zarathoustra", true, now,
                                            AssociationType.LECTURE,
                                            "cover_zarathoustra", "Folio Essais",
                                            "item_desc_zarathoustra",
                                            "Philosophie", null));
                                    dao.insert(new Item("Harry Potter à l’École des Sorciers", true, now,
                                            AssociationType.LECTURE,
                                            "cover_hp1", "Gallimard Jeunesse",
                                            "item_desc_hp1",
                                            "Jeunesse", null));
                                    dao.insert(new Item("Dune - Tome 1", true, now,
                                            AssociationType.LECTURE,
                                            "cover_dune", "Robert Laffont",
                                            "item_desc_dune1",
                                            "Science-fiction", null));
                                    dao.insert(new Item("Orgueil et Préjugés", true, now,
                                            AssociationType.LECTURE,
                                            "cover_orgueil_prejuges", "Folio Classique",
                                            "item_desc_pride_prejudice",
                                            "Romance", null));
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
