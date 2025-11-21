package com.pdfmanagerai.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.pdfmanagerai.R;

/**
 * Activity for managing app settings and preferences.
 */
public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences preferences;
    private Spinner languageSpinner;
    private Spinner themeSpinner;
    private Switch ocrSwitch;
    private Switch autoProcessSwitch;
    private TextView versionTextView;
    private TextView storageTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Setup toolbar
        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize SharedPreferences
        preferences = getSharedPreferences("app_preferences", MODE_PRIVATE);

        // Initialize UI elements
        languageSpinner = findViewById(R.id.language_spinner);
        themeSpinner = findViewById(R.id.theme_spinner);
        ocrSwitch = findViewById(R.id.ocr_switch);
        autoProcessSwitch = findViewById(R.id.auto_process_switch);
        versionTextView = findViewById(R.id.version_text);
        storageTextView = findViewById(R.id.storage_text);

        // Setup language spinner
        ArrayAdapter<CharSequence> languageAdapter = ArrayAdapter.createFromResource(
                this, R.array.language_entries, android.R.layout.simple_spinner_item);
        languageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(languageAdapter);

        // Setup theme spinner
        ArrayAdapter<CharSequence> themeAdapter = ArrayAdapter.createFromResource(
                this, R.array.theme_entries, android.R.layout.simple_spinner_item);
        themeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        themeSpinner.setAdapter(themeAdapter);

        // Load preferences
        loadPreferences();

        // Setup listeners
        languageSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                saveLanguagePreference(position);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        themeSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                saveThemePreference(position);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        ocrSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveOCRPreference(isChecked);
            Toast.makeText(this, "OCR " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        autoProcessSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveAutoProcessPreference(isChecked);
            Toast.makeText(this, "Auto-process " + (isChecked ? "enabled" : "disabled"), Toast.LENGTH_SHORT).show();
        });

        // Display version and storage info
        updateVersionInfo();
        updateStorageInfo();
    }

    /**
     * Load preferences from SharedPreferences.
     */
    private void loadPreferences() {
        int languageIndex = preferences.getInt("language", 0);
        int themeIndex = preferences.getInt("theme", 0);
        boolean ocrEnabled = preferences.getBoolean("ocr_enabled", true);
        boolean autoProcess = preferences.getBoolean("auto_process", true);

        languageSpinner.setSelection(languageIndex);
        themeSpinner.setSelection(themeIndex);
        ocrSwitch.setChecked(ocrEnabled);
        autoProcessSwitch.setChecked(autoProcess);
    }

    /**
     * Save language preference.
     */
    private void saveLanguagePreference(int index) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt("language", index);
        editor.apply();
    }

    /**
     * Save theme preference.
     */
    private void saveThemePreference(int index) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt("theme", index);
        editor.apply();
    }

    /**
     * Save OCR preference.
     */
    private void saveOCRPreference(boolean enabled) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("ocr_enabled", enabled);
        editor.apply();
    }

    /**
     * Save auto-process preference.
     */
    private void saveAutoProcessPreference(boolean enabled) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("auto_process", enabled);
        editor.apply();
    }

    /**
     * Update version information.
     */
    private void updateVersionInfo() {
        String version = "1.0.0";
        versionTextView.setText("Version: " + version);
    }

    /**
     * Update storage information.
     */
    private void updateStorageInfo() {
        java.io.File documentsDir = getFilesDir();
        long availableSpace = documentsDir.getFreeSpace();
        long totalSpace = documentsDir.getTotalSpace();
        long usedSpace = totalSpace - availableSpace;

        String storageInfo = String.format("Storage: %.2f MB / %.2f MB used",
                usedSpace / (1024.0 * 1024.0),
                totalSpace / (1024.0 * 1024.0));
        storageTextView.setText(storageInfo);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
