
package com.example.myweightjourney_savannahpierce;

public final class WeightValidator {

    private WeightValidator() {
        // Utility class: no instances needed.
    }

    public static String validateWeight(String weightText) {
        if (weightText == null || weightText.trim().isEmpty()) {
            return "Please enter a weight.";
        }

        try {
            double weight = Double.parseDouble(weightText.trim());

            if (!Double.isFinite(weight)) {
                return "Please enter a finite weight.";
            }

            if (weight <= 0) {
                return "Weight must be greater than zero.";
            }

            if (weight > 1500) {
                return "Please enter a weight of 1500 lbs or less.";
            }

            return null; // Valid weight

        } catch (NumberFormatException exception) {
            return "Please enter a valid number for weight.";
        }
    }
}
