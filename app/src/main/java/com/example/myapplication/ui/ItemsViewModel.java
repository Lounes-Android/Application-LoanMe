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

    public void add(String title, boolean available, AssociationType type) {
        repo.add(title, available, System.currentTimeMillis(), type);
    }

    public void delete(Item item) {
        repo.delete(item);
    }

    public void update(Item item) {
        repo.update(item);
    }
}
