
package com.example.myweightjourney_savannahpierce;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Main weight tracking dashboard.
 *
 * Developer: Savannah Pierce
 * Course: CS 499 - Computer Science Capstone
 * Category: Software Design and Engineering
 *
 * Supports weight management, progress calculations,
 * goal tracking, user-specific records, SMS notifications,
 * and historical weight trend visualization.
 */
public class WeightTrackerActivity extends AppCompatActivity {

    private EditText editEntryDate;
    private EditText editEntryWeight;

    private Button buttonAddWeight;
    private Button buttonOpenNotifications;
    private Button buttonSetGoal;

    private TableLayout tableWeightHistory;

    private TextView textCurrentWeight;
    private TextView textGoalWeightSummary;
    private TextView textGoalProgress;
    private TextView textProgressSummary;

    // Final enhancement: reusable weight trend visualization.
    private WeightTrendView weightTrendView;

    private DatabaseHelper databaseHelper;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weight_tracker);

        editEntryDate = findViewById(R.id.editEntryDate);
        editEntryWeight = findViewById(R.id.editEntryWeight);

        buttonAddWeight = findViewById(R.id.buttonAddWeight);
        buttonOpenNotifications =
                findViewById(R.id.buttonOpenNotifications);
        buttonSetGoal = findViewById(R.id.buttonSetGoal);

        tableWeightHistory =
                findViewById(R.id.tableWeightHistory);

        textCurrentWeight =
                findViewById(R.id.textCurrentWeight);
        textGoalWeightSummary =
                findViewById(R.id.textGoalWeightSummary);
        textGoalProgress =
                findViewById(R.id.textGoalProgress);
        textProgressSummary =
                findViewById(R.id.textProgressSummary);

        // Connect the custom chart to the XML layout.
        weightTrendView =
                findViewById(R.id.weightTrendView);

        databaseHelper = new DatabaseHelper(this);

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

        buttonAddWeight.setOnClickListener(
                view -> addWeightEntry()
        );

        buttonSetGoal.setOnClickListener(
                view -> showGoalDialog()
        );

        buttonOpenNotifications.setOnClickListener(view -> {
            Intent intent = new Intent(
                    WeightTrackerActivity.this,
                    SmsNotificationsActivity.class
            );

            intent.putExtra("username", username);
            startActivity(intent);
        });

        refreshWeightData();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null
                && username != null
                && !username.trim().isEmpty()) {
            updateGoalSummary();
        }
    }

    /**
     * Refresh the history table, progress summary,
     * weight trend chart, and goal information.
     */
    private void refreshWeightData() {

        displayWeightEntries();

        // Retrieve records once for the progress and chart.
        List<WeightProgressCalculator.WeightEntry> entries =
                getWeightEntries();

        WeightProgressCalculator.ProgressSummary summary =
                WeightProgressCalculator.calculateProgress(entries);

        updateProgressSummary(summary);

        // Refresh the visualization using the same records.
        weightTrendView.setEntries(entries);

        updateGoalSummary(summary);
    }

    /**
     * Retrieve weight records belonging to the current user.
     * Preserve the database's newest-first record ordering.
     */
    private List<WeightProgressCalculator.WeightEntry>
    getWeightEntries() {

        List<WeightProgressCalculator.WeightEntry> entries =
                new ArrayList<>();

        Cursor cursor = databaseHelper.getWeights(username);

        if (cursor != null) {
            try {
                int dateIndex =
                        cursor.getColumnIndexOrThrow("date");

                int weightIndex =
                        cursor.getColumnIndexOrThrow("weight");

                while (cursor.moveToNext()) {

                    String date =
                            cursor.getString(dateIndex);

                    double weight =
                            cursor.getDouble(weightIndex);

                    entries.add(
                            new WeightProgressCalculator.WeightEntry(
                                    date,
                                    weight
                            )
                    );
                }

            } finally {
                cursor.close();
            }
        }

        return entries;
    }

    // Access the same goal settings used by SMS notifications.
    private SharedPreferences getGoalPreferences() {
        return getSharedPreferences(
                "sms_settings_" + username,
                MODE_PRIVATE
        );
    }

    // Check whether the user already has weight entries.
    private boolean hasWeightEntries() {

        Cursor cursor = databaseHelper.getWeights(username);

        if (cursor == null) {
            return false;
        }

        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    // Add a new weight entry.
    private void addWeightEntry() {

        String date = editEntryDate.getText()
                .toString().trim();

        String weightText = editEntryWeight.getText()
                .toString().trim();

        if (!isValidDate(date)) {
            editEntryDate.setError(
                    "Enter a valid date (MM/DD/YYYY)."
            );
            editEntryDate.requestFocus();
            return;
        }

        String validationError =
                WeightValidator.validateWeight(weightText);

        if (validationError != null) {
            editEntryWeight.setError(validationError);
            editEntryWeight.requestFocus();
            return;
        }

        double weight = Double.parseDouble(weightText);

        boolean firstEntry = !hasWeightEntries();

        boolean added = databaseHelper.addWeight(
                username,
                date,
                weight
        );

        if (added) {
            Toast.makeText(
                    this,
                    "Weight entry added!",
                    Toast.LENGTH_SHORT
            ).show();

            // Refresh all dashboard components.
            refreshWeightData();

            checkGoalAndSendSms(weight);

            editEntryDate.setText("");
            editEntryWeight.setText("");

            if (firstEntry) {
                offerGoalAfterFirstEntry();
            }

        } else {
            Toast.makeText(
                    this,
                    "Unable to add weight entry.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Validate dates in MM/DD/YYYY format.
    private boolean isValidDate(String dateText) {

        if (dateText == null ||
                !dateText.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "MM/dd/yyyy",
                        Locale.US
                );

        format.setLenient(false);

        try {
            Date parsedDate = format.parse(dateText);

            return parsedDate != null &&
                    format.format(parsedDate).equals(dateText);

        } catch (ParseException exception) {
            return false;
        }
    }

    // Calculate progress using the reusable calculator.
    private WeightProgressCalculator.ProgressSummary
    calculateCurrentProgress() {

        return WeightProgressCalculator.calculateProgress(
                getWeightEntries()
        );
    }

    /**
     * Display starting weight, current weight,
     * total change, and the number of valid entries.
     */
    private void updateProgressSummary(
            WeightProgressCalculator.ProgressSummary summary
    ) {

        if (summary.entryCount == 0) {

            textCurrentWeight.setText(
                    "Current Weight: No entries yet"
            );

            textProgressSummary.setText(
                    "Progress: Add a weight entry to begin."
            );

            return;
        }

        textCurrentWeight.setText(
                String.format(
                        Locale.US,
                        "Current Weight: %.1f lbs",
                        summary.currentWeight
                )
        );

        String changeDescription;

        if (summary.totalChange < 0) {
            changeDescription = String.format(
                    Locale.US,
                    "Lost %.1f lbs",
                    Math.abs(summary.totalChange)
            );

        } else if (summary.totalChange > 0) {
            changeDescription = String.format(
                    Locale.US,
                    "Gained %.1f lbs",
                    summary.totalChange
            );

        } else {
            changeDescription = "No weight change";
        }

        String progressText = String.format(
                Locale.US,
                "Starting Weight: %.1f lbs\n" +
                        "Total Change: %s\n" +
                        "Recorded Entries: %d",
                summary.startingWeight,
                changeDescription,
                summary.entryCount
        );

        textProgressSummary.setText(progressText);
    }

    // Offer goal setup after the first saved weight entry.
    private void offerGoalAfterFirstEntry() {

        SharedPreferences preferences =
                getGoalPreferences();

        String savedGoal = preferences.getString(
                "goal_weight",
                ""
        );

        if (WeightValidator.validateWeight(savedGoal) == null) {
            return;
        }

        if (preferences.getBoolean(
                "goal_prompt_shown",
                false
        )) {
            return;
        }

        preferences.edit()
                .putBoolean("goal_prompt_shown", true)
                .apply();

        new AlertDialog.Builder(this)
                .setTitle("Set Your Goal Weight")
                .setMessage(
                        "Your first weight entry is saved! " +
                                "Would you like to set a goal weight now?"
                )
                .setPositiveButton(
                        "Set Goal",
                        (dialog, which) -> showGoalDialog()
                )
                .setNegativeButton(
                        "Not Now",
                        null
                )
                .show();
    }

    // Display a popup for setting or editing a goal.
    private void showGoalDialog() {

        SharedPreferences preferences =
                getGoalPreferences();

        String savedGoal = preferences.getString(
                "goal_weight",
                ""
        );

        EditText goalInput = new EditText(this);
        goalInput.setHint("Goal weight in lbs");

        goalInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        if (savedGoal != null &&
                WeightValidator.validateWeight(savedGoal) == null) {

            goalInput.setText(savedGoal);
            goalInput.setSelection(goalInput.length());
        }

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (
                24 * getResources()
                        .getDisplayMetrics().density
        );

        container.setPadding(
                padding,
                padding,
                padding,
                padding
        );

        container.addView(goalInput);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Set / Edit Goal Weight")
                        .setMessage(
                                "Enter the weight you would " +
                                        "like to reach."
                        )
                        .setView(container)
                        .setPositiveButton("Save Goal", null)
                        .setNegativeButton("Cancel", null)
                        .create();

        dialog.setOnShowListener(dialogInterface -> {

            Button saveButton = dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            );

            saveButton.setOnClickListener(view -> {

                String goalText = goalInput.getText()
                        .toString().trim();

                String validationError =
                        WeightValidator.validateWeight(goalText);

                if (validationError != null) {
                    goalInput.setError(validationError);
                    goalInput.requestFocus();
                    return;
                }

                preferences.edit()
                        .putString("goal_weight", goalText)
                        .putBoolean("goal_prompt_shown", true)
                        .apply();

                updateGoalSummary();

                Toast.makeText(
                        this,
                        "Goal weight saved!",
                        Toast.LENGTH_SHORT
                ).show();

                dialog.dismiss();
            });
        });

        dialog.show();
    }

    /**
     * Refresh goal information independently when returning
     * from notification settings or editing a goal.
     */
    private void updateGoalSummary() {

        updateGoalSummary(calculateCurrentProgress());
    }

    /**
     * Reuse an existing progress summary during a complete
     * dashboard refresh to avoid redundant database queries.
     */
    private void updateGoalSummary(
            WeightProgressCalculator.ProgressSummary summary
    ) {

        String goalText = getGoalPreferences().getString(
                "goal_weight",
                ""
        );

        if (WeightValidator.validateWeight(goalText) != null) {

            textGoalWeightSummary.setText(
                    "Goal Weight: Not set"
            );

            textGoalProgress.setText(
                    "Set a goal to track your progress."
            );

            return;
        }

        double goal = Double.parseDouble(goalText);

        textGoalWeightSummary.setText(
                String.format(
                        Locale.US,
                        "Goal Weight: %.1f lbs",
                        goal
                )
        );

        if (summary.entryCount == 0) {

            textGoalProgress.setText(
                    "Add a weight entry to measure " +
                            "progress toward your goal."
            );

            return;
        }

        double remaining = summary.currentWeight - goal;

        if (Math.abs(remaining) < 0.000001) {

            textGoalProgress.setText(
                    "You've reached your goal weight!"
            );

        } else if (remaining > 0) {

            textGoalProgress.setText(
                    String.format(
                            Locale.US,
                            "%.1f lbs above your goal",
                            remaining
                    )
            );

        } else {

            textGoalProgress.setText(
                    String.format(
                            Locale.US,
                            "%.1f lbs below your goal",
                            Math.abs(remaining)
                    )
            );
        }
    }

    // Check whether a new weight meets the saved goal.
    private void checkGoalAndSendSms(double currentWeight) {

        SharedPreferences preferences =
                getGoalPreferences();

        boolean notificationsEnabled =
                preferences.getBoolean(
                        "notifications_enabled",
                        false
                );

        String phoneNumber = preferences.getString(
                "phone_number",
                ""
        );

        String goalWeightText = preferences.getString(
                "goal_weight",
                ""
        );

        if (!notificationsEnabled ||
                phoneNumber == null ||
                phoneNumber.trim().isEmpty() ||
                WeightValidator.validateWeight(
                        goalWeightText
                ) != null) {
            return;
        }

        double goalWeight =
                Double.parseDouble(goalWeightText);

        if (currentWeight > goalWeight) {
            return;
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
        ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        sendGoalSms(
                phoneNumber,
                currentWeight,
                goalWeight
        );
    }

    // Send a goal achievement SMS.
    private void sendGoalSms(
            String phoneNumber,
            double currentWeight,
            double goalWeight
    ) {

        String message = String.format(
                Locale.US,
                "Congratulations! You reached your " +
                        "MyWeightJourney goal. Your current " +
                        "weight is %.1f lbs and your goal " +
                        "is %.1f lbs.",
                currentWeight,
                goalWeight
        );

        try {
            SmsManager smsManager =
                    SmsManager.getDefault();

            smsManager.sendTextMessage(
                    phoneNumber,
                    null,
                    message,
                    null,
                    null
            );

            Toast.makeText(
                    this,
                    "Goal reached! SMS notification sent.",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception exception) {

            Toast.makeText(
                    this,
                    "Goal reached, but the SMS could not be sent.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Display saved weight records in the history table.
    private void displayWeightEntries() {

        while (tableWeightHistory.getChildCount() > 1) {
            tableWeightHistory.removeViewAt(1);
        }

        Cursor cursor =
                databaseHelper.getWeights(username);

        if (cursor == null) {
            return;
        }

        try {
            int idIndex =
                    cursor.getColumnIndexOrThrow("id");

            int dateIndex =
                    cursor.getColumnIndexOrThrow("date");

            int weightIndex =
                    cursor.getColumnIndexOrThrow("weight");

            while (cursor.moveToNext()) {

                int id = cursor.getInt(idIndex);
                String date = cursor.getString(dateIndex);
                double weight = cursor.getDouble(weightIndex);

                addWeightRow(id, date, weight);
            }

        } finally {
            cursor.close();
        }
    }

    // Create a history row with Edit and Delete buttons.
    private void addWeightRow(
            int id,
            String date,
            double weight
    ) {

        TableRow row = new TableRow(this);
        row.setPadding(4, 4, 4, 4);

        TextView dateView = new TextView(this);
        dateView.setText(date);
        dateView.setPadding(8, 16, 8, 16);

        TextView weightView = new TextView(this);

        weightView.setText(
                String.format(
                        Locale.US,
                        "%.1f lbs",
                        weight
                )
        );

        weightView.setGravity(Gravity.CENTER);
        weightView.setPadding(8, 16, 8, 16);

        LinearLayout actionLayout =
                new LinearLayout(this);

        actionLayout.setOrientation(
                LinearLayout.HORIZONTAL
        );

        actionLayout.setGravity(Gravity.CENTER);

        Button editButton = new Button(this);
        editButton.setText("Edit");
        editButton.setAllCaps(false);

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");
        deleteButton.setAllCaps(false);

        editButton.setOnClickListener(
                view -> showEditDialog(
                        id,
                        date,
                        weight
                )
        );

        deleteButton.setOnClickListener(
                view -> confirmDelete(id)
        );

        actionLayout.addView(editButton);
        actionLayout.addView(deleteButton);

        row.addView(dateView);
        row.addView(weightView);
        row.addView(actionLayout);

        tableWeightHistory.addView(row);
    }

    // Edit an existing weight entry.
    private void showEditDialog(
            int id,
            String currentDate,
            double currentWeight
    ) {

        LinearLayout dialogLayout =
                new LinearLayout(this);

        dialogLayout.setOrientation(
                LinearLayout.VERTICAL
        );

        int padding = (int) (
                20 * getResources()
                        .getDisplayMetrics().density
        );

        dialogLayout.setPadding(
                padding,
                padding,
                padding,
                padding
        );

        EditText dateInput = new EditText(this);
        dateInput.setHint("Date (MM/DD/YYYY)");
        dateInput.setText(currentDate);

        dateInput.setInputType(
                InputType.TYPE_CLASS_DATETIME
        );

        EditText weightInput = new EditText(this);
        weightInput.setHint("Weight");

        weightInput.setText(
                String.valueOf(currentWeight)
        );

        weightInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        dialogLayout.addView(dateInput);
        dialogLayout.addView(weightInput);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Edit Weight Entry")
                        .setView(dialogLayout)
                        .setPositiveButton("Save", null)
                        .setNegativeButton("Cancel", null)
                        .create();

        dialog.setOnShowListener(dialogInterface -> {

            Button saveButton = dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            );

            saveButton.setOnClickListener(view -> {

                String newDate = dateInput.getText()
                        .toString().trim();

                String newWeightText = weightInput.getText()
                        .toString().trim();

                if (!isValidDate(newDate)) {

                    dateInput.setError(
                            "Enter a valid date (MM/DD/YYYY)."
                    );

                    dateInput.requestFocus();
                    return;
                }

                String validationError =
                        WeightValidator.validateWeight(
                                newWeightText
                        );

                if (validationError != null) {

                    weightInput.setError(validationError);
                    weightInput.requestFocus();
                    return;
                }

                double newWeight =
                        Double.parseDouble(newWeightText);

                // SECURITY ENHANCEMENT:
                // Verify both record ID and logged-in username.
                boolean updated =
                        databaseHelper.updateWeight(
                                id,
                                username,
                                newDate,
                                newWeight
                        );

                if (updated) {

                    Toast.makeText(
                            this,
                            "Weight entry updated!",
                            Toast.LENGTH_SHORT
                    ).show();

                    // Update the history, summary, and chart.
                    refreshWeightData();

                    dialog.dismiss();

                } else {

                    Toast.makeText(
                            this,
                            "Unable to update entry.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });

        dialog.show();
    }

    // Confirm deletion of an existing weight entry.
    private void confirmDelete(int id) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Weight Entry")
                .setMessage(
                        "Are you sure you want to delete this entry?"
                )
                .setPositiveButton(
                        "Delete",
                        (dialog, which) -> {

                            // SECURITY ENHANCEMENT:
                            // Verify both record ID and username.
                            boolean deleted =
                                    databaseHelper.deleteWeight(
                                            id,
                                            username
                                    );

                            if (deleted) {

                                Toast.makeText(
                                        this,
                                        "Weight entry deleted.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                // Update the history, summary,
                                // goal information, and chart.
                                refreshWeightData();

                            } else {

                                Toast.makeText(
                                        this,
                                        "Unable to delete entry.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                )
                .setNegativeButton("Cancel", null)
                .show();
    }
}
