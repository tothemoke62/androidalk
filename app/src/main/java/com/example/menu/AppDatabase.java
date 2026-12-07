package com.example.menu;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Recipe.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(2);

    public abstract RecipeDao recipeDao();

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "menu.db"
                    ).createFromAsset("databases/menu1.db")
                            .fallbackToDestructiveMigration()
                            .build();
                    seedIfEmpty(INSTANCE);
                }
            }
        }
        return INSTANCE;
    }

    //ha az adatbázis üres akkor ezek jelennek meg
    private static void seedIfEmpty(AppDatabase db) {
        databaseWriteExecutor.execute(() -> {
            RecipeDao dao = db.recipeDao();
            if (dao.getCount() == 0) {
                List<Recipe> initial = new ArrayList<>();

                initial.add(new Recipe(
                        "Bolognai spagetti",
                        "Főétel",
                        35,
                        "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/4d/Spaghetti_bolognese_%28hozinja%29_%28cropped%29.jpg/960px-Spaghetti_bolognese_%28hozinja%29_%28cropped%29.jpg",
                        "Olasz húsos paradicsomszószos tészta, amelyet fokhagymával és fűszerekkel főzünk össze.",
                        2,
                        Arrays.asList(
                                new Ingredient("darált marhahús", 150, "g", "Hús", "Lidl"),
                                new Ingredient("spagetti tészta", 100, "g", "Szárazáru", "SPAR"),
                                new Ingredient("paradicsomszósz", 150, "ml", "Konzerv", "SPAR"),
                                new Ingredient("vöröshagyma", 0.5, "db", "Zöldség", "Piac")
                        )
                ));

                initial.add(new Recipe(
                        "Gulyásleves",
                        "Leves",
                        60,
                        "https://upload.wikimedia.org/wikipedia/commons/2/2f/Goulash_hungarian.jpg",
                        "Hagyományos magyar gulyásleves gazdagon, friss zöldségekkel, burgonyával és puha marhahússal.",
                        2,
                        Arrays.asList(
                                new Ingredient("marhahús", 200, "g", "Hús", "Lidl"),
                                new Ingredient("sárgarépa", 1, "db", "Zöldség", "Piac"),
                                new Ingredient("burgonya", 150, "g", "Zöldség", "Piac"),
                                new Ingredient("vöröshagyma", 0.5, "db", "Zöldség", "Piac"),
                                new Ingredient("pirospaprika", 1, "ek", "Fűszer", "SPAR")
                        )
                ));

                initial.add(new Recipe(
                        "Palacsinta",
                        "Desszert",
                        25,
                        "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/75/Palacsinta.jpg/960px-Palacsinta.jpg",
                        "Vékony, serpenyőben sütött tészta, amelyet lekvárral, kakaóval vagy túróval töltenek.",
                        2,
                        Arrays.asList(
                                new Ingredient("finomliszt", 100, "g", "Szárazáru", "SPAR"),
                                new Ingredient("tej", 200, "ml", "Tejtermék", "SPAR"),
                                new Ingredient("tojás", 1, "db", "Tejtermék", "Piac"),
                                new Ingredient("lekvár", 2, "ek", "Édesség", "Lidl")
                        )
                ));

                dao.insertAll(initial);
            }
        });
    }
}
