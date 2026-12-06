
package com.example.myweightjourney_savannahpierce;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class SmsNotificationsActivity extends AppCompatActivity {

    private EditText editPhoneNumber;
    private EditText editGoalWeight;
    private TextView textPermissionStatus;

    private Button buttonAllowSms;
    private Button buttonDeclineSms;
    private Button buttonBackToTracker;

    private String username;
    private SharedPreferences preferences;

    private ActivityResultLauncher<String> smsPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms_notifications);

        editPhoneNumber = findViewById(R.id.editPhoneNumber);
        editGoalWeight = findViewById(R.id.editGoalWeight);
        textPermissionStatus =
                findViewById(R.id.textPermissionStatus);

        buttonAllowSms = findViewById(R.id.buttonAllowSms);
        buttonDeclineSms = findViewById(R.id.buttonDeclineSms);
        buttonBackToTracker =
                findViewById(R.id.buttonBackToTracker);

        username = getIntent().getStringExtra("username");

        if (username == null || username.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Unable to identify the logged-in user.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // Use the same preferences as WeightTrackerActivity.
        preferences = getSharedPreferences(
                "sms_settings_" + username,
                MODE_PRIVATE
        );

        loadSavedSettings();

        // Handle Android's SMS permission request.
        smsPermissionLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        isGranted -> {

                            if (isGranted) {
                                saveNotificationSettings(true);

                                Toast.makeText(
                                        this,
                                        "SMS notifications enabled.",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {
                                saveNotificationSettings(false);

                                Toast.makeText(
                                        this,
                                        "SMS permission denied.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                            updatePermissionStatus();
                        }
                );

        // Enable SMS notifications only when requested.
        buttonAllowSms.setOnClickListener(
                view -> requestSmsPermission()
        );

        // Disable notifications without deleting the goal.
        buttonDeclineSms.setOnClickListener(view -> {

            savePhoneNumber();

            preferences.edit()
                    .putBoolean("notifications_enabled", false)
                    .apply();

            updatePermissionStatus();

            Toast.makeText(
                    this,
                    "SMS notifications disabled.",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Save valid changes and return to the tracker.
        buttonBackToTracker.setOnClickListener(view -> {

            savePhoneNumber();

            if (!saveGoalIfValid()) {
                return;
            }

            Intent intent = new Intent(
                    SmsNotificationsActivity.this,
                    WeightTrackerActivity.class
            );

            intent.putExtra("username", username);

            startActivity(intent);
            finish();
        });

        updatePermissionStatus();
    }

    /**
     * Restore previously saved settings.
     */
    private void loadSavedSettings() {

        String savedPhone = preferences.getString(
                "phone_number",
                ""
        );

        String savedGoal = preferences.getString(
                "goal_weight",
                ""
        );

        editPhoneNumber.setText(savedPhone);

        if (WeightValidator.validateWeight(savedGoal) == null) {
            editGoalWeight.setText(savedGoal);
        } else {
            editGoalWeight.setText("");
        }
    }

    /**
     * Save the phone number independently of the goal.
     */
    private void savePhoneNumber() {

        String phoneNumber =
                editPhoneNumber.getText()
                        .toString().trim();

        preferences.edit()
                .putString("phone_number", phoneNumber)
                .apply();
    }

    /**
     * Save the goal only if it is valid.
     *
     * An empty goal field does not erase an existing goal.
     * Invalid nonempty values are rejected.
     */
    private boolean saveGoalIfValid() {

        String goalText =
                editGoalWeight.getText()
                        .toString().trim();

        if (goalText.isEmpty()) {
            return true;
        }

        String validationError =
                WeightValidator.validateWeight(goalText);

        if (validationError != null) {

            editGoalWeight.setError(validationError);
            editGoalWeight.requestFocus();

            return false;
        }

        preferences.edit()
                .putString("goal_weight", goalText)
                .putBoolean("goal_prompt_shown", true)
                .apply();

        return true;
    }

    /**
     * Validate the settings required for SMS.
     */
    private boolean validateSettings() {

        String phoneNumber =
                editPhoneNumber.getText()
                        .toString().trim();

        String goalText =
                editGoalWeight.getText()
                        .toString().trim();

        if (phoneNumber.isEmpty()) {

            editPhoneNumber.setError(
                    "Please enter a phone number."
            );

            editPhoneNumber.requestFocus();
            return false;
        }

        String validationError =
                WeightValidator.validateWeight(goalText);

        if (validationError != null) {

            editGoalWeight.setError(validationError);
            editGoalWeight.requestFocus();

            return false;
        }

        return true;
    }

    /**
     * Request permission to send SMS notifications.
     */
    private void requestSmsPermission() {

        if (!validateSettings()) {
            return;
        }

        savePhoneNumber();

        if (!saveGoalIfValid()) {
            return;
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED) {

            saveNotificationSettings(true);
            updatePermissionStatus();

            Toast.makeText(
                    this,
                    "SMS notifications are enabled.",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            smsPermissionLauncher.launch(
                    Manifest.permission.SEND_SMS
            );
        }
    }

    /**
     * Save the notification preference without
     * overwriting the user's goal weight.
     */
    private void saveNotificationSettings(boolean enabled) {

        preferences.edit()
                .putBoolean("notifications_enabled", enabled)
                .apply();
    }

    /**
     * Display the current SMS notification status.
     */
    private void updatePermissionStatus() {

        boolean permissionGranted =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.SEND_SMS
                ) == PackageManager.PERMISSION_GRANTED;

        boolean notificationsEnabled =
                preferences.getBoolean(
                        "notifications_enabled",
                        false
                );

        if (permissionGranted && notificationsEnabled) {

            textPermissionStatus.setText(
                    "SMS notifications are enabled."
            );

        } else if (permissionGranted) {

            textPermissionStatus.setText(
                    "SMS permission is available, but " +
                            "notifications are currently disabled."
            );

        } else {

            textPermissionStatus.setText(
                    "SMS permission is not enabled."
            );
        }
    }
}
