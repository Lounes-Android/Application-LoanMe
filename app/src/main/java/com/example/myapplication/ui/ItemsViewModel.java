package com.example.myapplication.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.myapplication.data.AssociationType;
import com.example.myapplication.data.Item;
import com.example.myapplication.data.ItemRepository;

import java.util.List;

public class ItemsViewModel extends AndroidViewModel {

    private final ItemRepository repo;

    public ItemsViewModel(@NonNull Application application) {
        super(application);
        repo = new ItemRepository(application);
    }

    public LiveData<List<Item>> itemsFor(AssociationType type) {
        return repo.itemsFor(type);
    }

    public LiveData<Item> item(long id) {
        return repo.itemById(id);
    }

    public LiveData<List<Item>> reservedItems() {
        return repo.reservedItems();
    }

    public void add(String title, boolean available, AssociationType type) {
        repo.add(title, available, System.currentTimeMillis(), type);
    }

    public void update(Item item) {
        repo.update(item);
    }

    public void reserve(Item item, long endDate) {
        if (item == null) return;
        item.available = false;
        item.reservationEndDate = endDate;
        repo.update(item);
    }

    public void release(Item item) {
        if (item == null) return;
        item.available = true;
        item.reservationEndDate = null;
        repo.update(item);
    }

    public void toggleReservation(Item item) {
        if (item == null) return;
        item.available = !item.available;
        repo.update(item);
    }

    public void cancelReservation(Item item) {
        if (item == null) return;
        item.available = true; // annuler = repasser disponible
        repo.update(item);
    }
}
