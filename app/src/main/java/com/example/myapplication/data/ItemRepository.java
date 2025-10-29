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

    public LiveData<Item> itemById(long id) {
        return dao.getById(id);
    }

    public LiveData<List<Item>> reservedItems() {
        return dao.getReservedItems();
    }

    public void add(String title, boolean available, long nowMs, AssociationType type) {
        Executors.newSingleThreadExecutor().execute(() ->
                dao.insert(new Item(title, available, nowMs, type, null, null, null, null, null)));
    }

    public void update(Item item) {
        Executors.newSingleThreadExecutor().execute(() -> dao.update(item));
    }

    public void delete(Item item) {
        Executors.newSingleThreadExecutor().execute(() -> dao.delete(item));
    }
}
