# Menütervező és Receptkezelő Android Alkalmazás

## Az alkalmazás célja
Az alkalmazás célja, hogy segítse a felhasználókat a mindennapi étkezések megtervezésében, a receptek rendszerezésében, valamint a szükséges alapanyagok gyors és átlátható bevásárlólistába gyűjtésében.

## Elérhető funkciók
- **Főoldal (`HomeFragment`):** Gyors elérés a Receptek, a Tervező és a Bevásárlólista nézetekhez, alsó navigációs sávval (`BottomNavigationView`).
- **Receptböngésző (`ReceptekFragment`):**
  - Receptek listázása `RecyclerView` és `Glide` képbetöltés segítségével.
  - Keresés név alapján (`SearchView`), szűrés kategória szerint (`Mind`, `Leves`, `Főétel`, `Desszert`) és rendezés (`Név A-Z`, `Név Z-A`, `Elkészítési idő`).
  - Új recept létrehozása a lebegő `+` gombbal (`FloatingActionButton`).
- **Recept részletes nézet és szerkesztés (`RecipeDetailFragment`):**
  - A kiválasztott recept képének, kategóriájának, elkészítési idejének, hozzávalóinak és leírásának megjelenítése.
  - Adagszám dinamikus növelése és csökkentése (`+` / `-`), amellyel a hozzávalók mennyisége automatikusan átszámolódik.
  - Meglévő recept adatainak módosítása és törlése.
- **Menütervező (`PlannerFragment`):**
  - Időszak kiválasztása (`3 napos`, `Heti`, `2 hetes`, `Havi menü`) és főzési létszám megadása.
  - Napi ebéd és vacsora kiválasztása a tárolt receptekből vagy egyedi bevitellel.
  - Automatikus bevásárlólista generálás a betervezett ételek és a megadott létszám alapján.
- **Bevásárlólista (`ShoppingListFragment`):**
  - Összesített hozzávalók megjelenítése boltok/kategóriák szerint csoportosítva (`Lidl`, `SPAR`, `Piac`, `Egyéb`).
  - Szűrés bolt szerint, egyedi tételek felvétele, tételek kipipálása (áthúzással) és törlése.
- **Helyi adattárolás:** A receptek és hozzávalóik `Room` adatbázisban tárolódnak a készüléken. Részletes leírás: [docs/feature-recept-adatbazis.md](docs/feature-recept-adatbazis.md).
