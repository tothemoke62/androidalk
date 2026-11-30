package com.example.menu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.receptbongeszo.RecipeAdapter;
import com.example.receptszerkeszts.RecipeDetailFragment;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ReceptekFragment extends Fragment {

    private final List<Recipe> all = new ArrayList<>();
    private RecipeAdapter adapter;
    private SharedViewModel viewModel;
    private String category = "Mind";
    private String query = "";
    private int sortMode = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_receptek, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rvReceptek);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecipeAdapter(new ArrayList<>(), recipe -> {
            RecipeDetailFragment detailFragment = RecipeDetailFragment.newInstance(recipe.getId());
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_container, detailFragment)
                    .addToBackStack(null)
                    .commit();
        });
        rv.setAdapter(adapter);

        viewModel.getAvailableRecipes().observe(getViewLifecycleOwner(), recipes -> {
            all.clear();
            if (recipes != null) {
                all.addAll(recipes);
            }
            filterAndSort();
        });

        SearchView searchView = view.findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String q) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                query = newText == null ? "" : newText;
                filterAndSort();
                return true;
            }
        });

        setCategoryButton(view, R.id.btnAll, "Mind");
        setCategoryButton(view, R.id.btnSoup, "Leves");
        setCategoryButton(view, R.id.btnMain, "Főétel");
        setCategoryButton(view, R.id.btnDessert, "Desszert");

        Spinner spSort = view.findViewById(R.id.spSort);
        List<String> sortOptions = Arrays.asList("Név (A-Z)", "Név (Z-A)", "Elkészítési idő");
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                sortOptions
        );
        spSort.setAdapter(sortAdapter);
        spSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                sortMode = position;
                filterAndSort();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        FloatingActionButton fab = view.findViewById(R.id.fabAddRecipe);
        fab.setOnClickListener(v -> showAddRecipeDialog());
    }

    private void setCategoryButton(View root, int id, String cat) {
        Button btn = root.findViewById(id);
        btn.setOnClickListener(v -> {
            category = cat;
            filterAndSort();
        });
    }

    private void filterAndSort() {
        List<Recipe> result = new ArrayList<>();
        for (Recipe r : all) {
            boolean catOk = category.equals("Mind") || (r.getCategory() != null && r.getCategory().equalsIgnoreCase(category));
            boolean nameOk = r.getName() != null && r.getName().toLowerCase().contains(query.toLowerCase());
            if (catOk && nameOk) {
                result.add(r);
            }
        }

        if (sortMode == 0) {
            Collections.sort(result, Comparator.comparing(r -> r.getName() != null ? r.getName().toLowerCase() : ""));
        } else if (sortMode == 1) {
            Collections.sort(result, (a, b) -> {
                String na = a.getName() != null ? a.getName().toLowerCase() : "";
                String nb = b.getName() != null ? b.getName().toLowerCase() : "";
                return nb.compareTo(na);
            });
        } else if (sortMode == 2) {
            Collections.sort(result, Comparator.comparingInt(Recipe::getPrepTimeMinutes));
        }

        adapter.update(result);
    }

    private void showAddRecipeDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.fragment_dialog_recipe_edit, null);

        EditText etTitle = dialogView.findViewById(R.id.etEditTitle);
        Spinner spCategory = dialogView.findViewById(R.id.spEditCategory);
        EditText etPrepTime = dialogView.findViewById(R.id.etEditPrepTime);
        EditText etImageUrl = dialogView.findViewById(R.id.etEditImageUrl);
        EditText etIngredients = dialogView.findViewById(R.id.etEditIngredients);
        EditText etDescription = dialogView.findViewById(R.id.etEditDescription);

        List<String> categories = Arrays.asList("Főétel", "Leves", "Desszert");
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );
        spCategory.setAdapter(catAdapter);

        new AlertDialog.Builder(requireContext())
                .setTitle("Új recept hozzáadása")
                .setView(dialogView)
                .setPositiveButton("Mentés", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(requireContext(), "A recept neve kötelező!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String selectedCat = spCategory.getSelectedItem().toString();
                    int prepTime = 30;
                    try {
                        String timeStr = etPrepTime.getText().toString().trim();
                        if (!timeStr.isEmpty()) {
                            prepTime = Integer.parseInt(timeStr);
                        }
                    } catch (NumberFormatException ignored) {}

                    String imageUrl = etImageUrl.getText().toString().trim();
                    String description = etDescription.getText().toString().trim();
                    String rawIngredients = etIngredients.getText().toString();

                    List<Ingredient> parsedIngredients = new ArrayList<>();
                    for (String line : rawIngredients.split("\\r?\\n")) {
                        if (!line.trim().isEmpty()) {
                            parsedIngredients.add(Ingredient.parseLine(line, 2));
                        }
                    }

                    Recipe newRecipe = new Recipe(title, selectedCat, prepTime, imageUrl, description, 2, parsedIngredients);
                    viewModel.addRecipe(newRecipe);
                    Toast.makeText(requireContext(), "Recept hozzáadva!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Mégse", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
