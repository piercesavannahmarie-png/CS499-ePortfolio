
package com.example.myweightjourney_savannahpierce;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

/**
 * Automated unit tests for WeightProgressCalculator.
 *
 * Developer: Savannah Pierce
 * Course: CS 499 - Computer Science Capstone
 * Category: Software Design and Engineering
 *
 * Tests calculation accuracy, chronological ordering,
 * invalid records, boundary conditions, and regression
 * testing for identified software design issues.
 */
public class WeightProgressCalculatorTest {

    private static final double DELTA = 0.0001;

    // Helper method for creating test weight entries.
    private WeightProgressCalculator.WeightEntry entry(
            String date, double weight) {

        return new WeightProgressCalculator.WeightEntry(
                date, weight
        );
    }

    // Helper method for verifying all summary fields.
    private void assertSummary(
            double expectedStart,
            double expectedCurrent,
            double expectedChange,
            int expectedCount,
            WeightProgressCalculator.ProgressSummary summary) {

        assertEquals(expectedStart, summary.startingWeight, DELTA);
        assertEquals(expectedCurrent, summary.currentWeight, DELTA);
        assertEquals(expectedChange, summary.totalChange, DELTA);
        assertEquals(expectedCount, summary.entryCount);
    }

    // Empty and missing data tests

    @Test
    public void nullEntryList_returnsEmptySummary() {
        assertSummary(
                0, 0, 0, 0,
                WeightProgressCalculator.calculateProgress(null)
        );
    }

    @Test
    public void emptyEntryList_returnsEmptySummary() {
        assertSummary(
                0, 0, 0, 0,
                WeightProgressCalculator.calculateProgress(
                        Collections.emptyList()
                )
        );
    }

    // Basic calculation tests

    @Test
    public void singleEntry_returnsZeroChange() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Collections.singletonList(
                                entry("11/01/2026", 180)
                        )
                )
        );
    }

    @Test
    public void weightLoss_calculatesNegativeChange() {
        assertSummary(
                200, 180, -20, 2,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026", 200),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void weightGain_calculatesPositiveChange() {
        assertSummary(
                180, 200, 20, 2,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026", 180),
                                entry("11/15/2026", 200)
                        )
                )
        );
    }

    @Test
    public void unchangedWeight_returnsZeroChange() {
        assertSummary(
                180, 180, 0, 2,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026", 180),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void unorderedEntries_useChronologicalDates() {
        assertSummary(
                200, 180, -20, 3,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/15/2026", 180),
                                entry("11/01/2026", 200),
                                entry("11/08/2026", 190)
                        )
                )
        );
    }

    @Test
    public void decimalWeights_calculateAccurately() {
        assertSummary(
                185.75, 180.25, -5.5, 2,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026", 185.75),
                                entry("11/15/2026", 180.25)
                        )
                )
        );
    }

    // Invalid date tests

    @Test
    public void invalidDate_isIgnored() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("invalid-date", 200),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void impossibleCalendarDate_isIgnored() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("02/30/2026", 200),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void nullDate_isIgnored() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry(null, 200),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void nullEntry_isIgnored() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                null,
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    // Invalid weight tests

    @Test
    public void negativeWeight_isIgnored() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026", -50),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void zeroWeight_isIgnored() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026", 0),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void notANumberWeight_isIgnored() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026", Double.NaN),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void infiniteWeight_isIgnored() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026",
                                        Double.POSITIVE_INFINITY),
                                entry("11/02/2026",
                                        Double.NEGATIVE_INFINITY),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    // Combined data integrity tests

    @Test
    public void mixedRecords_onlyValidEntriesAreIncluded() {
        assertSummary(
                200, 180, -20, 3,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026", 200),
                                entry("invalid-date", 195),
                                null,
                                entry("11/05/2026", -100),
                                entry("11/08/2026", 190),
                                entry(null, 185),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void allInvalidRecords_returnsEmptySummary() {
        assertSummary(
                0, 0, 0, 0,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                null,
                                entry(null, 180),
                                entry("invalid-date", 190),
                                entry("11/01/2026", -100),
                                entry("11/02/2026", 0),
                                entry("11/03/2026", Double.NaN)
                        )
                )
        );
    }

    // Additional regression tests for final enhancement

    @Test
    public void dateWithTrailingCharacters_isIgnored() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026abc", 200),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void weightAboveMaximum_isIgnored() {
        assertSummary(
                180, 180, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/01/2026", 1500.01),
                                entry("11/15/2026", 180)
                        )
                )
        );
    }

    @Test
    public void maximumAllowedWeight_isIncluded() {
        assertSummary(
                1500, 1500, 0, 1,
                WeightProgressCalculator.calculateProgress(
                        Collections.singletonList(
                                entry("11/01/2026", 1500)
                        )
                )
        );
    }

    @Test
    public void duplicateDates_useMostRecentlyInsertedEntry() {
        // Database records are supplied in descending ID order.
        // The first record for a matching date is therefore
        // the most recently inserted record for that date.
        assertSummary(
                200, 175, -25, 3,
                WeightProgressCalculator.calculateProgress(
                        Arrays.asList(
                                entry("11/15/2026", 175),
                                entry("11/15/2026", 180),
                                entry("11/01/2026", 200)
                        )
                )
        );
    }
}
