package com.example.calculatorapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CurrencyConverterActivity extends AppCompatActivity {

    private TextView tvTopValue, tvBottomValue, tvLastUpdate;
    private boolean isTopActive = true;
    private String topValueStr = "0";
    private String bottomValueStr = "0";
    private boolean isInitialState = true;
    private String topCurrencyCode = "USD";
    private String bottomCurrencyCode = "INR";
    
    // Exchange rate: 1 USD = 95.181915 INR
    private double exchangeRate = 95.181915;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency_converter);

        Toolbar toolbar = findViewById(R.id.toolbarCurrency);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Currency converter");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTopValue = findViewById(R.id.tvTopValueCurrency);
        tvBottomValue = findViewById(R.id.tvBottomValueCurrency);
        tvLastUpdate = findViewById(R.id.tvLastUpdate);
        
        // Initial setup
        updateDisplays();
        updateTimestamp();
        
        // Refresh button
        findViewById(R.id.btnRefresh).setOnClickListener(v -> updateTimestamp());

        // Card Clicks
        tvTopValue = findViewById(R.id.tvTopValueCurrency);
        tvBottomValue = findViewById(R.id.tvBottomValueCurrency);
        tvLastUpdate = findViewById(R.id.tvLastUpdate);
        
        TextView tvTopCurrencyName = findViewById(R.id.tvTopCurrencyName);
        TextView tvBottomCurrencyName = findViewById(R.id.tvBottomCurrencyName);

        View.OnClickListener cardListener = v -> {
            isTopActive = (v.getId() == R.id.cardTopCurrency);
            tvTopValue.setTextColor(isTopActive ? android.graphics.Color.parseColor("#FF7043") : android.graphics.Color.parseColor("#000000"));
            tvBottomValue.setTextColor(!isTopActive ? android.graphics.Color.parseColor("#FF7043") : android.graphics.Color.parseColor("#000000"));
            isInitialState = true; // reset so they can overwrite the newly selected card too
        };

        findViewById(R.id.cardTopCurrency).setOnClickListener(cardListener);
        findViewById(R.id.cardBottomCurrency).setOnClickListener(cardListener);
        
        findViewById(R.id.btnTopCurrencySelector).setOnClickListener(v -> {
            CurrencySelectorBottomSheet bottomSheet = new CurrencySelectorBottomSheet();
            bottomSheet.setOnCurrencySelectedListener(item -> {
                topCurrencyCode = item.getCode();
                tvTopCurrencyName.setText(item.getName() + " " + item.getCode());
                // Simple placeholder logic for exchange rate change
                if (topCurrencyCode.equals("USD") && bottomCurrencyCode.equals("INR")) exchangeRate = 95.181915;
                else exchangeRate = 1.0;
                calculate();
            });
            bottomSheet.show(getSupportFragmentManager(), "CurrencySelector");
        });
        
        findViewById(R.id.btnBottomCurrencySelector).setOnClickListener(v -> {
            CurrencySelectorBottomSheet bottomSheet = new CurrencySelectorBottomSheet();
            bottomSheet.setOnCurrencySelectedListener(item -> {
                bottomCurrencyCode = item.getCode();
                tvBottomCurrencyName.setText(item.getName() + " " + item.getCode());
                // Simple placeholder logic for exchange rate change
                if (topCurrencyCode.equals("USD") && bottomCurrencyCode.equals("INR")) exchangeRate = 95.181915;
                else exchangeRate = 1.0;
                calculate();
            });
            bottomSheet.show(getSupportFragmentManager(), "CurrencySelector");
        });
        
        // Swap Button
        View swapButton = findViewById(R.id.btnSwapCurrency);
        if (swapButton != null) {
            View.OnClickListener swapListener = v -> {
                String tempCode = topCurrencyCode;
                topCurrencyCode = bottomCurrencyCode;
                bottomCurrencyCode = tempCode;
                
                CharSequence tempName = tvTopCurrencyName.getText();
                tvTopCurrencyName.setText(tvBottomCurrencyName.getText());
                tvBottomCurrencyName.setText(tempName);
                
                String tempVal = topValueStr;
                topValueStr = bottomValueStr;
                bottomValueStr = tempVal;
                
                if (topCurrencyCode.equals("USD") && bottomCurrencyCode.equals("INR")) exchangeRate = 95.181915;
                else if (topCurrencyCode.equals("INR") && bottomCurrencyCode.equals("USD")) exchangeRate = 1.0 / 95.181915;
                else exchangeRate = 1.0;
                
                isInitialState = true;
                calculate();
                updateDisplays();
            };
            swapButton.setOnClickListener(swapListener);
            ((View)swapButton.getParent()).setOnClickListener(swapListener);
        }

        // Keypad
        View.OnClickListener keyListener = v -> {
            String appendStr = "";
            if (v instanceof TextView) appendStr = ((TextView) v).getText().toString();
            
            String current = isTopActive ? topValueStr : bottomValueStr;
            
            if (v.getId() == R.id.btnDarkKeyAC) {
                topValueStr = "0";
                bottomValueStr = "0";
                isInitialState = false;
                updateDisplays();
                return;
            } else if (v.getId() == R.id.btnDarkKeyBack) {
                isInitialState = false;
                if (current.length() > 1) current = current.substring(0, current.length() - 1);
                else current = "0";
            } else if (v.getId() == R.id.btnDarkKeyDot) {
                if (isInitialState) {
                    current = "0.";
                    isInitialState = false;
                } else if (!current.contains(".")) {
                    current += ".";
                }
            } else {
                if (isInitialState) {
                    current = appendStr;
                    isInitialState = false;
                } else if (current.equals("0")) {
                    current = appendStr;
                } else {
                    current += appendStr;
                }
            }
            
            if (isTopActive) topValueStr = current;
            else bottomValueStr = current;
            
            calculate();
        };

        int[] keyIds = {R.id.btnDarkKey0, R.id.btnDarkKey1, R.id.btnDarkKey2, R.id.btnDarkKey3, R.id.btnDarkKey4, 
                        R.id.btnDarkKey5, R.id.btnDarkKey6, R.id.btnDarkKey7, R.id.btnDarkKey8, R.id.btnDarkKey9, 
                        R.id.btnDarkKey00, R.id.btnDarkKeyDot, R.id.btnDarkKeyAC, R.id.btnDarkKeyBack};
        for (int id : keyIds) {
            View view = findViewById(id);
            if (view != null) view.setOnClickListener(keyListener);
        }
    }

    private void updateTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd yyyy, hh:mm a", Locale.getDefault());
        String currentDateAndTime = sdf.format(new Date());
        tvLastUpdate.setText("Last update: " + currentDateAndTime);
    }

    private void updateDisplays() {
        tvTopValue.setText(formatWithCommas(topValueStr));
        tvBottomValue.setText(formatWithCommas(bottomValueStr));
    }

    private String formatWithCommas(String str) {
        if (str == null || str.isEmpty()) return "";
        try {
            String[] parts = str.split("\\.");
            long intPart = Long.parseLong(parts[0]);
            java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
            String formattedInt = df.format(intPart);
            if (parts.length > 1) {
                return formattedInt + "." + parts[1];
            } else if (str.endsWith(".")) {
                return formattedInt + ".";
            }
            return formattedInt;
        } catch (Exception e) {
            return str;
        }
    }

    private void calculate() {
        try {
            if (isTopActive) {
                if (topValueStr.isEmpty() || topValueStr.equals(".")) return;
                double topVal = Double.parseDouble(topValueStr);
                double bottomVal = topVal * exchangeRate;
                bottomValueStr = formatResult(bottomVal);
            } else {
                if (bottomValueStr.isEmpty() || bottomValueStr.equals(".")) return;
                double bottomVal = Double.parseDouble(bottomValueStr);
                double topVal = bottomVal / exchangeRate;
                topValueStr = formatResult(topVal);
            }
            updateDisplays();
        } catch (NumberFormatException ignored) {}
    }

    private String formatResult(double result) {
        if (result % 1 == 0) return String.valueOf((long) result);
        return String.format(Locale.US, "%.4f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
