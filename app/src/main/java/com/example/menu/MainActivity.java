package com.example.menu;

import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.menu.databinding.ActivityMainBinding;
import com.example.receptszerkeszts.RecipeDetailFragment;
import com.example.receptbongeszo.RecipeBrowserFragment;

import java.io.PrintWriter;
import java.io.StringWriter;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Belépéskor a Főoldal nyílik meg
        if (savedInstanceState == null) {
            binding.bottomNavigationView.setSelectedItemId(R.id.nav_home);
            loadFragment(new HomeFragment());
        }

            binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_recipes) {
                loadFragment(new ReceptekFragment());
                return true;
            } else if (id == R.id.nav_planner) {
                loadFragment(new PlannerFragment());
                return true;
            } else if (id == R.id.nav_recipes) {
                loadFragment(new RecipeBrowserFragment());
                return true;
            } else if (id == R.id.nav_shopping_list) {
                loadFragment(new ShoppingListFragment());
                return true;
            }
            return false;
        });
    }

    public void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.nav_host_container, fragment)
                .commit();
    }
}