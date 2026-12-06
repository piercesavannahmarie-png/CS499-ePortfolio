
package com.example.myweightjourney_savannahpierce;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;

/**
 * Calculates weight progress using validated records.
 *
 * Developer: Savannah Pierce
 * Course: CS 499 - Computer Science Capstone
 * Category: Software Design and Engineering
 *
 * Final enhancements:
 * - Strict date validation.
 * - Consistent weight validation.
 * - Predictable same-day record handling.
 * - Single-pass progress calculation.
 *
 * Time complexity: O(n)
 * Auxiliary space complexity: O(1)
 */
public final class WeightProgressCalculator {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MM/dd/uuuu", Locale.US)
                    .withResolverStyle(ResolverStyle.STRICT);

    private WeightProgressCalculator() {
        // Utility class - no instances needed.
    }

    /**
     * Represents an individual weight record.
     */
    public static class WeightEntry {

        public final String date;
        public final double weight;

        public WeightEntry(String date, double weight) {
            this.date = date;
            this.weight = weight;
        }
    }

    /**
     * Represents the calculated weight progress summary.
     */
    public static class ProgressSummary {

        public final double startingWeight;
        public final double currentWeight;
        public final double totalChange;
        public final int entryCount;

        public ProgressSummary(
                double startingWeight,
                double currentWeight,
                double totalChange,
                int entryCount
        ) {
            this.startingWeight = startingWeight;
            this.currentWeight = currentWeight;
            this.totalChange = totalChange;
            this.entryCount = entryCount;
        }
    }

    /**
     * Calculates progress using the earliest and latest
     * valid weight records.
     *
     * Records may be supplied in any chronological order.
     * When multiple records share the same date, the first
     * valid record encountered is retained for that date.
     *
     * Database records are expected to be supplied in
     * descending ID order, so the first matching record
     * represents the most recently inserted entry.
     */
    public static ProgressSummary calculateProgress(
            List<WeightEntry> entries
    ) {

        // Return an empty summary when no records exist.
        if (entries == null || entries.isEmpty()) {
            return new ProgressSummary(0, 0, 0, 0);
        }

        LocalDate earliestDate = null;
        LocalDate latestDate = null;

        double startingWeight = 0;
        double currentWeight = 0;

        int validEntryCount = 0;

        // Process each record in a single pass.
        for (WeightEntry entry : entries) {

            // Ignore missing records and dates.
            if (entry == null || entry.date == null) {
                continue;
            }

            // Reuse the application's weight validation logic.
            // This ensures that both classes enforce the same
            // numeric and maximum-weight requirements.
            if (WeightValidator.validateWeight(
                    Double.toString(entry.weight)) != null) {
                continue;
            }

            // Require the complete MM/dd/yyyy format.
            if (!entry.date.matches("[0-9]{2}/[0-9]{2}/[0-9]{4}")) {
                continue;
            }

            LocalDate parsedDate;

            try {
                // Strict parsing rejects impossible calendar
                // dates and malformed date values.
                parsedDate = LocalDate.parse(
                        entry.date,
                        DATE_FORMAT
                );

                // Reject year zero.
                if (parsedDate.getYear() < 1) {
                    continue;
                }

            } catch (DateTimeParseException exception) {
                // Ignore invalid dates.
                continue;
            }

            // Count only valid records.
            validEntryCount++;

            // Identify the earliest valid record.
            if (earliestDate == null
                    || parsedDate.isBefore(earliestDate)) {

                earliestDate = parsedDate;
                startingWeight = entry.weight;
            }

            // Identify the latest valid record.
            if (latestDate == null
                    || parsedDate.isAfter(latestDate)) {

                latestDate = parsedDate;
                currentWeight = entry.weight;
            }

            // Equal dates do not replace existing values.
            // This preserves the first valid record encountered
            // for each endpoint date.
        }

        // Return an empty summary if every record was invalid.
        if (validEntryCount == 0) {
            return new ProgressSummary(0, 0, 0, 0);
        }

        // Negative values represent weight loss.
        // Positive values represent weight gain.
        double totalChange = currentWeight - startingWeight;

        return new ProgressSummary(
                startingWeight,
                currentWeight,
                totalChange,
                validEntryCount
        );
    }
}
