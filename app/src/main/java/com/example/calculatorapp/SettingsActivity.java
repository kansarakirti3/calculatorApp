package com.example.calculatorapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Html;
import android.text.Spanned;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private SwitchCompat switchSound;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences("CalcPrefs", MODE_PRIVATE);
        boolean isSoundEnabled = prefs.getBoolean("button_sound", true);

        switchSound = findViewById(R.id.switchSound);
        switchSound.setChecked(isSoundEnabled);

        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("button_sound", isChecked).apply();
        });

        // Location Permission
        View rowLocationPermission = findViewById(R.id.rowLocationPermission);
        if (rowLocationPermission != null) {
            rowLocationPermission.setOnClickListener(v -> {
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                Uri uri = Uri.fromParts("package", getPackageName(), null);
                intent.setData(uri);
                startActivity(intent);
            });
        }

        // Description Click
        View rowDescription = findViewById(R.id.rowDescription);
        if (rowDescription != null) {
            rowDescription.setOnClickListener(v -> showStyledDialog(
                "App Description",
                Html.fromHtml(
                    "<b>Calculator</b> is designed for ultra-fast, smooth, and precise calculations.<br/><br/>" +
                    "<b>Key Highlights:</b><br/>" +
                    "• Instant response with zero latency.<br/>" +
                    "• Clean, modern Android Material interface.<br/>" +
                    "• High-precision arithmetic engine.<br/>" +
                    "• Seamless switching between basic and scientific tools.",
                    Html.FROM_HTML_MODE_LEGACY
                )
            ));
        }

        // Features Click
        View rowFeatures = findViewById(R.id.rowFeatures);
        if (rowFeatures != null) {
            rowFeatures.setOnClickListener(v -> showStyledDialog(
                "App Features",
                Html.fromHtml(
                    "Discover the features built into <b>Calculator</b>:<br/><br/>" +
                    "• <b>Basic Math:</b> Addition, Subtraction, Multiplication, Division, and Percentages.<br/>" +
                    "• <b>Scientific Calculations:</b> Trigonometry (sin, cos, tan), Logarithms, Powers, and Square Roots.<br/>" +
                    "• <b>Unit Converter:</b> Length, Area, Weight, Speed, Temperature, and Volume conversions.<br/>" +
                    "• <b>Currency Converter:</b> Quick exchange rate conversions.<br/>" +
                    "• <b>Inline History:</b> Easily review past calculations.",
                    Html.FROM_HTML_MODE_LEGACY
                )
            ));
        }

        // Privacy Policy Click
        View rowPrivacyPolicy = findViewById(R.id.rowPrivacyPolicy);
        if (rowPrivacyPolicy != null) {
            rowPrivacyPolicy.setOnClickListener(v -> showStyledDialog(
                "Privacy Policy",
                Html.fromHtml(
                    "Your privacy is our top priority.<br/><br/>" +
                    "• <b>Zero Data Collection:</b> We do not track, collect, store, or transmit your personal data.<br/>" +
                    "• <b>Local Data Storage:</b> All your calculation history and settings remain safely stored on your local device.<br/>" +
                    "• <b>No Ad Tracking:</b> No user profiling, location tracking, or invasive telemetry.<br/>" +
                    "• <b>System Security:</b> Compliant with standard Android security standards.",
                    Html.FROM_HTML_MODE_LEGACY
                )
            ));
        }

        // Terms & Conditions Click
        View rowTermsConditions = findViewById(R.id.rowTermsConditions);
        if (rowTermsConditions != null) {
            rowTermsConditions.setOnClickListener(v -> showStyledDialog(
                "Terms & Conditions",
                Html.fromHtml(
                    "By using the <b>Calculator</b> app, you agree to these standard terms:<br/><br/>" +
                    "• <b>License:</b> Granted a free, personal, non-exclusive license to use the app on your Android device.<br/>" +
                    "• <b>Permitted Use:</b> Designed for personal, educational, and professional calculation tasks.<br/>" +
                    "• <b>Disclaimer:</b> Calculations are provided 'as is'. Please double-check critical financial or engineering calculations.<br/>" +
                    "• <b>Updates:</b> Continuous enhancements to provide maximum speed and stability.",
                    Html.FROM_HTML_MODE_LEGACY
                )
            ));
        }

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    private void showStyledDialog(String title, Spanned message) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_info, null);
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvDialogMessage);
        View btnClose = dialogView.findViewById(R.id.btnDialogClose);

        tvTitle.setText(title);
        tvMessage.setText(message);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
