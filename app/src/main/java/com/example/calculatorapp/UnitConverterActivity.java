package com.example.calculatorapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class UnitConverterActivity extends AppCompatActivity {

    // Category constants
    public static final int CAT_CURRENCY = 0;
    public static final int CAT_LENGTH = 1;
    public static final int CAT_AREA = 2;
    public static final int CAT_VOLUME = 3;
    public static final int CAT_WEIGHT = 4;
    public static final int CAT_TEMPERATURE = 5;
    public static final int CAT_SPEED = 6;
    public static final int CAT_PRESSURE = 7;
    public static final int CAT_POWER = 8;
    public static final int CAT_NUMBER_SYSTEM = 9;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unit_converter);

        Toolbar toolbar = findViewById(R.id.toolbarConverter);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Unit converter");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Menu card click listeners
        int[] menuIds = {
            R.id.menuCurrency,
            R.id.menuLength,
            R.id.menuArea,
            R.id.menuVolume,
            R.id.menuWeight,
            R.id.menuTemperature,
            R.id.menuSpeed,
            R.id.menuPressure,
            R.id.menuPower,
            R.id.menuNumberSystem
        };

        int[] categories = {
            CAT_CURRENCY,
            CAT_LENGTH,
            CAT_AREA,
            CAT_VOLUME,
            CAT_WEIGHT,
            CAT_TEMPERATURE,
            CAT_SPEED,
            CAT_PRESSURE,
            CAT_POWER,
            CAT_NUMBER_SYSTEM
        };

        for (int i = 0; i < menuIds.length; i++) {
            final int category = categories[i];
            View card = findViewById(menuIds[i]);
            if (card != null) {
                card.setOnClickListener(v -> {
                    // Currency opens CurrencyConverterActivity
                    if (category == CAT_CURRENCY) {
                        startActivity(new Intent(this, CurrencyConverterActivity.class));
                    } else {
                        Intent intent = new Intent(this, ConverterDetailActivity.class);
                        intent.putExtra("category", category);
                        startActivity(intent);
                    }
                });
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
