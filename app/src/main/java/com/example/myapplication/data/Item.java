package com.example.myapplication.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "items")
public class Item {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public boolean available;
    public long dateAddedEpochMs;
    public AssociationType association;

    // Image et infos
    public String imageResName;
    public String info;
    public String descriptionResName;

    // 🔹 Nouveau champ : genre (utile pour les livres)
    public String genre;

    public Item(String title,
                boolean available,
                long dateAddedEpochMs,
                AssociationType association,
                String imageResName,
                String info,
                String descriptionResName,
                String genre) {
        this.title = title;
        this.available = available;
        this.dateAddedEpochMs = dateAddedEpochMs;
        this.association = association;
        this.imageResName = imageResName;
        this.info = info;
        this.descriptionResName = descriptionResName;
        this.genre = genre;
    }
}
