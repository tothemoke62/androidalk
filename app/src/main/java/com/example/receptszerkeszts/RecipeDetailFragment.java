package com.example.receptszerkeszts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.menu.Ingredient;
import com.example.menu.R;
import com.example.menu.Recipe;
import com.example.menu.SharedViewModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RecipeDetailFragment extends Fragment {

    private static final String ARG_RECIPE_ID = "recipe_id";

    private int recipeId = -1;
    private int servings = 2;
    private Recipe currentRecipe;
    private SharedViewModel viewModel;

    private TextView tvServingsCount;
    private ImageView ivRecipeImage;
    private TextView tvRecipeTitle;
    private TextView tvRecipeMeta;
    private TextView tvIngredientsLabel;
    private TextView tvIngredients;
    private TextView tvDescription;

    private Button btnDecrease;

    private Button btnIncrease;

    private Button btnEdit;

    private Button btnDelete;

    private Button btnBack;

    public static RecipeDetailFragment newInstance(int recipeId) {
        RecipeDetailFragment fragment = new RecipeDetailFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_RECIPE_ID, recipeId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            recipeId = getArguments().getInt(ARG_RECIPE_ID, -1);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipedetail, container, false);

        ivRecipeImage = view.findViewById(R.id.ivRecipeImage);
        tvRecipeTitle = view.findViewById(R.id.tvRecipeTitle);
        tvRecipeMeta = view.findViewById(R.id.tvRecipeMeta);
        tvServingsCount = view.findViewById(R.id.tvServingsCount);
        tvIngredientsLabel = view.findViewById(R.id.tvIngredientsLabel);
        tvIngredients = view.findViewById(R.id.tvIngredients);
        tvDescription = view.findViewById(R.id.tvDescription);

        Button btnDecrease = view.findViewById(R.id.btnDecrease);
        Button btnIncrease = view.findViewById(R.id.btnIncrease);
        Button btnEdit = view.findViewById(R.id.btnEdit);
        Button btnDelete = view.findViewById(R.id.btnDelete);
        Button btnBack = view.findViewById(R.id.btnBack);

        viewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        viewModel.getAvailableRecipes().observe(getViewLifecycleOwner(), recipes -> {
            if (recipes != null) {
                for (Recipe r : recipes) {
                    if (r.getId() == recipeId) {
                        currentRecipe = r;
                        bindRecipe();
                        break;
                    }
                }
            }
        });

        btnDecrease.setOnClickListener(v -> {
            if (servings > 1) {
                servings--;
                updateServingsDisplay();
            }
        });

        btnIncrease.setOnClickListener(v -> {
            servings++;
            updateServingsDisplay();
        });

        btnEdit.setOnClickListener(v -> {
            if (currentRecipe != null) {
                showEditDialog();
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (currentRecipe != null) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Recept törlése")
                        .setMessage("Biztosan törölni szeretnéd a(z) " + currentRecipe.getName() + " receptet?")
                        .setPositiveButton("Törlés", (dialog, which) -> {
                            viewModel.deleteRecipe(currentRecipe);
                            Toast.makeText(requireContext(), "Recept törölve", Toast.LENGTH_SHORT).show();
                            getParentFragmentManager().popBackStack();
                        })
                        .setNegativeButton("Mégse", null)
                        .show();
            }
        });

        btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        return view;
    }

    private void bindRecipe() {
        if (currentRecipe == null) return;

        tvRecipeTitle.setText(currentRecipe.getName());
        tvRecipeMeta.setText(currentRecipe.getPrepTimeMinutes() + " perc | " + currentRecipe.getCategory());
        tvDescription.setText(currentRecipe.getDescription());
        servings = currentRecipe.getDefaultPortions() > 0 ? currentRecipe.getDefaultPortions() : 2;

        Glide.with(this)
                .load(currentRecipe.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(ivRecipeImage);

        updateServingsDisplay();
    }

    private void updateServingsDisplay() {
        tvServingsCount.setText(servings + " adag");
        tvIngredientsLabel.setText("Hozzávalók (" + servings + " adagra):");

        if (currentRecipe == null || currentRecipe.getIngredients() == null || currentRecipe.getIngredients().isEmpty()) {
            tvIngredients.setText("Nincs megadva hozzávaló.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        List<Ingredient> list = currentRecipe.getIngredients();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append("\n");
            sb.append(list.get(i).formatForPortions(servings));
        }
        tvIngredients.setText(sb.toString());
    }

    private void showEditDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.fragment_dialog_recipe_edit, null);

        EditText etEditTitle = dialogView.findViewById(R.id.etEditTitle);
        Spinner spEditCategory = dialogView.findViewById(R.id.spEditCategory);
        EditText etEditPrepTime = dialogView.findViewById(R.id.etEditPrepTime);
        EditText etEditImageUrl = dialogView.findViewById(R.id.etEditImageUrl);
        EditText etEditIngredients = dialogView.findViewById(R.id.etEditIngredients);
        EditText etEditDescription = dialogView.findViewById(R.id.etEditDescription);

        List<String> categories = Arrays.asList("Főétel", "Leves", "Desszert");
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );
        spEditCategory.setAdapter(catAdapter);
        int catIdx = categories.indexOf(currentRecipe.getCategory());
        if (catIdx >= 0) {
            spEditCategory.setSelection(catIdx);
        }

        etEditTitle.setText(currentRecipe.getName());
        etEditPrepTime.setText(String.valueOf(currentRecipe.getPrepTimeMinutes()));
        etEditImageUrl.setText(currentRecipe.getImageUrl());
        etEditDescription.setText(currentRecipe.getDescription());

        StringBuilder ingBuilder = new StringBuilder();
        if (currentRecipe.getIngredients() != null) {
            for (int i = 0; i < currentRecipe.getIngredients().size(); i++) {
                if (i > 0) ingBuilder.append("\n");
                ingBuilder.append(currentRecipe.getIngredients().get(i).toEditableLine(servings));
            }
        }
        etEditIngredients.setText(ingBuilder.toString());

        new AlertDialog.Builder(requireContext())
                .setTitle("Recept szerkesztése")
                .setView(dialogView)
                .setPositiveButton("Mentés", (dialog, which) -> {
                    String newTitle = etEditTitle.getText().toString().trim();
                    if (newTitle.isEmpty()) {
                        Toast.makeText(requireContext(), "A recept neve kötelező!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int prepTime = currentRecipe.getPrepTimeMinutes();
                    try {
                        String t = etEditPrepTime.getText().toString().trim();
                        if (!t.isEmpty()) prepTime = Integer.parseInt(t);
                    } catch (NumberFormatException ignored) {}

                    List<Ingredient> parsedIngredients = new ArrayList<>();
                    for (String line : etEditIngredients.getText().toString().split("\\r?\\n")) {
                        if (!line.trim().isEmpty()) {
                            parsedIngredients.add(Ingredient.parseLine(line, servings));
                        }
                    }

                    currentRecipe.setName(newTitle);
                    currentRecipe.setCategory(spEditCategory.getSelectedItem().toString());
                    currentRecipe.setPrepTimeMinutes(prepTime);
                    currentRecipe.setImageUrl(etEditImageUrl.getText().toString().trim());
                    currentRecipe.setDescription(etEditDescription.getText().toString().trim());
                    currentRecipe.setDefaultPortions(servings);
                    currentRecipe.setIngredients(parsedIngredients);

                    viewModel.updateRecipe(currentRecipe);
                    Toast.makeText(requireContext(), "Recept sikeresen frissítve!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Mégse", (dialog, which) -> dialog.dismiss())
                .show();
    }
}