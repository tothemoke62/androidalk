# Feature: receptek tárolása lokális adatbázisban (Room)

## Miről szól a feladat?

Korábban a receptek a kódba voltak „beégetve” (a `RecipeDetailFragment` például mindig a Gulyáslevest mutatta).
Ennek az a baja, hogy a felhasználó nem tud új receptet felvinni, és amit módosít, az az app bezárásakor elveszik.

A cél az volt, hogy **a receptek a telefonon, egy lokális adatbázisban legyenek**, és a felhasználó tudjon
- receptet **felvinni** (új recept),
- receptet **módosítani**,
- receptet **törölni**,
- a recepteket **keresni, szűrni és rendezni**.

A követelmények szerint lokális adatbázishoz az **Architecture Components Room** használata kötelező.

---

## Alapfogalmak röviden

| Fogalom | Mi ez? | Nálunk |
|---|---|---|
| **Entity** | Osztály, amiből adatbázis-tábla lesz. Minden példány egy sor. | `Recipe` → `recipes` tábla |
| **DAO** | Interfész, amiben leírjuk a lekérdezéseket és műveleteket. A kódot a Room generálja. | `RecipeDao` |
| **Database** | Maga az adatbázis, ez fogja össze az entity-ket és a DAO-kat. | `AppDatabase` |
| **TypeConverter** | Olyan típust alakít szöveggé, amit a Room magától nem tud tárolni. | `IngredientListConverter` (hozzávalók listája ↔ JSON szöveg) |
| **LiveData** | „Figyelhető” adat: ha az adatbázis változik, a feliratkozott képernyő magától frissül. | `getAllRecipes()` |
| **Háttérszál** | Adatbázis-művelet nem futhat a fő (UI) szálon, különben az app hibát dob vagy akad. | `AppDatabase.databaseWriteExecutor` |

Az adat útja:

```
Fragment (képernyő)  →  SharedViewModel  →  RecipeDao  →  Room adatbázis (menu_database)
        ↑                                                         │
        └──────────────── LiveData<List<Recipe>> ─────────────────┘
```

---

## A megoldás lépésről lépésre

### 1. Függőségek (`app/build.gradle`)

```groovy
implementation 'androidx.room:room-runtime:2.6.1'
annotationProcessor 'androidx.room:room-compiler:2.6.1'
```

A `room-compiler` fordításkor legenerálja a DAO és az adatbázis kódját.
Más új könyvtár nem kellett: a JSON-hoz az Androidba beépített `org.json` csomagot használjuk.
Módosítás után: **Sync Project with Gradle Files**.

### 2. Entity: a `Recipe` osztály

```java
@Entity(tableName = "recipes")
@TypeConverters(IngredientListConverter.class)
public class Recipe {
    @PrimaryKey(autoGenerate = true)
    private int id;               // az adatbázis adja (1, 2, 3, ...)
    private String name;
    private String category;
    private int prepTimeMinutes;
    private String imageUrl;      // a kép címe (a képet a Glide tölti be)
    private String description;
    private int defaultPortions = 2;
    private List<Ingredient> ingredients = new ArrayList<>();

    public Recipe() {}            // ezt használja a Room

    @Ignore                       // ezt a Room ne használja, csak mi
    public Recipe(String name, String category, int prepTimeMinutes, String imageUrl,
                  String description, int defaultPortions, List<Ingredient> ingredients) { ... }
}
```

Minden mezőhöz kell **getter és setter**, mert a Room ezeken keresztül olvas és ír.

> **A képek nincsenek az adatbázisban.** Csak a kép címe (URL) van az `imageUrl` oszlopban, a képet a
> Glide tölti le és gyorsítótárazza. Ezért kell a manifestben az `INTERNET` engedély.

### 3. TypeConverter: `IngredientListConverter`

Egy oszlopba csak egyszerű érték (szám, szöveg) kerülhet. A `List<Ingredient>` ilyen nem,
ezért JSON szöveggé alakítjuk, az Android beépített `org.json` osztályaival:

```java
@TypeConverter
public static String fromIngredientList(List<Ingredient> ingredients) {
    JSONArray array = new JSONArray();
    for (Ingredient ing : ingredients) {
        JSONObject obj = new JSONObject();
        obj.put("name", ing.getName());
        obj.put("amountPerPortion", ing.getAmountPerPortion());
        obj.put("unit", ing.getUnit());
        ...
        array.put(obj);
    }
    return array.toString();
}

@TypeConverter
public static List<Ingredient> toIngredientList(String data) {
    JSONArray array = new JSONArray(data);
    for (int i = 0; i < array.length(); i++) {
        JSONObject obj = array.getJSONObject(i);
        list.add(new Ingredient(obj.optString("name", ""), obj.optDouble("amountPerPortion", 0.0), ...));
    }
    return list;
}
```

Az `optString` / `optDouble` alapértéket ad vissza, ha egy mező hiányzik, így egy hiányos sortól sem omlik össze az app.

### 4. DAO: `RecipeDao`

```java
@Dao
public interface RecipeDao {
    @Query("SELECT * FROM recipes")
    LiveData<List<Recipe>> getAllRecipes();

    @Query("SELECT COUNT(*) FROM recipes")
    int getCount();                              // hány recept van? (kezdő adatokhoz)

    @Insert void insert(Recipe recipe);          // felvitel
    @Insert void insertAll(List<Recipe> recipes);
    @Update void update(Recipe recipe);          // módosítás (id alapján)
    @Delete void delete(Recipe recipe);          // törlés (id alapján)
}
```

### 5. Adatbázis: `AppDatabase`

```java
@Database(entities = {Recipe.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(2);

    public abstract RecipeDao recipeDao();

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "menu_database").build();
                    seedIfEmpty(INSTANCE);
                }
            }
        }
        return INSTANCE;
    }
}
```

- **Singleton**: az egész appban csak egy adatbázis-példány van.
- **Kezdő adatok (`seedIfEmpty`)**: háttérszálon megnézi, hogy üres-e a tábla (`getCount() == 0`).
  Ha igen, beszúr 3 mintareceptet (Bolognai spagetti, Gulyásleves, Palacsinta) az `insertAll`-lal.
  Utána minden recept az adatbázisból jön.
- Ha később új mezőt veszünk fel a `Recipe`-be, a `version`-t növelni kell. Fejlesztés közben
  a legegyszerűbb az appot eltávolítani a telefonról, vagy migrációt írni.

### 6. ViewModel: `SharedViewModel`

A fragmentek nem közvetlenül a DAO-t hívják, hanem a ViewModelt:

```java
public SharedViewModel(@NonNull Application application) {
    super(application);
    recipeDao = AppDatabase.getDatabase(application).recipeDao();
    availableRecipes = recipeDao.getAllRecipes();
}

public void addRecipe(Recipe recipe) {
    AppDatabase.databaseWriteExecutor.execute(() -> recipeDao.insert(recipe));
}
public void updateRecipe(Recipe recipe) { ... recipeDao.update(recipe) ... }
public void deleteRecipe(Recipe recipe) { ... recipeDao.delete(recipe) ... }
```

A `SharedViewModel` ezért `AndroidViewModel` lett: kell neki az `Application` a `getDatabase`-hez.
Mivel minden fragment ugyanazt a ViewModelt használja (`new ViewModelProvider(requireActivity())`),
a Tervező legördülő listái is automatikusan látják az új vagy törölt recepteket.

### 7. Receptek listája: `ReceptekFragment` + `fragment_receptek.xml`

- `ConstraintLayout` gyökérelem (ez követelmény), benne:
  - `SearchView` (`searchView`): keresés név alapján,
  - négy kategória gomb (`btnAll`, `btnSoup`, `btnMain`, `btnDessert`): Mind / Leves / Főétel / Desszert,
  - `Spinner` (`spSort`): Név (A-Z), Név (Z-A), Elkészítési idő,
  - `RecyclerView` (`rvReceptek`) a `RecipeAdapter`-rel,
  - `FloatingActionButton` (`fabAddRecipe`): új recept.
- Feliratkozás az adatbázisra:

```java
viewModel.getAvailableRecipes().observe(getViewLifecycleOwner(), recipes -> {
    all.clear();
    all.addAll(recipes);
    filterAndSort();   // keresés + kategória + rendezés, majd adapter.update(...)
});
```

- A `filterAndSort()` egy for-ciklussal kiválogatja a kategóriának és a keresett szövegnek megfelelő
  recepteket, majd a `sortMode` szerint rendez (`Collections.sort`).
- Kattintásra megnyílik a `RecipeDetailFragment`, **`addToBackStack(null)`**-lal, hogy a „Vissza” gomb
  ide térjen vissza.

### 8. Új recept felvitele

A `+` gomb a `showAddRecipeDialog()`-ot hívja. Ez a `fragment_dialog_recipe_edit.xml` dialógust nyitja meg
(név, kategória, idő, kép URL, hozzávalók, leírás):

```java
Recipe newRecipe = new Recipe(title, selectedCat, prepTime, imageUrl, description, 2, parsedIngredients);
viewModel.addRecipe(newRecipe);
```

- A név kötelező; ha üres, egy Toast szól: „A recept neve kötelező!”.
- A hozzávalókat soronként kell megadni, pl.: `500 g marhahús | Lidl`
  (mennyiség, mértékegység, név, a `|` után a bolt). A sort az `Ingredient.parseLine()` bontja fel.
- Az új recept 2 adagra készül; a mennyiségeket a program 1 adagra számolja át és úgy tárolja.

### 9. Módosítás és törlés: `RecipeDetailFragment`

- A részletes nézet a `recipeId` alapján keresi ki a receptet a LiveData listából.
- A `+` / `−` gombokkal az adagszám állítható, a hozzávalók mennyisége automatikusan átszámolódik
  (`Ingredient.formatForPortions`).
- **Szerkesztés**: ugyanaz a dialógus, kitöltve a meglévő adatokkal, mentéskor `viewModel.updateRecipe(...)`.
- **Törlés**: megerősítő kérdés után

```java
viewModel.deleteRecipe(currentRecipe);
getParentFragmentManager().popBackStack();
```

Mivel a lista `LiveData`, a törölt recept magától eltűnik a listából és a Tervező legördülő listájából is.

### 10. Javítások a megjelenésen

- **Státuszsáv**: az új Android-verziók (targetSdk 35+) a státuszsáv alá rajzolják a tartalmat, így a
  részletes nézet „Vissza” gombja oda csúszott, és nem lehetett megnyomni. Megoldás:
  `android:fitsSystemWindows="true"` az `activity_main.xml` gyökér `ConstraintLayout`-ján.
- **+ / − gombok**: a 44dp széles gombban az alapértelmezett belső margó miatt nem fért ki a felirat.
  Megoldás: `android:padding="0dp"` és `android:minWidth="0dp"`.

---

## Ellenőrző lista (kézi teszt)

1. Első indítás után a **Receptek** fülön megjelenik a 3 mintarecept, képekkel (internet kell hozzá).
2. A **+** gombbal felvett recept megjelenik a listában és a **Tervező** legördülő listájában is.
3. A keresés, a kategória gombok és a rendezés működik.
4. Egy recept megnyitása → **Szerkesztés** → mentés után a változás látszik.
5. **Törlés** után a recept eltűnik, a „Vissza” gomb a listára visz.
6. Az appot teljesen bezárva és újraindítva a változások **megmaradnak**.
7. A Tervezőben adatbázisos receptekből generált bevásárlólista helyes.

## Megfigyelések, továbbfejlesztési ötletek

- **A mintareceptek visszajönnek, ha minden receptet törlünk.** A `seedIfEmpty` minden indításkor megnézi,
  üres-e a tábla. Ha ez nem kívánatos, a feltöltést `RoomDatabase.Callback.onCreate`-be lehet tenni, ami
  csak az adatbázis legelső létrehozásakor fut le.
- A `getAllRecipes()` nem rendez (`SELECT * FROM recipes`); a rendezést most a fragment végzi.
  Lehetne `ORDER BY name` is a lekérdezésben.
- A hozzávalók külön `ingredients` táblába is kerülhetnének (`@Relation`, idegen kulcs) a JSON helyett.
- Room migráció írása a `version` növelésekor (`addMigrations(...)`), hogy frissítéskor ne vesszenek el az adatok.
- A képek internetről jönnek; offline használathoz az appba csomagolt (`res/drawable`) képek is megadhatók
  `android.resource://...` címmel, a Glide azt is betölti.
