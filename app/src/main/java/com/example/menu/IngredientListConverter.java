package com.example.menu;

import androidx.room.TypeConverter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class IngredientListConverter {

    @TypeConverter
    public static String fromIngredientList(List<Ingredient> ingredients) {
        JSONArray array = new JSONArray();
        if (ingredients != null) {
            for (Ingredient ing : ingredients) {
                JSONObject obj = new JSONObject();
                try {
                    obj.put("name", ing.getName() != null ? ing.getName() : "");
                    obj.put("amountPerPortion", ing.getAmountPerPortion());
                    obj.put("unit", ing.getUnit() != null ? ing.getUnit() : "");
                    obj.put("category", ing.getCategory() != null ? ing.getCategory() : "");
                    obj.put("preferredStore", ing.getPreferredStore() != null ? ing.getPreferredStore() : "Lidl");
                    array.put(obj);
                } catch (JSONException ignored) {
                }
            }
        }
        return array.toString();
    }

    @TypeConverter
    public static List<Ingredient> toIngredientList(String data) {
        List<Ingredient> list = new ArrayList<>();
        if (data == null || data.trim().isEmpty()) {
            return list;
        }
        try {
            JSONArray array = new JSONArray(data);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                list.add(new Ingredient(
                        obj.optString("name", ""),
                        obj.optDouble("amountPerPortion", 0.0),
                        obj.optString("unit", ""),
                        obj.optString("category", ""),
                        obj.optString("preferredStore", "Lidl")
                ));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }
}
