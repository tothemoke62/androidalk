package com.example.receptbongeszo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.menu.MainActivity;
import com.example.menu.R;
import com.example.menu.SharedViewModel;
import com.example.receptszerkeszts.RecipeDetailFragment;

import java.util.ArrayList;

public class RecipeBrowserFragment extends Fragment {

    private RecipeAdapter adapter;
    private SharedViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_recipe_browser, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rvRecipes = view.findViewById(R.id.rvRecipes);
        rvRecipes.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new RecipeAdapter(new ArrayList<>(), recipe -> {
            RecipeDetailFragment detailFragment = RecipeDetailFragment.newInstance(recipe.getId());

            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_container, detailFragment)
                    .addToBackStack(null)
                    .commit();
        });
        rvRecipes.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        viewModel.getAvailableRecipes().observe(getViewLifecycleOwner(), recipes -> {
            if (recipes != null) {
                adapter.update(recipes);
            }
        });
    }
}