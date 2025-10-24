package com.example.myapplication.data;

import android.content.Context;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.Executors;

public class ItemRepository {

    private final ItemDao dao;

    public ItemRepository(Context context) {
        dao = AppDatabase.get(context).itemDao();
    }

    public LiveData<List<Item>> itemsFor(AssociationType type) {
        return dao.getItemsForAssociation(type);
    }

    public void add(String title, boolean available, long nowMs, AssociationType type) {
        Executors.newSingleThreadExecutor().execute(() ->
                dao.insert(new Item(title, available, nowMs, type)));
    }

    public void delete(Item item) {
        Executors.newSingleThreadExecutor().execute(() -> dao.delete(item));
    }

    public void update(Item item) {
        Executors.newSingleThreadExecutor().execute(() -> dao.update(item));
    }
}
