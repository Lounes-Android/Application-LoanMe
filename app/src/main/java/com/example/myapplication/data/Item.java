package com.example.myapplication.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "items")
public class Item {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public boolean available;
    public long dateAddedEpochMs;  // stocké en long pour la simplicité

    public AssociationType association; // enum (converti via TypeConverter)

    public Item(String title, boolean available, long dateAddedEpochMs, AssociationType association) {
        this.title = title;
        this.available = available;
        this.dateAddedEpochMs = dateAddedEpochMs;
        this.association = association;
    }
}
