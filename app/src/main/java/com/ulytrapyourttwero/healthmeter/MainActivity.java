package com.ulytrapyourttwero.healthmeter;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.view.MenuItem;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // default
        getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, new BMIFragment()).commit();

        bottomNav.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selected = null;
                int id = item.getItemId();
                if (id == R.id.nav_bmi) selected = new BMIFragment();
                else if (id == R.id.nav_ideal) selected = new IdealFragment();
                else if (id == R.id.nav_water) selected = new WaterFragment();
                else if (id == R.id.nav_calorie) selected = new CalorieFragment();

                if (selected != null) {
                    getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, selected).commit();
                    return true;
                }
                return false;
            }
        });
    }
}
