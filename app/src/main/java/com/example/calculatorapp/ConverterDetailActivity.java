package com.example.calculatorapp;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.Locale;

public class ConverterDetailActivity extends AppCompatActivity {

    private TextView tvUnitFrom, tvUnitTo, tvValueFrom, tvValueTo;
    private LinearLayout cardFrom, cardTo;
    private TextView btnPlusMinus;

    private int currentCategory = UnitConverterActivity.CAT_LENGTH;
    private boolean isFromActive = true;
    private String inputFrom = "1";
    private String inputTo = "";

    private final String[] categoryNames = {"Currency", "Length", "Area", "Volume", "Weight", "Temperature", "Speed", "Pressure", "Power", "Number System"};

    private final String[] lengthUnits = {"Metre (m)", "Kilometre (km)", "Centimetre (cm)", "Millimetre (mm)", "Mile (mi)", "Yard (yd)", "Foot (ft)", "Inch (in)"};
    private final String[] weightUnits = {"Kilogram (kg)", "Gram (g)", "Milligram (mg)", "Pound (lb)", "Ounce (oz)"};
    private final String[] tempUnits = {"Degree Celsius (°C)", "Degree Fahrenheit (°F)", "Kelvin (K)"};
    private final String[] areaUnits = {"Square metre (m²)", "Hectare (ha)", "Square kilometre (km²)", "Acre (ac)", "Square foot (sq ft)"};
    private final String[] volumeUnits = {"Cubic metre (m³)", "Hectolitre (hl)", "Litre (l)", "Millilitre (ml)", "Gallon (gal)"};
    private final String[] speedUnits = {"Metre/second (m/s)", "Kilometre/hour (km/h)", "Mile/hour (mph)", "Foot/second (ft/s)"};
    private final String[] pressureUnits = {"Pascal (Pa)", "Hectopascal (hPa)", "Bar (bar)", "Atmosphere (atm)", "PSI (psi)"};
    private final String[] powerUnits = {"Watt (W)", "Kilowatt (kW)", "Horsepower (hp)", "Megawatt (MW)"};
    private final String[] numberSystemUnits = {"Decimal DEC", "Binary BIN", "Octal OCT", "Hexadecimal HEX"};

    private int fromIndex = 0;
    private int toIndex = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_converter_detail);

        if (getIntent() != null && getIntent().hasExtra("category")) {
            currentCategory = getIntent().getIntExtra("category", UnitConverterActivity.CAT_LENGTH);
        }

        Toolbar toolbar = findViewById(R.id.toolbarConverterDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(categoryNames[currentCategory] + " conversion");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvUnitFrom = findViewById(R.id.tvUnitFrom);
        tvUnitTo = findViewById(R.id.tvUnitTo);
        tvValueFrom = findViewById(R.id.tvValueFrom);
        tvValueTo = findViewById(R.id.tvValueTo);
        cardFrom = findViewById(R.id.cardFrom);
        cardTo = findViewById(R.id.cardTo);
        btnPlusMinus = findViewById(R.id.btnPlusMinus);

        setupCategory();

        cardFrom.setOnClickListener(v -> setActiveCard(true));
        cardTo.setOnClickListener(v -> setActiveCard(false));

        findViewById(R.id.layoutUnitFrom).setOnClickListener(v -> showUnitSelectionDialog(true));
        findViewById(R.id.layoutUnitTo).setOnClickListener(v -> showUnitSelectionDialog(false));

        setupKeypad();
        updateUI();
        calculate();
    }

    private void setupCategory() {
        String[] unitsToLoad = getUnitsForCategory();
        if (unitsToLoad.length > 1) {
            fromIndex = 0;
            toIndex = 1;
        }

        if (currentCategory == UnitConverterActivity.CAT_TEMPERATURE) {
            btnPlusMinus.setVisibility(View.VISIBLE);
        } else {
            btnPlusMinus.setVisibility(View.INVISIBLE);
        }
    }

    private String[] getUnitsForCategory() {
        switch (currentCategory) {
            case UnitConverterActivity.CAT_WEIGHT: return weightUnits;
            case UnitConverterActivity.CAT_TEMPERATURE: return tempUnits;
            case UnitConverterActivity.CAT_AREA: return areaUnits;
            case UnitConverterActivity.CAT_VOLUME: return volumeUnits;
            case UnitConverterActivity.CAT_SPEED: return speedUnits;
            case UnitConverterActivity.CAT_PRESSURE: return pressureUnits;
            case UnitConverterActivity.CAT_POWER: return powerUnits;
            case UnitConverterActivity.CAT_NUMBER_SYSTEM: return numberSystemUnits;
            case UnitConverterActivity.CAT_LENGTH:
            default: return lengthUnits;
        }
    }

    private void setActiveCard(boolean isFrom) {
        isFromActive = isFrom;
        if (isFrom) {
            tvValueFrom.setTextColor(Color.parseColor("#F4511E"));
            tvValueTo.setTextColor(Color.parseColor("#000000"));
        } else {
            tvValueFrom.setTextColor(Color.parseColor("#000000"));
            tvValueTo.setTextColor(Color.parseColor("#F4511E"));
        }
    }

    private void showUnitSelectionDialog(boolean isFrom) {
        String[] units = getUnitsForCategory();
        new AlertDialog.Builder(this)
                .setItems(units, (dialog, which) -> {
                    if (isFrom) {
                        fromIndex = which;
                    } else {
                        toIndex = which;
                    }
                    updateUI();
                    calculate();
                })
                .show();
    }

    private void setupKeypad() {
        View.OnClickListener listener = v -> {
            String text = ((TextView) v).getText().toString();
            handleInput(text);
        };

        int[] ids = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btn00, R.id.btnDot};
        for (int id : ids) {
            findViewById(id).setOnClickListener(listener);
        }

        findViewById(R.id.btnAC).setOnClickListener(v -> {
            if (isFromActive) {
                inputFrom = "0";
            } else {
                inputTo = "0";
            }
            calculate();
        });

        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            String current = isFromActive ? inputFrom : inputTo;
            if (current.length() > 1) {
                current = current.substring(0, current.length() - 1);
            } else {
                current = "0";
            }
            if (isFromActive) inputFrom = current;
            else inputTo = current;
            calculate();
        });

        btnPlusMinus.setOnClickListener(v -> {
            String current = isFromActive ? inputFrom : inputTo;
            if (current.equals("0") || current.isEmpty()) return;
            if (current.startsWith("-")) {
                current = current.substring(1);
            } else {
                current = "-" + current;
            }
            if (isFromActive) inputFrom = current;
            else inputTo = current;
            calculate();
        });
    }

    private void handleInput(String val) {
        String current = isFromActive ? inputFrom : inputTo;
        if (current.equals("0") && !val.equals(".")) {
            current = val;
        } else {
            if (val.equals(".") && current.contains(".")) return;
            current += val;
        }

        if (isFromActive) {
            inputFrom = current;
        } else {
            inputTo = current;
        }
        calculate();
    }

    private void updateUI() {
        String[] units = getUnitsForCategory();
        tvUnitFrom.setText(units[fromIndex]);
        tvUnitTo.setText(units[toIndex]);
    }

    private void calculate() {
        String inputStr = isFromActive ? inputFrom : inputTo;
        tvValueFrom.setText(inputFrom.isEmpty() ? "0" : inputFrom);
        tvValueTo.setText(inputTo.isEmpty() ? "0" : inputTo);

        if (inputStr.isEmpty() || inputStr.equals(".") || inputStr.equals("-")) {
            if (isFromActive) tvValueTo.setText("0");
            else tvValueFrom.setText("0");
            return;
        }

        if (currentCategory == UnitConverterActivity.CAT_NUMBER_SYSTEM) {
            // Simplified for now
            return;
        }

        try {
            double input = Double.parseDouble(inputStr);
            double baseValue;
            double result = 0;

            int sourceIndex = isFromActive ? fromIndex : toIndex;
            int targetIndex = isFromActive ? toIndex : fromIndex;

            switch (currentCategory) {
                case UnitConverterActivity.CAT_LENGTH: {
                    double[] f = {1.0, 1000.0, 0.01, 0.001, 1609.34, 0.9144, 0.3048, 0.0254};
                    baseValue = input * f[sourceIndex];
                    result = baseValue / f[targetIndex];
                    break;
                }
                case UnitConverterActivity.CAT_WEIGHT: {
                    double[] f = {1.0, 0.001, 0.000001, 0.453592, 0.0283495};
                    baseValue = input * f[sourceIndex];
                    result = baseValue / f[targetIndex];
                    break;
                }
                case UnitConverterActivity.CAT_TEMPERATURE: {
                    double celsius;
                    if (sourceIndex == 0) celsius = input;
                    else if (sourceIndex == 1) celsius = (input - 32) * 5 / 9.0;
                    else celsius = input - 273.15;
                    
                    if (targetIndex == 0) result = celsius;
                    else if (targetIndex == 1) result = celsius * 9 / 5.0 + 32;
                    else result = celsius + 273.15;
                    break;
                }
                case UnitConverterActivity.CAT_AREA: {
                    double[] f = {1.0, 10000.0, 1000000.0, 4046.86, 0.092903};
                    baseValue = input * f[sourceIndex];
                    result = baseValue / f[targetIndex];
                    break;
                }
                case UnitConverterActivity.CAT_VOLUME: {
                    double[] f = {1000.0, 100.0, 1.0, 0.001, 3.78541};
                    baseValue = input * f[sourceIndex];
                    result = baseValue / f[targetIndex];
                    break;
                }
                case UnitConverterActivity.CAT_SPEED: {
                    double[] f = {1.0, 0.277778, 0.44704, 0.3048};
                    baseValue = input * f[sourceIndex];
                    result = baseValue / f[targetIndex];
                    break;
                }
                case UnitConverterActivity.CAT_PRESSURE: {
                    double[] f = {1.0, 100.0, 100000.0, 101325.0, 6894.76};
                    baseValue = input * f[sourceIndex];
                    result = baseValue / f[targetIndex];
                    break;
                }
                case UnitConverterActivity.CAT_POWER: {
                    double[] f = {1.0, 1000.0, 745.7, 1000000.0};
                    baseValue = input * f[sourceIndex];
                    result = baseValue / f[targetIndex];
                    break;
                }
                default: break;
            }

            String formattedResult;
            if (result % 1 == 0 && Math.abs(result) < 1e10) {
                formattedResult = String.valueOf((long) result);
            } else {
                formattedResult = String.format(Locale.US, "%.7f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
            }

            if (isFromActive) {
                inputTo = formattedResult;
                tvValueTo.setText(inputTo);
            } else {
                inputFrom = formattedResult;
                tvValueFrom.setText(inputFrom);
            }

        } catch (Exception e) {
            if (isFromActive) tvValueTo.setText("Error");
            else tvValueFrom.setText("Error");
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
