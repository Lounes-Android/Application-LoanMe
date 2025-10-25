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

    // ✅ Nouveaux champs
    public String imageResName;     // ex: "cover_gta_v" (nom d’un drawable) — peut être null
    public String info;             // "PS5" (plateforme) OU "Pocket" (éditeur)
    public String description;      // texte long

    public Item(String title, boolean available, long dateAddedEpochMs, AssociationType association,
                String imageResName, String info, String description) {
        this.title = title;
        this.available = available;
        this.dateAddedEpochMs = dateAddedEpochMs;
        this.association = association;
        this.imageResName = imageResName;
        this.info = info;
        this.description = description;
    }
}
