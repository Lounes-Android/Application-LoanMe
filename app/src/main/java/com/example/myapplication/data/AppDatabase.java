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

@Database(entities = {Item.class}, version = 5, exportSchema = false)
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
                                        boolean seeded = sp.getBoolean("seeded_v5", false);

                                        ItemDao dao = AppDatabase.get(context).itemDao();
                                        int count = dao.count();

                                        if (!seeded && count == 0) {
                                            seed(context);
                                            sp.edit().putBoolean("seeded_v5", true).apply();
                                        }
                                    });
                                }

                                private void seed(Context ctx) {
                                    ItemDao dao = AppDatabase.get(ctx).itemDao();
                                    long now = System.currentTimeMillis();

                                    // ---- JEUX VIDÉO ----
                                    dao.insert(new Item(
                                            "ELDEN RING PS5", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_elden_ring",
                                            "PS5",
                                            "Action-RPG épique dans l’univers de FromSoftware."
                                    ));
                                    dao.insert(new Item(
                                            "GTA V PS5", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_gta_v",
                                            "PS5",
                                            "GTA V est un jeu d’action en monde ouvert développé par Rockstar Games."
                                    ));
                                    dao.insert(new Item(
                                            "FF VII PS1", false, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_ff7",
                                            "PS1",
                                            "Final Fantasy VII, JRPG culte de Square (1997)."
                                    ));

                                    // ---- LECTURE ----
                                    dao.insert(new Item(
                                            "Le Seigneur des Anneaux - Les Deux Tours", true, now,
                                            AssociationType.LECTURE,
                                            "cover_sda",
                                            "Pocket",
                                            "Deuxième tome de la trilogie de J.R.R. Tolkien."
                                    ));
                                    dao.insert(new Item(
                                            "1984 - George Orwell", false, now,
                                            AssociationType.LECTURE,
                                            "cover_1984",
                                            "Gallimard",
                                            "Roman dystopique sur la surveillance et le totalitarisme."
                                    ));
                                    dao.insert(new Item(
                                            "L’Étranger - Albert Camus", true, now,
                                            AssociationType.LECTURE,
                                            "cover_etranger",
                                            "Folio",
                                            "Roman philosophique emblématique de l’absurde."
                                    ));

                                    // ---- 📚 NOUVEAUX LIVRES (6 genres différents) ----

                                    // Policier
                                    dao.insert(new Item(
                                            "Le Crime de l’Orient-Express", true, now,
                                            AssociationType.LECTURE,
                                            "cover_orient_express",
                                            "Le Livre de Poche",
                                            "Chef-d'œuvre du roman policier signé Agatha Christie, où le célèbre Hercule Poirot mène l’enquête."
                                    ));

                                    // Théâtre
                                    dao.insert(new Item(
                                            "Cyrano de Bergerac", true, now,
                                            AssociationType.LECTURE,
                                            "cover_cyrano",
                                            "Larousse",
                                            "Pièce emblématique d’Edmond Rostand, mêlant humour, panache et poésie."
                                    ));

                                    // Philosophie
                                    dao.insert(new Item(
                                            "Ainsi parlait Zarathoustra", false, now,
                                            AssociationType.LECTURE,
                                            "cover_zarathoustra",
                                            "Folio Essais",
                                            "Oeuvre philosophique majeure de Friedrich Nietzsche, explorant la volonté de puissance et le dépassement de soi."
                                    ));

                                    // Jeunesse
                                    dao.insert(new Item(
                                            "Harry Potter à l’École des Sorciers", true, now,
                                            AssociationType.LECTURE,
                                            "cover_hp1",
                                            "Gallimard Jeunesse",
                                            "Premier tome de la célèbre saga magique de J.K. Rowling."
                                    ));

                                    // Science-fiction
                                    dao.insert(new Item(
                                            "Dune - Tome 1", false, now,
                                            AssociationType.LECTURE,
                                            "cover_dune",
                                            "Robert Laffont",
                                            "Roman culte de Frank Herbert, alliant écologie, politique et mysticisme sur la planète Arrakis."
                                    ));

                                    // Romance
                                    dao.insert(new Item(
                                            "Orgueil et Préjugés", true, now,
                                            AssociationType.LECTURE,
                                            "cover_orgueil_prejuges",
                                            "Folio Classique",
                                            "Chef-d'œuvre de Jane Austen, où la passion et la raison s’affrontent dans l’Angleterre du XIXe siècle."
                                    ));
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
