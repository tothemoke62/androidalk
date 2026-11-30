package com.example.menu;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import java.util.ArrayList;
import java.util.List;

@Entity(tableName = "recipes")
@TypeConverters(IngredientListConverter.class)
public class Recipe {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String category;
    private int prepTimeMinutes;
    private String imageUrl;
    private String description;
    private int defaultPortions = 2;
    private List<Ingredient> ingredients = new ArrayList<>();

    public Recipe() {}

    @Ignore
    public Recipe(String name, String category, int prepTimeMinutes, String imageUrl, String description, int defaultPortions, List<Ingredient> ingredients) {
        this.name = name;
        this.category = category;
        this.prepTimeMinutes = prepTimeMinutes;
        this.imageUrl = imageUrl;
        this.description = description;
        this.defaultPortions = defaultPortions > 0 ? defaultPortions : 2;
        this.ingredients = ingredients != null ? ingredients : new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getPrepTimeMinutes() { return prepTimeMinutes; }
    public void setPrepTimeMinutes(int prepTimeMinutes) { this.prepTimeMinutes = prepTimeMinutes; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDefaultPortions() { return defaultPortions; }
    public void setDefaultPortions(int defaultPortions) { this.defaultPortions = defaultPortions > 0 ? defaultPortions : 2; }

    public List<Ingredient> getIngredients() { return ingredients; }
    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients != null ? ingredients : new ArrayList<>();
    }
}
