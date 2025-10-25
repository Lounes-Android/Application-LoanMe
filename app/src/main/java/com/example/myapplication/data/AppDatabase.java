package com.example.myapplication.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.Executors;

@Database(entities = {Item.class}, version = 3, exportSchema = false)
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
                            // DEV: recrée la DB si le schéma change
                            .fallbackToDestructiveMigration()
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    // 1) Seed à la création
                                    seedAsync(context);
                                }

                                @Override
                                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                                    super.onOpen(db);
                                    // 2) Si jamais la DB existe déjà mais est vide, on seed aussi
                                    Executors.newSingleThreadExecutor().execute(() -> {
                                        ItemDao dao = AppDatabase.get(context).itemDao();
                                        if (dao.count() == 0) {
                                            seed(context);
                                        }
                                    });
                                }

                                private void seedAsync(Context ctx) {
                                    Executors.newSingleThreadExecutor().execute(() -> seed(ctx));
                                }

                                private void seed(Context ctx) {
                                    ItemDao dao = AppDatabase.get(ctx).itemDao();
                                    long now = System.currentTimeMillis();

                                    // ---- JEUX VIDÉO ----
                                    dao.insert(new Item(
                                            "ELDEN RING PS5", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            null, // imageResName (ex: "cover_elden_ring")
                                            "PS5",
                                            "Action-RPG épique dans l’univers de FromSoftware."
                                    ));
                                    dao.insert(new Item(
                                            "GTA V PS5", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            null,
                                            "PS5",
                                            "GTA V est un jeu d’action en monde ouvert développé par Rockstar Games."
                                    ));
                                    dao.insert(new Item(
                                            "FF VII PS1", false, now,
                                            AssociationType.JEUX_VIDEO,
                                            null,
                                            "PS1",
                                            "Final Fantasy VII, JRPG culte de Square (1997)."
                                    ));

                                    // ---- LECTURE ----
                                    dao.insert(new Item(
                                            "Le Seigneur des Anneaux - Les Deux Tours", true, now,
                                            AssociationType.LECTURE,
                                            null,
                                            "Pocket",
                                            "Deuxième tome de la trilogie de J.R.R. Tolkien."
                                    ));
                                    dao.insert(new Item(
                                            "1984 - George Orwell", false, now,
                                            AssociationType.LECTURE,
                                            null,
                                            "Gallimard",
                                            "Roman dystopique sur la surveillance et le totalitarisme."
                                    ));
                                    dao.insert(new Item(
                                            "L’Étranger - Albert Camus", true, now,
                                            AssociationType.LECTURE,
                                            null,
                                            "Folio",
                                            "Roman philosophique emblématique de l’absurde."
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
