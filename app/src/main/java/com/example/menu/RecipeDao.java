package com.example.menu;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface RecipeDao {

    @Query("SELECT * FROM recipes")
    LiveData<List<Recipe>> getAllRecipes();

    @Query("SELECT * FROM recipes")
    List<Recipe> getAllRecipesSync();


    @Query("SELECT COUNT(*) FROM recipes")
    int getCount();

    @Insert
    void insert(Recipe recipe);

    @Insert
    void insertAll(List<Recipe> recipes);

    @Update
    void update(Recipe recipe);

    @Delete
    void delete(Recipe recipe);
}
