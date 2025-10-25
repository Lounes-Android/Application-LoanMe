package com.example.myapplication.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ItemDao {

    @Query("SELECT * FROM items WHERE association = :association ORDER BY dateAddedEpochMs DESC")
    LiveData<List<Item>> getItemsForAssociation(AssociationType association);

    @Query("SELECT * FROM items WHERE id = :id LIMIT 1")
    LiveData<Item> getById(long id);

    // 👇 Tous les items réservés (available = 0)
    @Query("SELECT * FROM items WHERE available = 0 ORDER BY dateAddedEpochMs DESC")
    LiveData<List<Item>> getReservedItems();

    @Query("SELECT COUNT(*) FROM items")
    int count();

    @Insert
    long insert(Item item);

    @Update
    int update(Item item);

    @Delete
    int delete(Item item);

    @Query("DELETE FROM items WHERE association IS NULL")
    int deleteItemsWithUnknownAssociation();
}
