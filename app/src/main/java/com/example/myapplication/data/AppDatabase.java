package com.example.myapplication.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.Executors;

@Database(entities = {Item.class}, version = 1, exportSchema = false)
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
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    // <-- Appelée UNIQUEMENT au premier lancement (bd vide)
                                    Executors.newSingleThreadExecutor().execute(() -> {
                                        AppDatabase database = AppDatabase.get(context);
                                        ItemDao dao = database.itemDao();

                                        // --- Jeux Vidéo (exemples) ---
                                        dao.insert(new Item("ELDEN RING PS5", true,  System.currentTimeMillis(), AssociationType.JEUX_VIDEO));
                                        dao.insert(new Item("GTA V PS5",      true,  System.currentTimeMillis(), AssociationType.JEUX_VIDEO));
                                        dao.insert(new Item("FF VII PS1",     false, System.currentTimeMillis(), AssociationType.JEUX_VIDEO));

                                        // --- Lecture (exemples) ---
                                        dao.insert(new Item("Le Seigneur des Anneaux", true,  System.currentTimeMillis(), AssociationType.LECTURE));
                                        dao.insert(new Item("1984 - George Orwell",    false, System.currentTimeMillis(), AssociationType.LECTURE));
                                        dao.insert(new Item("L’Étranger - Camus",      true,  System.currentTimeMillis(), AssociationType.LECTURE));
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
